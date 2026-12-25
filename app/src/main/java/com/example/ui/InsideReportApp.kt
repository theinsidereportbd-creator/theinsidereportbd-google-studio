package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppDestination
import com.example.data.AppLang
import com.example.data.localizedCopy
import com.example.ui.components.AddDraftDialog
import com.example.ui.components.ConfigureSourceDialog
import com.example.ui.components.MastheadHeader
import com.example.ui.components.ReaderToolsBottomSheet
import com.example.ui.screens.DeskScreen
import com.example.ui.screens.DirectoryScreen
import com.example.ui.screens.LedLiveScreen
import com.example.ui.screens.PhotocardScreen
import com.example.ui.theme.InsideReportTheme
import com.example.ui.theme.LocalEditorialPalette
import com.example.util.PlatformActions

private data class NavItemSpec(
    val destination: AppDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@Composable
fun InsideReportApp(viewModel: EditorialViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val copy = remember(state.lang) { localizedCopy(state.lang) }
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeMessage()
        }
    }

    // Back button returns from secondary tabs to Desk
    BackHandler(enabled = state.destination != AppDestination.DESK) {
        viewModel.setDestination(AppDestination.DESK)
    }

    val navItems = remember(copy) {
        listOf(
            NavItemSpec(AppDestination.DESK, copy.navDesk, Icons.Filled.Newspaper, Icons.Outlined.Newspaper, "nav_desk"),
            NavItemSpec(AppDestination.LED, copy.navLed, Icons.Filled.LiveTv, Icons.Outlined.LiveTv, "nav_led"),
            NavItemSpec(AppDestination.DIRECTORY, copy.navDirectory, Icons.Filled.Public, Icons.Outlined.Public, "nav_directory"),
            NavItemSpec(AppDestination.PHOTOCARD, copy.navPhotocard, Icons.Filled.Image, Icons.Outlined.Image, "nav_photocard"),
        )
    }

    val openExternalSafe: (String) -> Unit = { url ->
        if (url.isBlank()) {
            viewModel.postMessage(copy.linkMissingMsg)
        } else {
            val ok = PlatformActions.openExternalUrl(context, url)
            if (!ok) viewModel.postMessage(copy.invalidUrlMsg)
        }
    }

    InsideReportTheme(
        highContrast = state.highContrast,
        userFontScale = state.fontScale,
    ) {
        val palette = LocalEditorialPalette.current
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(palette.navyElevated, palette.navyDeep),
                        radius = 1600f,
                    ),
                ),
        ) {
            val isWideScreen = maxWidth >= 700.dp

            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = palette.navyElevated,
                            contentColor = palette.goldLight,
                        )
                    }
                },
                topBar = {
                    MastheadHeader(
                        lang = state.lang,
                        copy = copy,
                        onToggleLang = {
                            val next = if (state.lang == AppLang.BN) AppLang.EN else AppLang.BN
                            viewModel.setLanguage(next)
                        },
                        onOpenReaderTools = { viewModel.setReaderToolsSheetVisible(true) },
                    )
                },
                bottomBar = {
                    if (!isWideScreen) {
                        NavigationBar(
                            containerColor = palette.navyDeep,
                            contentColor = palette.goldLight,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            navItems.forEach { item ->
                                val selected = state.destination == item.destination
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.setDestination(item.destination) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = palette.navyDeep,
                                        selectedTextColor = palette.goldLight,
                                        indicatorColor = palette.gold,
                                        unselectedIconColor = palette.textMuted,
                                        unselectedTextColor = palette.textMuted,
                                    ),
                                    modifier = Modifier.testTag(item.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (isWideScreen) {
                        NavigationRail(
                            containerColor = palette.navyDeep,
                            contentColor = palette.goldLight,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                        ) {
                            navItems.forEach { item ->
                                val selected = state.destination == item.destination
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.setDestination(item.destination) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = palette.navyDeep,
                                        selectedTextColor = palette.goldLight,
                                        indicatorColor = palette.gold,
                                        unselectedIconColor = palette.textMuted,
                                        unselectedTextColor = palette.textMuted,
                                    ),
                                    modifier = Modifier.testTag(item.testTag),
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Crossfade(
                            targetState = state.destination,
                            label = "destination_crossfade",
                        ) { dest ->
                            when (dest) {
                                AppDestination.DESK -> DeskScreen(
                                    state = state,
                                    copy = copy,
                                    onSearchChange = viewModel::setSearchQuery,
                                    onDateFilterChange = viewModel::setDateFilter,
                                    onSyncNow = { viewModel.syncHotNews(resetTimer = true, userInitiated = true) },
                                    onDraftTabChange = viewModel::setDraftTab,
                                    onExpandLed = { viewModel.setDestination(AppDestination.LED) },
                                    onOpenAddDraft = { viewModel.setAddDraftDialogVisible(true) },
                                    onSendToPhotocard = viewModel::sendDraftToPhotocard,
                                    onDeleteDraft = viewModel::deleteDraft,
                                    onCopyLink = { url ->
                                        PlatformActions.copyToClipboard(context, url)
                                        viewModel.postMessage(copy.copiedMsg)
                                    },
                                    onShareNative = { headline, url ->
                                        PlatformActions.shareText(context, headline, url)
                                    },
                                    onShareSocial = { platform, headline, url ->
                                        PlatformActions.shareToPlatform(context, platform, headline, url)
                                    },
                                    onOpenExternal = openExternalSafe,
                                )

                                AppDestination.LED -> LedLiveScreen(
                                    state = state,
                                    copy = copy,
                                    onSelectChannelIndex = { idx -> viewModel.selectChannelByIndex(idx) },
                                    onStreamInputChange = viewModel::updateCustomStreamInput,
                                    onApplyStream = viewModel::applyCustomStream,
                                    onOpenExternal = openExternalSafe,
                                    onConfigureSource = { source -> viewModel.setEditingSource(source) },
                                )

                                AppDestination.DIRECTORY -> DirectoryScreen(
                                    state = state,
                                    copy = copy,
                                    onSearchChange = viewModel::setSearchQuery,
                                    onCategorySelect = viewModel::setCategory,
                                    onWatchOnLed = { source -> viewModel.selectChannel(source.id, openLedTab = true) },
                                    onOpenWebsite = openExternalSafe,
                                    onConfigureSource = { source -> viewModel.setEditingSource(source) },
                                )

                                AppDestination.PHOTOCARD -> PhotocardScreen(
                                    state = state,
                                    copy = copy,
                                    onCategoryChange = viewModel::updatePhotocardCategory,
                                    onHeadlineChange = viewModel::updatePhotocardHeadline,
                                    onSublineChange = viewModel::updatePhotocardSubline,
                                    onThemeChange = viewModel::updatePhotocardTheme,
                                    onFormatChange = viewModel::updatePhotocardFormat,
                                    onSaveToGallery = viewModel::savePhotocardToGallery,
                                    onShareCard = viewModel::sharePhotocard,
                                )
                            }
                        }
                    }
                }
            }

            if (state.showReaderToolsSheet) {
                ReaderToolsBottomSheet(
                    copy = copy,
                    fontScale = state.fontScale,
                    highContrast = state.highContrast,
                    onAdjustFont = viewModel::adjustFontScale,
                    onToggleContrast = viewModel::toggleHighContrast,
                    onPrintPdf = { PlatformActions.printEditorialBrief(context, state.filteredDrafts, state.lang) },
                    onOpenUrl = openExternalSafe,
                    onDismiss = { viewModel.setReaderToolsSheetVisible(false) },
                )
            }

            if (state.showAddDraftDialog) {
                AddDraftDialog(
                    copy = copy,
                    onAdd = viewModel::addCustomDraft,
                    onDismiss = { viewModel.setAddDraftDialogVisible(false) },
                )
            }

            val editingSource = state.editingSource
            if (editingSource != null) {
                ConfigureSourceDialog(
                    source = editingSource,
                    copy = copy,
                    onSave = { rss, embed -> viewModel.saveSourceSettings(editingSource.id, rss, embed) },
                    onDismiss = { viewModel.setEditingSource(null) },
                )
            }
        }
    }
}
