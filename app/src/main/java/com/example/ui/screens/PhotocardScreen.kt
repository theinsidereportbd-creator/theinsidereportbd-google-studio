package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CropLandscape
import androidx.compose.material.icons.filled.CropPortrait
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LocalizedCopy
import com.example.data.PhotocardFormat
import com.example.data.PhotocardTheme
import com.example.ui.EditorialUiState
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.theme.LocalEditorialPalette
import com.example.ui.theme.TextMain

@Composable
fun PhotocardScreen(
    state: EditorialUiState,
    copy: LocalizedCopy,
    onCategoryChange: (String) -> Unit,
    onHeadlineChange: (String) -> Unit,
    onSublineChange: (String) -> Unit,
    onThemeChange: (PhotocardTheme) -> Unit,
    onFormatChange: (PhotocardFormat) -> Unit,
    onSaveToGallery: () -> Unit,
    onShareCard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalEditorialPalette.current
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.gold,
        unfocusedBorderColor = palette.borderGoldSubtle,
        focusedContainerColor = palette.navyDeep,
        unfocusedContainerColor = palette.navyDeep,
        focusedTextColor = palette.textMain,
        unfocusedTextColor = palette.textMain,
        focusedLabelColor = palette.goldLight,
        unfocusedLabelColor = palette.textMuted,
        cursorColor = palette.goldLight,
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 820.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = copy.photoTitle,
                style = MaterialTheme.typography.titleLarge,
                color = palette.goldLight,
            )
        }

        // Official Template Switcher (Blogger 16:9 vs Facebook 9:16)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = copy.photoFormatLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.goldLight,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FormatChip(
                        label = copy.photoFormatBlogger,
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.CropLandscape,
                                contentDescription = null,
                                tint = if (state.cardFormat == PhotocardFormat.BLOGGER_16_9) palette.navyDeep else palette.goldLight,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        selected = state.cardFormat == PhotocardFormat.BLOGGER_16_9,
                        onClick = { onFormatChange(PhotocardFormat.BLOGGER_16_9) },
                        testTag = "photocard_format_blogger",
                        modifier = Modifier.weight(1f),
                    )
                    FormatChip(
                        label = copy.photoFormatFacebook,
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.CropPortrait,
                                contentDescription = null,
                                tint = if (state.cardFormat == PhotocardFormat.FACEBOOK_9_16) palette.navyDeep else palette.goldLight,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        selected = state.cardFormat == PhotocardFormat.FACEBOOK_9_16,
                        onClick = { onFormatChange(PhotocardFormat.FACEBOOK_9_16) },
                        testTag = "photocard_format_facebook",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Live Official Template Preview (16:9 Blogger or 9:16 Facebook portrait)
        item {
            val isFacebook = state.cardFormat == PhotocardFormat.FACEBOOK_9_16
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.navyCard,
                    border = BorderStroke(1.5.dp, palette.gold),
                    modifier = if (isFacebook) {
                        Modifier.widthIn(max = 260.dp).fillMaxWidth()
                    } else {
                        Modifier.fillMaxWidth()
                    },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(if (isFacebook) 9f / 16f else 16f / 9f)
                            .background(palette.navyDeep),
                        contentAlignment = Alignment.Center,
                    ) {
                        val bmp = state.cardPreview
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = stringResource(R.string.cd_photocard_preview),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("photocard_preview_image"),
                            )
                        } else {
                            CircularProgressIndicator(color = palette.goldLight)
                        }
                    }
                }
            }
        }

        // Headline Text / Badge Style Picker
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = copy.photoStyleLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.goldLight,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThemeChip(
                        label = copy.photoThemeNavy,
                        swatch = TextMain,
                        selected = state.cardTheme == PhotocardTheme.NAVY_GOLD,
                        onClick = { onThemeChange(PhotocardTheme.NAVY_GOLD) },
                        testTag = "photocard_theme_navy",
                        modifier = Modifier.weight(1f),
                    )
                    ThemeChip(
                        label = copy.photoThemeCrimson,
                        swatch = palette.liveRed,
                        selected = state.cardTheme == PhotocardTheme.CRIMSON_GOLD,
                        onClick = { onThemeChange(PhotocardTheme.CRIMSON_GOLD) },
                        testTag = "photocard_theme_crimson",
                        modifier = Modifier.weight(1f),
                    )
                    ThemeChip(
                        label = copy.photoThemeObsidian,
                        swatch = palette.gold,
                        selected = state.cardTheme == PhotocardTheme.OBSIDIAN_GOLD,
                        onClick = { onThemeChange(PhotocardTheme.OBSIDIAN_GOLD) },
                        testTag = "photocard_theme_obsidian",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Input Form
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.navyCard,
                border = BorderStroke(1.dp, palette.borderGoldSubtle),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = state.cardCategory,
                        onValueChange = onCategoryChange,
                        label = { Text(copy.photoCatLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("photocard_category_input"),
                    )

                    OutlinedTextField(
                        value = state.cardHeadline,
                        onValueChange = onHeadlineChange,
                        label = { Text(copy.photoHeadlineLabel) },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(8.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("photocard_headline_input"),
                    )

                    OutlinedTextField(
                        value = state.cardSubline,
                        onValueChange = onSublineChange,
                        label = { Text(copy.photoSublineLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("photocard_subline_input"),
                    )
                }
            }
        }

        // Save & Share Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GoldPrimaryButton(
                    text = copy.photoSaveBtn,
                    onClick = onSaveToGallery,
                    enabled = !state.isSavingCard,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("photocard_save_button"),
                    icon = {
                        if (state.isSavingCard) {
                            CircularProgressIndicator(
                                color = palette.navyDeep,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    },
                )

                GoldOutlinedButton(
                    text = copy.photoShareBtn,
                    onClick = onShareCard,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("photocard_share_button"),
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ThemeChip(
    label: String,
    swatch: androidx.compose.ui.graphics.Color,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalEditorialPalette.current
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) palette.navyElevated else palette.navyCard,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) palette.gold else palette.borderGoldSubtle,
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(swatch),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) palette.goldLight else palette.textMain,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun FormatChip(
    label: String,
    icon: @Composable () -> Unit,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalEditorialPalette.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) palette.gold else palette.navyCard,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) palette.goldShine else palette.borderGoldSubtle,
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            icon()
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (selected) palette.navyDeep else palette.goldLight,
                maxLines = 1,
            )
        }
    }
}
