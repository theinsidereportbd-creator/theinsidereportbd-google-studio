package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDestination
import com.example.data.AppLang
import com.example.data.DraftItem
import com.example.data.DraftTab
import com.example.data.EditorialRepository
import com.example.data.MediaSource
import com.example.data.PhotocardFormat
import com.example.data.PhotocardTheme
import com.example.data.RssSyncService
import com.example.data.localizedCopy
import com.example.util.PhotocardRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class EditorialUiState(
    val lang: AppLang = AppLang.BN,
    val fontScale: Float = 1f,
    val highContrast: Boolean = false,
    val destination: AppDestination = AppDestination.DESK,
    val sources: List<MediaSource> = emptyList(),
    val drafts: List<DraftItem> = emptyList(),
    val currentChannelIdx: Int = 0,
    val activeCategory: String = "all",
    val activeTab: DraftTab = DraftTab.LATEST,
    val searchQuery: String = "",
    val dateFilter: String = "",
    val isSyncing: Boolean = false,
    val remainingSeconds: Long = 3600L,
    val liveTickerText: String = "",
    val customStreamInput: String = "",
    val cardCategory: String = "অনুসন্ধানী প্রতিবেদন",
    val cardHeadline: String = "হুবহু কপি নয়—তথ্য ও যাচাইয়ের ভিত্তিতে মানুষের ভাষায় প্রতিবেদন",
    val cardSubline: String = "",
    val cardTheme: PhotocardTheme = PhotocardTheme.NAVY_GOLD,
    val cardFormat: PhotocardFormat = PhotocardFormat.BLOGGER_16_9,
    val cardPreview: Bitmap? = null,
    val isSavingCard: Boolean = false,
    val statusMessage: String? = null,
    val showReaderToolsSheet: Boolean = false,
    val showAddDraftDialog: Boolean = false,
    val editingSource: MediaSource? = null,
) {
    val activeChannel: MediaSource? get() = sources.getOrNull(currentChannelIdx)

    val filteredDrafts: List<DraftItem>
        get() {
            val q = searchQuery.trim().lowercase(Locale.ROOT)
            val base = drafts.filter { d ->
                val matchesQuery = q.isEmpty() ||
                    d.title.lowercase(Locale.ROOT).contains(q) ||
                    d.titleEn.lowercase(Locale.ROOT).contains(q) ||
                    d.source.lowercase(Locale.ROOT).contains(q)
                val matchesDate = dateFilter.isBlank() || d.date == dateFilter
                matchesQuery && matchesDate
            }
            return if (activeTab == DraftTab.POPULAR) {
                base.sortedByDescending { it.views }
            } else {
                base
            }
        }

    val filteredSources: List<MediaSource>
        get() {
            val q = searchQuery.trim().lowercase(Locale.ROOT)
            return sources.filter { s ->
                val matchesCat = activeCategory == "all" ||
                    s.categoryKey == activeCategory ||
                    (activeCategory == "opinion" && s.categoryKey == "online")
                val matchesQuery = q.isEmpty() || s.name.lowercase(Locale.ROOT).contains(q)
                matchesCat && matchesQuery
            }
        }
}

class EditorialViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = EditorialRepository(application)
    private val rssSyncService = RssSyncService()
    private var nextSyncAtMs: Long = System.currentTimeMillis() + EditorialRepository.ONE_HOUR_MS
    private var renderJob: Job? = null

    private val _uiState = MutableStateFlow(
        EditorialUiState(
            lang = repository.loadLang(),
            fontScale = repository.loadFontScale(),
            highContrast = repository.loadHighContrast(),
            sources = repository.loadSources(),
            drafts = repository.loadDrafts(),
        ),
    )
    val uiState: StateFlow<EditorialUiState> = _uiState.asStateFlow()

    init {
        startCountdownTicker()
        refreshPhotocardPreview()
        syncHotNews(resetTimer = false, userInitiated = false)
    }

    private fun startCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                val remMs = (nextSyncAtMs - System.currentTimeMillis()).coerceAtLeast(0L)
                _uiState.update { it.copy(remainingSeconds = remMs / 1000L) }
                if (remMs == 0L) {
                    nextSyncAtMs = System.currentTimeMillis() + EditorialRepository.ONE_HOUR_MS
                    syncHotNews(resetTimer = false, userInitiated = false)
                }
                delay(1000L)
            }
        }
    }

    fun setDestination(destination: AppDestination) {
        _uiState.update { it.copy(destination = destination) }
    }

    fun setLanguage(lang: AppLang) {
        repository.saveLang(lang)
        _uiState.update { it.copy(lang = lang) }
    }

    fun adjustFontScale(delta: Float) {
        val next = (_uiState.value.fontScale + delta).coerceIn(0.85f, 1.25f)
        repository.saveFontScale(next)
        _uiState.update { it.copy(fontScale = next) }
    }

    fun toggleHighContrast() {
        val next = !_uiState.value.highContrast
        repository.saveHighContrast(next)
        _uiState.update { it.copy(highContrast = next) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setDateFilter(dateIso: String) {
        _uiState.update { it.copy(dateFilter = dateIso) }
    }

    fun setCategory(categoryKey: String) {
        _uiState.update { it.copy(activeCategory = categoryKey) }
    }

    fun setDraftTab(tab: DraftTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectChannel(sourceId: String, openLedTab: Boolean = false) {
        val idx = _uiState.value.sources.indexOfFirst { it.id == sourceId }
        if (idx >= 0) {
            val selected = _uiState.value.sources[idx]
            _uiState.update {
                it.copy(
                    currentChannelIdx = idx,
                    customStreamInput = selected.embed,
                    destination = if (openLedTab) AppDestination.LED else it.destination,
                )
            }
        }
    }

    fun selectChannelByIndex(index: Int, openLedTab: Boolean = false) {
        val list = _uiState.value.sources
        if (index in list.indices) {
            val selected = list[index]
            _uiState.update {
                it.copy(
                    currentChannelIdx = index,
                    customStreamInput = selected.embed,
                    destination = if (openLedTab) AppDestination.LED else it.destination,
                )
            }
        }
    }

    fun updateCustomStreamInput(value: String) {
        _uiState.update { it.copy(customStreamInput = value) }
    }

    fun applyCustomStream() {
        val state = _uiState.value
        val copy = localizedCopy(state.lang)
        val raw = state.customStreamInput.trim()
        val channel = state.activeChannel ?: return
        if (raw.isEmpty() || !EditorialRepository.isSafeWebUrl(raw)) {
            postMessage(copy.invalidUrlMsg)
            return
        }
        val updatedList = state.sources.mapIndexed { idx, source ->
            if (idx == state.currentChannelIdx) source.copy(embed = raw) else source
        }
        repository.saveSourceOverride(channel.id, channel.rss, raw)
        _uiState.update { it.copy(sources = updatedList) }
        postMessage(copy.streamLoadedMsg)
    }

    fun saveSourceSettings(sourceId: String, rss: String, embed: String) {
        val state = _uiState.value
        val copy = localizedCopy(state.lang)
        val cleanRss = rss.trim()
        val cleanEmbed = embed.trim()
        if (cleanRss.isNotEmpty() && !EditorialRepository.isSafeWebUrl(cleanRss)) {
            postMessage(copy.invalidUrlMsg)
            return
        }
        if (cleanEmbed.isNotEmpty() && !EditorialRepository.isSafeWebUrl(cleanEmbed)) {
            postMessage(copy.invalidUrlMsg)
            return
        }
        val updated = state.sources.map { s ->
            if (s.id == sourceId) s.copy(rss = cleanRss, embed = cleanEmbed) else s
        }
        repository.saveSourceOverride(sourceId, cleanRss, cleanEmbed)
        _uiState.update {
            it.copy(
                sources = updated,
                editingSource = null,
                customStreamInput = if (it.activeChannel?.id == sourceId) cleanEmbed else it.customStreamInput,
            )
        }
        if (cleanRss.isNotEmpty()) {
            syncHotNews(resetTimer = false, userInitiated = true)
        }
    }

    fun addCustomDraft(headline: String, source: String, url: String) {
        val state = _uiState.value
        val copy = localizedCopy(state.lang)
        val cleanHeadline = headline.trim()
        if (cleanHeadline.isEmpty()) return
        val cleanUrl = url.trim().ifBlank { "https://theinsidereportbd.blogspot.com" }
        if (!EditorialRepository.isSafeWebUrl(cleanUrl)) {
            postMessage(copy.invalidUrlMsg)
            return
        }
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val newDraft = DraftItem(
            id = "custom-${UUID.randomUUID()}",
            title = cleanHeadline,
            titleEn = cleanHeadline,
            source = source.trim().ifBlank { "The Inside Report BD Desk" },
            date = today,
            views = 1,
            url = cleanUrl,
            isCustom = true,
        )
        val updated = listOf(newDraft) + state.drafts
        repository.saveDrafts(updated)
        _uiState.update { it.copy(drafts = updated, showAddDraftDialog = false) }
    }

    fun deleteDraft(draftId: String) {
        val updated = _uiState.value.drafts.filterNot { it.id == draftId }
        val finalList = updated.ifEmpty { EditorialRepository.defaultDrafts() }
        repository.saveDrafts(finalList)
        _uiState.update { it.copy(drafts = finalList) }
    }

    fun syncHotNews(resetTimer: Boolean, userInitiated: Boolean = true) {
        if (resetTimer) {
            nextSyncAtMs = System.currentTimeMillis() + EditorialRepository.ONE_HOUR_MS
            _uiState.update { it.copy(remainingSeconds = 3600L) }
        }
        val activeSources = _uiState.value.sources
        val hasRss = activeSources.any { it.rss.isNotBlank() && EditorialRepository.isSafeWebUrl(it.rss) }
        if (!hasRss) {
            if (userInitiated) {
                postMessage(localizedCopy(_uiState.value.lang).noRssMsg)
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            val fetched = rssSyncService.fetchFromSources(activeSources)
            if (fetched.isNotEmpty()) {
                val customDrafts = _uiState.value.drafts.filter { it.isCustom }
                val merged = customDrafts + fetched
                repository.saveDrafts(merged)
                val ticker = fetched.joinToString(" • ") { "${it.source}: ${it.title}" }
                _uiState.update {
                    it.copy(
                        drafts = merged,
                        liveTickerText = "$ticker • $ticker",
                        isSyncing = false,
                    )
                }
                if (userInitiated) {
                    postMessage(localizedCopy(_uiState.value.lang).syncCompleteMsg)
                }
            } else {
                _uiState.update { it.copy(isSyncing = false) }
                if (userInitiated) {
                    postMessage(localizedCopy(_uiState.value.lang).syncNoItemsMsg)
                }
            }
        }
    }

    fun sendDraftToPhotocard(draft: DraftItem) {
        val lang = _uiState.value.lang
        _uiState.update {
            it.copy(
                cardCategory = "অনুসন্ধানী প্রতিবেদন",
                cardHeadline = draft.localizedHeadline(lang),
                cardSubline = "${draft.source} • ${draft.date}",
                destination = AppDestination.PHOTOCARD,
            )
        }
        refreshPhotocardPreview()
    }

    fun updatePhotocardCategory(value: String) {
        _uiState.update { it.copy(cardCategory = value) }
        refreshPhotocardPreview()
    }

    fun updatePhotocardHeadline(value: String) {
        _uiState.update { it.copy(cardHeadline = value) }
        refreshPhotocardPreview()
    }

    fun updatePhotocardSubline(value: String) {
        _uiState.update { it.copy(cardSubline = value) }
        refreshPhotocardPreview()
    }

    fun updatePhotocardTheme(theme: PhotocardTheme) {
        _uiState.update { it.copy(cardTheme = theme) }
        refreshPhotocardPreview()
    }

    fun updatePhotocardFormat(format: PhotocardFormat) {
        _uiState.update { it.copy(cardFormat = format) }
        refreshPhotocardPreview()
    }

    fun savePhotocardToGallery() {
        val state = _uiState.value
        val copy = localizedCopy(state.lang)
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingCard = true) }
            val success = withContext(Dispatchers.IO) {
                val bmp = PhotocardRenderer.render(
                    context = getApplication(),
                    category = state.cardCategory,
                    headline = state.cardHeadline,
                    subline = state.cardSubline,
                    theme = state.cardTheme,
                    format = state.cardFormat,
                )
                PhotocardRenderer.saveToGallery(getApplication(), bmp)
            }
            _uiState.update { it.copy(isSavingCard = false) }
            postMessage(if (success) copy.savedCardMsg else copy.saveErrorMsg)
        }
    }

    fun sharePhotocard() {
        val state = _uiState.value
        viewModelScope.launch {
            val bmp = withContext(Dispatchers.Default) {
                PhotocardRenderer.render(
                    context = getApplication(),
                    category = state.cardCategory,
                    headline = state.cardHeadline,
                    subline = state.cardSubline,
                    theme = state.cardTheme,
                    format = state.cardFormat,
                )
            }
            PhotocardRenderer.shareBitmap(getApplication(), bmp, state.cardHeadline)
        }
    }

    private fun refreshPhotocardPreview() {
        renderJob?.cancel()
        renderJob = viewModelScope.launch {
            delay(80L)
            val state = _uiState.value
            val bmp = withContext(Dispatchers.Default) {
                PhotocardRenderer.render(
                    context = getApplication(),
                    category = state.cardCategory,
                    headline = state.cardHeadline,
                    subline = state.cardSubline,
                    theme = state.cardTheme,
                    format = state.cardFormat,
                )
            }
            _uiState.update { it.copy(cardPreview = bmp) }
        }
    }

    fun setReaderToolsSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showReaderToolsSheet = visible) }
    }

    fun setAddDraftDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showAddDraftDialog = visible) }
    }

    fun setEditingSource(source: MediaSource?) {
        _uiState.update { it.copy(editingSource = source) }
    }

    fun postMessage(msg: String) {
        _uiState.update { it.copy(statusMessage = msg) }
    }

    fun consumeMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
