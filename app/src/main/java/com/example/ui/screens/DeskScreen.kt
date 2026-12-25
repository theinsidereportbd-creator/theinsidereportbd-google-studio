package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DraftItem
import com.example.data.DraftTab
import com.example.data.LocalizedCopy
import com.example.ui.EditorialUiState
import com.example.ui.components.BreakingTickerBar
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LedMonitorFrame
import com.example.ui.components.LivePulseDot
import com.example.ui.theme.LocalEditorialPalette
import java.util.Calendar
import java.util.Locale

@Composable
fun DeskScreen(
    state: EditorialUiState,
    copy: LocalizedCopy,
    onSearchChange: (String) -> Unit,
    onDateFilterChange: (String) -> Unit,
    onSyncNow: () -> Unit,
    onDraftTabChange: (DraftTab) -> Unit,
    onExpandLed: () -> Unit,
    onOpenAddDraft: () -> Unit,
    onSendToPhotocard: (DraftItem) -> Unit,
    onDeleteDraft: (String) -> Unit,
    onCopyLink: (String) -> Unit,
    onShareNative: (String, String) -> Unit,
    onShareSocial: (String, String, String) -> Unit,
    onOpenExternal: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalEditorialPalette.current
    val context = LocalContext.current
    val drafts = state.filteredDrafts
    val mins = (state.remainingSeconds / 60L).toString().padStart(2, '0')
    val secs = (state.remainingSeconds % 60L).toString().padStart(2, '0')
    val tickerContent = state.liveTickerText.ifBlank { "${copy.tickerDefault} ${copy.tickerDefault}" }

    val openDatePicker = {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val formatted = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)
                onDateFilterChange(formatted)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH),
        ).show()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 960.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Slogan + Editor-in-Chief Strip
        item {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.navyCard,
                border = BorderStroke(1.dp, palette.borderGoldSubtle),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(palette.navyDeep, palette.navyElevated.copy(alpha = 0.7f)),
                            ),
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = copy.slogan,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.goldLight,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.editor_name),
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.goldLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = copy.editorRole,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = palette.goldContainer,
                            border = BorderStroke(1.dp, palette.borderGold),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = palette.goldLight,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "$mins:$secs",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.goldLight,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Breaking Marquee Ticker
        item {
            BreakingTickerBar(
                label = copy.tickerLabel,
                tickerText = tickerContent,
            )
        }

        // Compact Broadcast LED Preview Card
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.navyCard,
                border = BorderStroke(1.5.dp, palette.gold),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            LivePulseDot()
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${copy.ledPrefix}: ${state.activeChannel?.name ?: ""}",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.goldLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        GoldOutlinedButton(
                            text = copy.expandStudio,
                            onClick = onExpandLed,
                            modifier = Modifier.testTag("expand_led_button"),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Fullscreen,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                        )
                    }

                    LedMonitorFrame(
                        channel = state.activeChannel,
                        copy = copy,
                        onOpenExternal = onOpenExternal,
                        interactive = true,
                    )
                }
            }
        }

        // Search + Date + Sync Controls
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = copy.searchPlaceholder,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = palette.goldLight,
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.cd_clear_date),
                                    tint = palette.textMuted,
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.gold,
                        unfocusedBorderColor = palette.borderGold,
                        focusedContainerColor = palette.navyCard,
                        unfocusedContainerColor = palette.navyCard,
                        focusedTextColor = palette.textMain,
                        unfocusedTextColor = palette.textMain,
                        focusedPlaceholderColor = palette.textMuted,
                        unfocusedPlaceholderColor = palette.textMuted,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("desk_search_input"),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GoldPrimaryButton(
                        text = if (state.isSyncing) copy.syncing else copy.syncNow,
                        onClick = onSyncNow,
                        enabled = !state.isSyncing,
                        modifier = Modifier.testTag("sync_now_button"),
                        icon = {
                            if (state.isSyncing) {
                                CircularProgressIndicator(
                                    color = palette.navyDeep,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = stringResource(R.string.cd_sync_now),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        },
                    )

                    GoldOutlinedButton(
                        text = state.dateFilter.ifBlank { copy.dateFilterLabel },
                        onClick = openDatePicker,
                        modifier = Modifier.testTag("date_filter_button"),
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                            )
                        },
                    )

                    if (state.dateFilter.isNotBlank()) {
                        IconButton(
                            onClick = { onDateFilterChange("") },
                            modifier = Modifier.testTag("clear_date_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.cd_clear_date),
                                tint = palette.goldLight,
                            )
                        }
                    }

                    GoldOutlinedButton(
                        text = copy.addDraftBtn,
                        onClick = onOpenAddDraft,
                        modifier = Modifier.testTag("open_add_draft_button"),
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = stringResource(R.string.cd_add_draft),
                                modifier = Modifier.size(16.dp),
                            )
                        },
                    )
                }
            }
        }

        // Draft Queue Header + Latest / Most Read Tabs
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = copy.draftTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.goldLight,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TabPill(
                        text = copy.tabLatest,
                        selected = state.activeTab == DraftTab.LATEST,
                        onClick = { onDraftTabChange(DraftTab.LATEST) },
                        testTag = "tab_latest_button",
                    )
                    TabPill(
                        text = copy.tabPopular,
                        selected = state.activeTab == DraftTab.POPULAR,
                        onClick = { onDraftTabChange(DraftTab.POPULAR) },
                        testTag = "tab_popular_button",
                    )
                }

                HorizontalDivider(color = palette.borderGoldSubtle)
            }
        }

        // Draft Cards or Empty State
        if (drafts.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.navyCard,
                    border = BorderStroke(1.dp, palette.borderGoldSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Newspaper,
                            contentDescription = null,
                            tint = palette.gold.copy(alpha = 0.7f),
                            modifier = Modifier.size(36.dp),
                        )
                        Text(
                            text = copy.emptyDrafts,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textMuted,
                        )
                    }
                }
            }
        } else {
            items(drafts, key = { it.id }) { draft ->
                DraftQueueCard(
                    draft = draft,
                    headline = draft.localizedHeadline(state.lang),
                    copy = copy,
                    onOpenArticle = { onOpenExternal(draft.url) },
                    onSendToPhotocard = { onSendToPhotocard(draft) },
                    onCopyLink = { onCopyLink(draft.url) },
                    onShareNative = { onShareNative(draft.localizedHeadline(state.lang), draft.url) },
                    onShareSocial = { platform ->
                        onShareSocial(platform, draft.localizedHeadline(state.lang), draft.url)
                    },
                    onDelete = if (draft.isCustom) ({ onDeleteDraft(draft.id) }) else null,
                )
            }
        }

        // Editorial Footer
        item {
            Spacer(modifier = Modifier.height(6.dp))
            EditorialFooter(copy = copy, onOpenExternal = onOpenExternal)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun TabPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val palette = LocalEditorialPalette.current
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) palette.gold else palette.navyCard,
        border = BorderStroke(1.dp, if (selected) palette.gold else palette.borderGoldSubtle),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .clickable(onClick = onClick),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) palette.navyDeep else palette.textMuted,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
        )
    }
}

