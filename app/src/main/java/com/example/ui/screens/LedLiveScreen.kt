package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LocalizedCopy
import com.example.data.MediaSource
import com.example.ui.EditorialUiState
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LedMonitorFrame
import com.example.ui.components.LivePulseDot
import com.example.ui.theme.LocalEditorialPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LedLiveScreen(
    state: EditorialUiState,
    copy: LocalizedCopy,
    onSelectChannelIndex: (Int) -> Unit,
    onStreamInputChange: (String) -> Unit,
    onApplyStream: () -> Unit,
    onOpenExternal: (String) -> Unit,
    onConfigureSource: (MediaSource) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalEditorialPalette.current
    var dropdownExpanded by remember { mutableStateOf(false) }
    val activeChannel = state.activeChannel
    val tvChannels = remember(state.sources) {
        state.sources.filter {
            it.categoryKey == "tv-news" || it.watch.isNotBlank() || it.embed.isNotBlank()
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.gold,
        unfocusedBorderColor = palette.borderGold,
        focusedContainerColor = palette.navyDeep,
        unfocusedContainerColor = palette.navyDeep,
        focusedTextColor = palette.textMain,
        unfocusedTextColor = palette.textMain,
        focusedPlaceholderColor = palette.textMuted,
        unfocusedPlaceholderColor = palette.textMuted,
        focusedTrailingIconColor = palette.goldLight,
        unfocusedTrailingIconColor = palette.goldLight,
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 960.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Broadcast Studio Monitor Frame
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.navyCard,
                border = BorderStroke(2.dp, palette.gold),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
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
                                text = "${copy.ledPrefix}: ${activeChannel?.name ?: ""}",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.goldLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (activeChannel != null) {
                            IconButton(
                                onClick = { onConfigureSource(activeChannel) },
                                modifier = Modifier.testTag("led_configure_source_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = stringResource(R.string.cd_settings),
                                    tint = palette.goldLight,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    LedMonitorFrame(
                        channel = activeChannel,
                        copy = copy,
                        onOpenExternal = onOpenExternal,
                        interactive = true,
                    )

                    // Channel Dropdown Selector
                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = { dropdownExpanded = !dropdownExpanded },
                    ) {
                        OutlinedTextField(
                            value = activeChannel?.name.orEmpty(),
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.LiveTv,
                                    contentDescription = null,
                                    tint = palette.goldLight,
                                )
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded)
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("channel_dropdown"),
                        )
                        ExposedDropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false },
                            containerColor = palette.navyCard,
                        ) {
                            state.sources.forEachIndexed { idx, source ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = source.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (idx == state.currentChannelIdx) palette.goldLight else palette.textMain,
                                        )
                                    },
                                    onClick = {
                                        dropdownExpanded = false
                                        onSelectChannelIndex(idx)
                                    },
                                )
                            }
                        }
                    }

                    // Custom YouTube Live/Embed URL Input
                    OutlinedTextField(
                        value = state.customStreamInput,
                        onValueChange = onStreamInputChange,
                        placeholder = {
                            Text(
                                text = copy.streamPlaceholder,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_stream_input"),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GoldPrimaryButton(
                            text = copy.applyStream,
                            onClick = onApplyStream,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("apply_stream_button"),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                        )

                        GoldOutlinedButton(
                            text = copy.openExternal,
                            onClick = {
                                val target = activeChannel?.watch?.ifBlank { activeChannel.url }.orEmpty()
                                onOpenExternal(target)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_channel_external_button"),
                            icon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                        )
                    }
                }
            }
        }

        // Quick Channel Switcher Section Header
        item {
            Text(
                text = copy.liveChannels,
                style = MaterialTheme.typography.titleMedium,
                color = palette.goldLight,
            )
        }

        items(tvChannels, key = { it.id }) { source ->
            val isSelected = source.id == activeChannel?.id
            val originalIdx = state.sources.indexOfFirst { it.id == source.id }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) palette.navyElevated else palette.navyCard,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) palette.gold else palette.borderGoldSubtle,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_channel_${source.id}")
                    .clickable { if (originalIdx >= 0) onSelectChannelIndex(originalIdx) },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        if (isSelected) {
                            LivePulseDot()
                        } else {
                            Icon(
                                imageVector = Icons.Filled.LiveTv,
                                contentDescription = null,
                                tint = palette.gold,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = source.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isSelected) palette.goldLight else palette.textMain,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = copy.navCategories[source.categoryKey] ?: source.categoryKey,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted,
                            )
                        }
                    }

                    if (source.embed.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = palette.goldContainer,
                            border = BorderStroke(1.dp, palette.borderGold),
                        ) {
                            Text(
                                text = copy.liveReadyBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.goldLight,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
