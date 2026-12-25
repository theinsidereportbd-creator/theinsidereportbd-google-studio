package com.example.ui.components

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.AppLang
import com.example.data.EditorialRepository
import com.example.data.LocalizedCopy
import com.example.data.MediaSource
import com.example.ui.theme.LocalEditorialPalette

@Composable
fun MastheadHeader(
    lang: AppLang,
    copy: LocalizedCopy,
    onToggleLang: () -> Unit,
    onOpenReaderTools: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalEditorialPalette.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.navyDeep, palette.navyCard),
                ),
            )
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_brand_emblem),
                contentDescription = stringResource(R.string.cd_brand_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, palette.gold, CircleShape),
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.brand_full_name),
                    style = MaterialTheme.typography.headlineLarge,
                    color = palette.goldLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = copy.headerTag,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Language toggle pill — minimum 48.dp touch target
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = palette.navyElevated,
                border = BorderStroke(1.dp, palette.borderGold),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("language_toggle_button")
                    .clickable(onClick = onToggleLang),
            ) {
                Text(
                    text = if (lang == AppLang.BN) "EN" else "বাংলা",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.goldLight,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }

            IconButton(
                onClick = onOpenReaderTools,
                modifier = Modifier.testTag("reader_tools_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Tune,
                    contentDescription = stringResource(R.string.cd_reader_tools),
                    tint = palette.goldLight,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        // Gold hairline divider below masthead
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(palette.goldDeep, palette.gold, palette.goldShine, palette.gold, palette.goldDeep),
                    ),
                ),
        )
    }
}

@Composable
fun BreakingTickerBar(
    label: String,
    tickerText: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalEditorialPalette.current
    var paused by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = palette.navyCard,
        border = BorderStroke(1.dp, palette.gold),
        modifier = modifier
            .fillMaxWidth()
            .testTag("breaking_ticker_bar")
            .clickable { paused = !paused },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(
                            colors = listOf(palette.goldDeep, palette.gold, palette.goldShine, palette.gold),
                        ),
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.navyDeep,
                    maxLines = 1,
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = tickerText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMain,
                    maxLines = 1,
                    overflow = if (paused) TextOverflow.Ellipsis else TextOverflow.Clip,
                    modifier = if (paused) {
                        Modifier
                    } else {
                        Modifier.basicMarquee(
                            iterations = Int.MAX_VALUE,
                            velocity = 42.dp,
                        )
                    },
                )
            }
        }
    }
}

@Composable
fun LivePulseDot(modifier: Modifier = Modifier) {
    val palette = LocalEditorialPalette.current
    val transition = rememberInfiniteTransition(label = "live_pulse")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )
    Box(
        modifier = modifier.size(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .alpha(alpha * 0.45f)
                .clip(CircleShape)
                .background(palette.liveRed),
        )
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(palette.liveRed),
        )
    }
}

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null,
) {
    val palette = LocalEditorialPalette.current
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.gold,
            contentColor = palette.navyDeep,
            disabledContainerColor = palette.gold.copy(alpha = 0.4f),
            disabledContentColor = palette.navyDeep.copy(alpha = 0.6f),
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        modifier = modifier,
    ) {
        if (icon != null) {
            icon()
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun GoldOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
) {
    val palette = LocalEditorialPalette.current
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, palette.borderGold),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = palette.goldLight,
            containerColor = palette.navyDeep.copy(alpha = 0.55f),
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
        modifier = modifier,
    ) {
        if (icon != null) {
            icon()
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LedMonitorFrame(
    channel: MediaSource?,
    copy: LocalizedCopy,
    onOpenExternal: (String) -> Unit,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
) {
    val palette = LocalEditorialPalette.current
    val embedUrl = remember(channel?.embed) {
        EditorialRepository.toEmbedUrl(channel?.embed.orEmpty())
    }
    val externalTarget = channel?.watch?.ifBlank { channel.url }.orEmpty()

    if (embedUrl.isNotEmpty() && interactive && !LocalInspectionMode.current) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF02060D))
                .border(1.5.dp, palette.borderGold, RoundedCornerShape(10.dp)),
        ) {
            val context = LocalContext.current
            val webView = remember(embedUrl) {
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    setBackgroundColor(android.graphics.Color.parseColor("#02060D"))
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mediaPlaybackRequiresUserGesture = false
                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    webViewClient = WebViewClient()
                    webChromeClient = WebChromeClient()
                    loadUrl(
                        embedUrl,
                        mapOf("Referer" to "https://theinsidereportbd.netlify.app/"),
                    )
                }
            }
            DisposableEffect(webView) {
                onDispose {
                    webView.stopLoading()
                    webView.destroy()
                }
            }
            AndroidView(
                factory = { webView },
                modifier = Modifier.fillMaxSize(),
            )
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(palette.navyDeep)
                .border(1.5.dp, palette.borderGold, RoundedCornerShape(10.dp)),
        ) {
            Image(
                painter = painterResource(R.drawable.img_brand_cover),
                contentDescription = stringResource(R.string.cd_led_standby),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.navyCard)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LivePulseDot()
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = channel?.name ?: stringResource(R.string.brand_full_name),
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.goldLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = copy.standbyHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (externalTarget.isNotBlank()) {
                    GoldOutlinedButton(
                        text = copy.openExternal,
                        onClick = { onOpenExternal(externalTarget) },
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
}