@Composable
private fun DraftQueueCard(
    draft: DraftItem,
    headline: String,
    copy: LocalizedCopy,
    onOpenArticle: () -> Unit,
    onSendToPhotocard: () -> Unit,
    onCopyLink: () -> Unit,
    onShareNative: () -> Unit,
    onShareSocial: (String) -> Unit,
    onDelete: (() -> Unit)?,
) {
    val palette = LocalEditorialPalette.current

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = palette.navyCard,
        border = BorderStroke(1.dp, palette.borderGoldSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenArticle),
    ) {
        val goldBrush = Brush.verticalGradient(
            colors = listOf(palette.goldDeep, palette.gold, palette.goldShine, palette.goldDeep),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(
                        brush = goldBrush,
                        size = Size(width = 4.dp.toPx(), height = size.height),
                    )
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, top = 14.dp, end = 14.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = palette.goldContainer,
                        border = BorderStroke(1.dp, palette.borderGoldSubtle),
                        modifier = Modifier.weight(1f, fill = false),
                    ) {
                        Text(
                            text = "${draft.source} • ${draft.date} • ${draft.views} views",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.goldLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }

                    if (onDelete != null) {
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = copy.deleteLabel,
                                tint = palette.textMuted,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }

                if (draft.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = draft.imageUrl,
                        contentDescription = headline,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(8.dp)),
                    )
                }

                Text(
                    text = headline,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.goldLight,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )

                // Action chip row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MiniActionChip(
                        text = copy.sendToCard,
                        icon = { Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(14.dp)) },
                        onClick = onSendToPhotocard,
                        testTag = "draft_photocard_${draft.id}",
                    )
                    MiniActionChip(
                        text = copy.copyLink,
                        icon = { Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp)) },
                        onClick = onCopyLink,
                        testTag = "draft_copy_${draft.id}",
                    )
                    MiniActionChip(
                        text = copy.shareBtn,
                        icon = { Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(14.dp)) },
                        onClick = onShareNative,
                        testTag = "draft_share_${draft.id}",
                    )
                    MiniActionChip(text = "Facebook", onClick = { onShareSocial("facebook") })
                    MiniActionChip(text = "WhatsApp", onClick = { onShareSocial("whatsapp") })
                    MiniActionChip(text = "X", onClick = { onShareSocial("x") })
                }
            }
        }
    }
}

