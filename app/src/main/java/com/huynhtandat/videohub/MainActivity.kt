package com.huynhtandat.videohub
import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.webkit.*
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import java.io.ByteArrayInputStream
class MainActivity : AppCompatActivity() {
 private lateinit var webView: WebView
 private var customView: View? = null
 private var customViewCallback: WebChromeClient.CustomViewCallback? = null
 private val adDomains = listOf("doubleclick.net", "googlesyndication.com", "googleadservices.com", "adnxs.com")
 @SuppressLint("SetJavaScriptEnabled")
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val container = FrameLayout(this)
  webView = WebView(this)
  container.addView(webView)
  setContentView(container)
  webView.settings.apply { javaScriptEnabled = true; domStorageEnabled = true; mediaPlaybackRequiresUserGesture = false }
  webView.webViewClient = object : WebViewClient() {
   override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
    val url = request?.url?.toString()?.lowercase() ?: ""
    if (adDomains.any { url.contains(it) } || url.contains("/api/stats/ads")) return WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream(ByteArray(0)))
    return super.shouldInterceptRequest(view, request)
   }
   override fun onPageFinished(view: WebView?, url: String?) {
    super.onPageFinished(view, url)
    view?.evaluateJavascript("setInterval(function(){var s=document.querySelector('.ytp-ad-skip-button,.ytp-ad-skip-button-modern,.ytp-skip-ad-button');if(s)s.click();document.querySelectorAll('ytm-promoted-sparkles-web-renderer,#masthead-ad,.ad-showing video').forEach(function(e){if(e.tagName==='VIDEO')e.currentTime=999;else e.style.display='none';});},800);", null)
   }
  }
  webView.webChromeClient = object : WebChromeClient() {
   override fun onShowCustomView(view: View?, callback: CustomViewCallback?) { customView = view; customViewCallback = callback; container.addView(view); webView.visibility = View.GONE }
   override fun onHideCustomView() { customView?.let { container.removeView(it) }; customView = null; customViewCallback?.onCustomViewHidden(); webView.visibility = View.VISIBLE }
  }
  onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
   override fun handleOnBackPressed() { if (customView != null) webView.webChromeClient?.onHideCustomView() else if (webView.canGoBack()) webView.goBack() else finish() }
  })
  webView.loadUrl("https://youtube.com")
 }
}
