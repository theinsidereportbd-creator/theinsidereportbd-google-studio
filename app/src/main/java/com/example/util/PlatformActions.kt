package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.text.TextUtils
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.AppLang
import com.example.data.DraftItem
import com.example.data.EditorialRepository
import java.net.URLEncoder

object PlatformActions {

    fun openExternalUrl(context: Context, rawUrl: String): Boolean {
        val url = rawUrl.trim()
        if (!EditorialRepository.isSafeWebUrl(url) && !url.startsWith("mailto:")) return false
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun copyToClipboard(context: Context, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("The Inside Report BD", text))
    }

    fun shareText(context: Context, headline: String, url: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, headline)
            putExtra(Intent.EXTRA_TEXT, "$headline\n$url\n\n— The Inside Report BD")
        }
        try {
            context.startActivity(Intent.createChooser(intent, "Share Story"))
        } catch (_: Exception) {
            // Ignore when no share activity exists.
        }
    }

    fun shareToPlatform(context: Context, platform: String, headline: String, url: String) {
        val encU = URLEncoder.encode(url, "UTF-8")
        val encT = URLEncoder.encode(headline, "UTF-8")
        val shareUrl = when (platform) {
            "facebook" -> "https://www.facebook.com/sharer/sharer.php?u=$encU"
            "whatsapp" -> "https://wa.me/?text=$encT%20$encU"
            "x" -> "https://twitter.com/intent/tweet?text=$encT&url=$encU"
            else -> url
        }
        openExternalUrl(context, shareUrl)
    }

    fun printEditorialBrief(context: Context, drafts: List<DraftItem>, lang: AppLang) {
        val rows = drafts.joinToString("\n") { d ->
            val safeHeadline = TextUtils.htmlEncode(d.localizedHeadline(lang))
            val safeSource = TextUtils.htmlEncode(d.source)
            val safeDate = TextUtils.htmlEncode(d.date)
            val safeUrl = TextUtils.htmlEncode(d.url)
            """
            <div style="border:1px solid #cbd5e1;border-left:4px solid #a46d0a;padding:12px 14px;margin-bottom:10px;border-radius:6px;">
              <div style="font-size:12px;color:#475569;margin-bottom:4px;">$safeSource &bull; $safeDate &bull; ${d.views} views</div>
              <div style="font-size:16px;font-weight:700;color:#021334;margin-bottom:4px;">$safeHeadline</div>
              <div style="font-size:11px;color:#64748b;">$safeUrl</div>
            </div>
            """.trimIndent()
        }

        val html = """
            <!DOCTYPE html>
            <html>
            <head><meta charset="UTF-8"/></head>
            <body style="font-family:sans-serif;padding:24px;color:#0f172a;">
              <h1 style="margin:0;color:#011c49;border-bottom:2px solid #dea11c;padding-bottom:8px;">The Inside Report BD (TIR-BD)</h1>
              <p style="font-size:12px;color:#475569;margin:6px 0 18px;">
                সত্য-ন্যায়-সচ্ছতা-জনস্বার্থ | Truth &middot; Justice &middot; Transparency &middot; Public Interest<br/>
                Founder &amp; Editor-in-Chief: MD. Abdullah Ebnea Siddeq (Ashik) &bull; https://theinsidereportbd.netlify.app/
              </p>
              $rows
            </body>
            </html>
        """.trimIndent()

        val webView = WebView(context)
        webView.settings.javaScriptEnabled = false
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                val adapter = view?.createPrintDocumentAdapter("The_Inside_Report_BD_Brief")
                if (printManager != null && adapter != null) {
                    printManager.print(
                        "The Inside Report BD — Editorial Brief",
                        adapter,
                        PrintAttributes.Builder().build(),
                    )
                }
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }
}
