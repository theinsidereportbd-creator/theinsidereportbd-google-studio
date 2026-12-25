package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LocalizedCopy
import com.example.data.MediaSource
import com.example.ui.theme.LocalEditorialPalette
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderToolsBottomSheet(
    copy: LocalizedCopy,
    fontScale: Float,
    highContrast: Boolean,
    onAdjustFont: (Float) -> Unit,
    onToggleContrast: () -> Unit,
    onPrintPdf: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalEditorialPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.navyCard,
        contentColor = palette.textMain,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = copy.readerTools,
                style = MaterialTheme.typography.titleLarge,
                color = palette.goldLight,
            )

            // Font size stepper row
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.navyDeep,
                border = BorderStroke(1.dp, palette.borderGoldSubtle),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = copy.fontSizeLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textMain,
                        )
                        Text(
                            text = "${(fontScale * 100).roundToInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.goldLight,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GoldOutlinedButton(
                            text = "A-",
                            onClick = { onAdjustFont(-0.08f) },
                            modifier = Modifier.testTag("font_decrease_button"),
                            icon = { Icon(Icons.Filled.Remove, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        )
                        GoldOutlinedButton(
                            text = "A+",
                            onClick = { onAdjustFont(0.08f) },
                            modifier = Modifier.testTag("font_increase_button"),
                            icon = { Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        )
                    }
                }
            }

            // High Contrast toggle row
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.navyDeep,
                border = BorderStroke(1.dp, palette.borderGoldSubtle),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Contrast,
                            contentDescription = null,
                            tint = palette.goldLight,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = copy.contrast,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textMain,
                        )
                    }
                    Switch(
                        checked = highContrast,
                        onCheckedChange = { onToggleContrast() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = palette.navyDeep,
                            checkedTrackColor = palette.gold,
                        ),
                        modifier = Modifier.testTag("high_contrast_switch"),
                    )
                }
            }

            // Print / PDF Action
            GoldPrimaryButton(
                text = copy.print,
                onClick = {
                    onDismiss()
                    onPrintPdf()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("print_pdf_button"),
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Print,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )

            HorizontalDivider(color = palette.borderGoldSubtle)

            // Official cover card & editor credit
            Image(
                painter = painterResource(R.drawable.img_brand_cover),
                contentDescription = stringResource(R.string.cd_brand_cover),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(10.dp)),
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${stringResource(R.string.editor_name)} • ${stringResource(R.string.brand_alternate_name)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.goldLight,
                )
                Text(
                    text = copy.editorRole,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                )
            }

            Text(
                text = copy.officialChannels,
                style = MaterialTheme.typography.labelLarge,
                color = palette.goldLight,
            )

            val portalUrl = stringResource(R.string.brand_portal_url)
            val webUrl = stringResource(R.string.brand_website_url)
            val email = stringResource(R.string.brand_email)
            val ytUrl = stringResource(R.string.brand_youtube_url)
            val fbUrl = stringResource(R.string.brand_facebook_url)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GoldOutlinedButton(
                    text = "Portal",
                    onClick = { onOpenUrl(portalUrl) },
                    modifier = Modifier.weight(1f),
                    icon = { Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(16.dp)) },
                )
                GoldOutlinedButton(
                    text = "Blog",
                    onClick = { onOpenUrl(webUrl) },
                    modifier = Modifier.weight(1f),
                    icon = { Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp)) },
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GoldOutlinedButton(
                    text = "Email",
                    onClick = { onOpenUrl("mailto:$email") },
                    modifier = Modifier.weight(1f),
                    icon = { Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(16.dp)) },
                )
                GoldOutlinedButton(
                    text = "YouTube",
                    onClick = { onOpenUrl(ytUrl) },
                    modifier = Modifier.weight(1f),
                    icon = { Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp)) },
                )
            }
            GoldOutlinedButton(
                text = "Facebook",
                onClick = { onOpenUrl(fbUrl) },
                modifier = Modifier.fillMaxWidth(),
                icon = { Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp)) },
            )
        }
    }
}

@Composable
fun AddDraftDialog(
    copy: LocalizedCopy,
    onAdd: (headline: String, source: String, url: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalEditorialPalette.current
    var headline by remember { mutableStateOf("") }
    var source by remember { mutableStateOf("The Inside Report BD Desk") }
    var url by remember { mutableStateOf("https://theinsidereportbd.blogspot.com") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.gold,
        unfocusedBorderColor = palette.borderGoldSubtle,
        focusedTextColor = palette.textMain,
        unfocusedTextColor = palette.textMain,
        focusedLabelColor = palette.goldLight,
        unfocusedLabelColor = palette.textMuted,
        cursorColor = palette.goldLight,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.navyCard,
        title = {
            Text(
                text = copy.addDraftTitle,
                style = MaterialTheme.typography.titleLarge,
                color = palette.goldLight,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = headline,
                    onValueChange = { headline = it },
                    label = { Text(copy.headlineInputLabel) },
                    minLines = 2,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("draft_headline_input"),
                )
                OutlinedTextField(
                    value = source,
                    onValueChange = { source = it },
                    label = { Text(copy.sourceInputLabel) },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("draft_source_input"),
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(copy.urlInputLabel) },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("draft_url_input"),
                )
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = copy.save,
                enabled = headline.isNotBlank(),
                onClick = { onAdd(headline, source, url) },
                modifier = Modifier.testTag("save_draft_button"),
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(copy.cancel, color = palette.textMuted)
            }
        },
    )
}

@Composable
fun ConfigureSourceDialog(
    source: MediaSource,
    copy: LocalizedCopy,
    onSave: (rss: String, embed: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalEditorialPalette.current
    var rss by remember(source.id) { mutableStateOf(source.rss) }
    var embed by remember(source.id) { mutableStateOf(source.embed) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.gold,
        unfocusedBorderColor = palette.borderGoldSubtle,
        focusedTextColor = palette.textMain,
        unfocusedTextColor = palette.textMain,
        focusedLabelColor = palette.goldLight,
        unfocusedLabelColor = palette.textMuted,
        cursorColor = palette.goldLight,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.navyCard,
        title = {
            Column {
                Text(
                    text = copy.configureSourceTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.goldLight,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = source.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = rss,
                    onValueChange = { rss = it },
                    label = { Text(copy.rssLabel) },
                    placeholder = { Text("https://example.com/feed.xml") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("source_rss_input"),
                )
                OutlinedTextField(
                    value = embed,
                    onValueChange = { embed = it },
                    label = { Text(copy.embedLabel) },
                    placeholder = { Text("https://www.youtube.com/watch?v=...") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("source_embed_input"),
                )
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = copy.save,
                onClick = { onSave(rss, embed) },
                modifier = Modifier.testTag("save_source_config_button"),
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(copy.cancel, color = palette.textMuted)
            }
        },
    )
}
