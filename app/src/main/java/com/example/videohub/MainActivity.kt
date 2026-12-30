package com.example.videohub

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.EditText
import android.widget.Button
import android.graphics.Color
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import android.graphics.Typeface
import android.text.InputType

class MainActivity : ComponentActivity() {
    private lateinit var webView: WebView
    private lateinit var addressInput: EditText
    private lateinit var status: TextView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(16, 17, 20))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(10))
            setBackgroundColor(Color.rgb(16, 17, 20))
        }
        val logo = TextView(this).apply {
            text = "▶"
            textSize = 24f
            setTextColor(Color.rgb(230, 33, 23))
            setTypeface(null, Typeface.BOLD)
        }
        val title = TextView(this).apply {
            text = " Video Hub"
            textSize = 20f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
        }
        header.addView(logo)
        header.addView(title)
        page.addView(header)

        val searchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(4), dp(12), dp(10))
        }
        addressInput = EditText(this).apply {
            hint = "Tìm video, kênh..."
            setSingleLine(true)
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            inputType = InputType.TYPE_CLASS_TEXT
            textSize = 15f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setPadding(dp(14), 0, dp(14), 0)
            setBackgroundColor(Color.rgb(40, 42, 48))
            layoutParams = LinearLayout.LayoutParams(0, dp(46), 1f)
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    search(addressInput.text.toString()); true
                } else false
            }
        }
        val searchButton = Button(this).apply {
            text = "Tìm"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(190, 35, 28))
            layoutParams = LinearLayout.LayoutParams(dp(64), dp(46)).apply {
                leftMargin = dp(8)
            }
            setOnClickListener { search(addressInput.text.toString()) }
        }
        searchRow.addView(addressInput)
        searchRow.addView(searchButton)
        page.addView(searchRow)

        val shortcuts = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(12), 0, dp(12), dp(8))
        }
        listOf("Trang chủ", "Thịnh hành", "Âm nhạc").forEachIndexed { index, label ->
            val chip = TextView(this).apply {
                text = label
                textSize = 13f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                setPadding(dp(14), dp(8), dp(14), dp(8))
                setBackgroundColor(if (index == 0) Color.rgb(190, 35, 28) else Color.rgb(45, 47, 53))
                setOnClickListener {
                    when (index) {
                        0 -> webView.loadUrl("https://m.youtube.com/")
                        1 -> webView.loadUrl("https://m.youtube.com/feed/trending")
                        else -> webView.loadUrl("https://m.youtube.com/channel/UC-9-kyTW8ZkZNDHQJ6FgpwQ")
                    }
                }
            }
            shortcuts.addView(chip, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { rightMargin = dp(8) })
        }
        page.addView(shortcuts)

        status = TextView(this).apply {
            text = "Đang mở YouTube"
            textSize = 11f
            setTextColor(Color.LTGRAY)
            setPadding(dp(14), dp(3), dp(14), dp(5))
        }
        page.addView(status)

        webView = WebView(this).apply {
            setBackgroundColor(Color.rgb(16, 17, 20))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = true
            settings.loadsImagesAutomatically = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                    status.text = "Đang tải nội dung..."
                }
                override fun onPageFinished(view: WebView?, url: String?) {
                    status.text = "Video Hub • Nội dung được cung cấp bởi YouTube"
                }
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val url = request?.url ?: return false
                    return if (url.scheme == "http" || url.scheme == "https") {
                        false
                    } else {
                        try { startActivity(Intent(Intent.ACTION_VIEW, url)); true }
                        catch (_: Exception) { true }
                    }
                }
            }
        }
        page.addView(webView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        setContentView(page)
        webView.loadUrl("https://m.youtube.com/")

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) webView.goBack() else finish()
            }
        })
    }

    private fun search(query: String) {
        val q = query.trim()
        if (q.isNotEmpty()) {
            webView.loadUrl("https://m.youtube.com/results?search_query=" + Uri.encode(q))
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }
}
