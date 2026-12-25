package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LocalizedCopy
import com.example.data.MediaSource
import com.example.data.NewsCategory
import com.example.ui.EditorialUiState
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.theme.LocalEditorialPalette

@Composable
fun DirectoryScreen(
    state: EditorialUiState,
    copy: LocalizedCopy,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onWatchOnLed: (MediaSource) -> Unit,
    onOpenWebsite: (String) -> Unit,
    onConfigureSource: (MediaSource) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalEditorialPalette.current
    val sources = state.filteredSources

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 260.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = copy.dirTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.goldLight,
                )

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
                        .testTag("directory_search_input"),
                )

                // Horizontal 14-category filter chip rail matching the HTML hub
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    NewsCategory.entries.forEach { cat ->
                        val selected = state.activeCategory == cat.key
                        val label = copy.navCategories[cat.key] ?: cat.key
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) palette.gold else palette.navyCard,
                            border = BorderStroke(1.dp, if (selected) palette.gold else palette.borderGoldSubtle),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("category_chip_${cat.key}")
                                .clickable { onCategorySelect(cat.key) },
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) palette.navyDeep else palette.textMain,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            )
                        }
                    }
                }
            }
        }

        if (sources.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.navyCard,
                    border = BorderStroke(1.dp, palette.borderGoldSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            tint = palette.gold.copy(alpha = 0.7f),
                            modifier = Modifier.size(36.dp),
                        )
                        Text(
                            text = copy.emptySources,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textMuted,
                        )
                    }
                }
            }
        } else {
            items(sources, key = { it.id }) { source ->
                MediaSourceCard(
                    source = source,
                    categoryLabel = copy.navCategories[source.categoryKey] ?: source.categoryKey,
                    copy = copy,
                    onWatchOnLed = { onWatchOnLed(source) },
                    onOpenWebsite = { onOpenWebsite(source.url) },
                    onConfigure = { onConfigureSource(source) },
                )
            }
        }
    }
}

@Composable
private fun MediaSourceCard(
    source: MediaSource,
    categoryLabel: String,
    copy: LocalizedCopy,
    onWatchOnLed: () -> Unit,
    onOpenWebsite: () -> Unit,
    onConfigure: () -> Unit,
) {
    val palette = LocalEditorialPalette.current

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = palette.navyCard,
        border = BorderStroke(1.dp, palette.borderGoldSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = palette.goldContainer,
                        border = BorderStroke(1.dp, palette.borderGoldSubtle),
                    ) {
                        Text(
                            text = categoryLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.goldLight,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    if (source.rss.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = palette.navyElevated,
                            border = BorderStroke(1.dp, palette.borderGold),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RssFeed,
                                    contentDescription = null,
                                    tint = palette.goldLight,
                                    modifier = Modifier.size(12.dp),
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = copy.rssActiveBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.goldLight,
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onConfigure,
                    modifier = Modifier.testTag("configure_source_${source.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = palette.goldLight,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            Text(
                text = source.name,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textMain,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GoldPrimaryButton(
                    text = copy.watchLed,
                    onClick = onWatchOnLed,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("watch_led_${source.id}"),
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.LiveTv,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                        )
                    },
                )

                if (source.url.isNotBlank()) {
                    GoldOutlinedButton(
                        text = copy.websiteBtn,
                        onClick = onOpenWebsite,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("website_${source.id}"),
                        icon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                            )
                        },
                    )
                }
            }
        }
    }
}