@Composable
private fun MiniActionChip(
    text: String,
    onClick: () -> Unit,
    testTag: String? = null,
    icon: (@Composable () -> Unit)? = null,
) {
    val palette = LocalEditorialPalette.current
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = palette.navyDeep.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, palette.borderGoldSubtle),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .let { if (testTag != null) it.testTag(testTag) else it }
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (icon != null) {
                Box(modifier = Modifier.size(14.dp), contentAlignment = Alignment.Center) {
                    icon()
                }
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = palette.goldLight,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun EditorialFooter(
    copy: LocalizedCopy,
    onOpenExternal: (String) -> Unit,
) {
    val palette = LocalEditorialPalette.current
    val portalUrl = stringResource(R.string.brand_portal_url)
    val webUrl = stringResource(R.string.brand_website_url)
    val email = stringResource(R.string.brand_email)
    val ytUrl = stringResource(R.string.brand_youtube_url)
    val fbUrl = stringResource(R.string.brand_facebook_url)

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = palette.navyDeep,
        border = BorderStroke(1.dp, palette.borderGoldSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.brand_full_name),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.goldLight,
                )
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = palette.goldContainer,
                    border = BorderStroke(1.dp, palette.borderGold),
                ) {
                    Text(
                        text = stringResource(R.string.brand_alternate_name),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.goldLight,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
            Image(
                painter = painterResource(R.drawable.img_brand_cover),
                contentDescription = stringResource(R.string.cd_brand_cover),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(8.dp))
                    .testTag("official_cover_card"),
            )
            Text(
                text = copy.footerNotice,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMuted,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GoldOutlinedButton(
                    text = "Portal",
                    onClick = { onOpenExternal(portalUrl) },
                    icon = { Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp)) },
                )
                GoldOutlinedButton(
                    text = "Blog",
                    onClick = { onOpenExternal(webUrl) },
                    icon = { Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp)) },
                )
                GoldOutlinedButton(
                    text = "YouTube",
                    onClick = { onOpenExternal(ytUrl) },
                    icon = { Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp)) },
                )
                GoldOutlinedButton(
                    text = "Facebook",
                    onClick = { onOpenExternal(fbUrl) },
                    icon = { Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp)) },
                )
                GoldOutlinedButton(
                    text = email,
                    onClick = { onOpenExternal("mailto:$email") },
                )
            }
        }
    }
}
