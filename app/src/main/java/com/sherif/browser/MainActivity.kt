package com.sherif.browser

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var browser: WebView
    private lateinit var addressBar: EditText
    private lateinit var pageStatus: TextView
    private var showingHome = true

    private val background = Color.rgb(12, 14, 20)
    private val surface = Color.rgb(25, 29, 39)
    private val blue = Color.rgb(55, 145, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(165, 174, 190)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = background
        window.navigationBarColor = background
        buildInterface()
        if (savedInstanceState == null) showHome()
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(background)
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(10))
        }
        val brand = TextView(this).apply {
            text = "S"
            textSize = 21f
            gravity = Gravity.CENTER
            setTextColor(white)
            setBackgroundColor(blue)
            layoutParams = LinearLayout.LayoutParams(dp(42), dp(44)).apply { marginEnd = dp(9) }
        }
        addressBar = EditText(this).apply {
            hint = "ابحث أو اكتب عنوان الموقع"
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 14f
            singleLine = true
            imeOptions = EditorInfo.IME_ACTION_GO
            setPadding(dp(14), 0, dp(14), 0)
            setBackgroundColor(surface)
            layoutParams = LinearLayout.LayoutParams(0, dp(44), 1f)
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_GO || actionId == EditorInfo.IME_ACTION_DONE) {
                    navigate(text.toString())
                    true
                } else false
            }
        }
        top.addView(brand)
        top.addView(addressBar)
        root.addView(top)

        browser = WebView(this).apply {
            setBackgroundColor(white)
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                loadsImagesAutomatically = true
                javaScriptCanOpenWindowsAutomatically = false
                setSupportMultipleWindows(false)
                allowFileAccess = false
                allowContentAccess = true
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                safeBrowsingEnabled = true
                builtInZoomControls = true
                displayZoomControls = false
                mediaPlaybackRequiresUserGesture = true
            }
            CookieManager.getInstance().setAcceptCookie(true)
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                    showingHome = url == "https://sherif.browser/"
                    pageStatus.text = "جارٍ تحميل الصفحة…"
                }
                override fun onPageFinished(view: WebView?, url: String?) {
                    if (!url.isNullOrBlank() && !url.startsWith("about:")) addressBar.setText(url)
                    pageStatus.text = "تم التحميل"
                }
                override fun onReceivedError(
                    view: WebView?, request: WebResourceRequest?,
                    error: android.webkit.WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) pageStatus.text = "تعذر تحميل الصفحة"
                }
                override fun shouldOverrideUrlLoading(
                    view: WebView?, request: WebResourceRequest?
                ): Boolean {
                    val uri = request?.url ?: return false
                    val scheme = uri.scheme?.lowercase()
                    if (scheme == "http" || scheme == "https") return false
                    return try {
                        startActivity(Intent(Intent.ACTION_VIEW, uri))
                        true
                    } catch (_: Exception) {
                        Toast.makeText(this@MainActivity, "لا يوجد تطبيق لفتح هذا الرابط", Toast.LENGTH_SHORT).show()
                        true
                    }
                }
            }
            webChromeClient = WebChromeClient()
            setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                enqueueDownload(url, userAgent, contentDisposition, mimeType)
            }
        }
        root.addView(browser, LinearLayout.LayoutParams(-1, 0, 1f))

        pageStatus = TextView(this).apply {
            text = "جاهز"
            textSize = 11f
            setTextColor(muted)
            setPadding(dp(14), dp(5), dp(14), dp(5))
            setBackgroundColor(surface)
        }
        root.addView(pageStatus)

        val navigation = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            setBackgroundColor(surface)
            setPadding(dp(4), dp(5), dp(4), dp(5))
        }
        addNavButton(navigation, "⌂") { showHome() }
        addNavButton(navigation, "‹") { if (browser.canGoBack()) browser.goBack() }
        addNavButton(navigation, "›") { if (browser.canGoForward()) browser.goForward() }
        addNavButton(navigation, "↻") { browser.reload() }
        addNavButton(navigation, "×") { browser.stopLoading(); pageStatus.text = "تم إيقاف التحميل" }
        root.addView(navigation)
        setContentView(root)
    }

    private fun addNavButton(parent: LinearLayout, label: String, action: () -> Unit) {
        parent.addView(TextView(this).apply {
            text = label
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(white)
            layoutParams = LinearLayout.LayoutParams(0, dp(46), 1f)
            setOnClickListener { action() }
        })
    }

    private fun navigate(rawInput: String) {
        val input = rawInput.trim()
        if (input.isEmpty()) return
        val target = when {
            input.startsWith("https://", true) || input.startsWith("http://", true) -> input
            input.contains(" ") || !input.contains(".") -> "https://www.google.com/search?q=" + Uri.encode(input)
            else -> "https://$input"
        }
        showingHome = false
        browser.loadUrl(target)
    }

    private fun showHome() {
        showingHome = true
        addressBar.setText("")
        pageStatus.text = "الصفحة الرئيسية"
        val homeHtml = """
            <!doctype html><html lang="ar" dir="rtl">
            <head><meta name="viewport" content="width=device-width, initial-scale=1"><meta charset="utf-8">
            <style>
              *{box-sizing:border-box}
              body{margin:0;min-height:100vh;background:#0c0e14;color:#fff;font-family:Arial,sans-serif;display:grid;place-items:center}
              main{width:min(100%,520px);padding:28px;text-align:center}
              .logo{width:78px;height:78px;border-radius:23px;background:#3791ff;margin:0 auto 18px;display:grid;place-items:center;font-size:43px;font-weight:bold}
              h1{font-size:25px;margin:0 0 9px;direction:ltr}
              p{color:#a5aebe;margin:0 0 30px}
              .links{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:12px}
              a{background:#191d27;border:1px solid #30394b;border-radius:15px;padding:19px 8px;color:#fff;text-decoration:none;font-size:14px}
            </style></head>
            <body><main><div class="logo">S</div><h1>SHERIF BROWSER</h1>
            <p>تصفّح الإنترنت بطريقتك</p>
            <div class="links">
              <a href="https://www.google.com">Google</a>
              <a href="https://www.youtube.com">YouTube</a>
              <a href="https://www.wikipedia.org">Wikipedia</a>
              <a href="https://www.facebook.com">Facebook</a>
            </div></main></body></html>
        """.trimIndent()
        browser.loadDataWithBaseURL("https://sherif.browser/", homeHtml, "text/html", "UTF-8", null)
    }

    private fun enqueueDownload(url: String, userAgent: String?, disposition: String?, mimeType: String?) {
        try {
            val request = DownloadManager.Request(Uri.parse(url)).apply {
                mimeType?.let { setMimeType(it) }
                userAgent?.let { addRequestHeader("User-Agent", it) }
                CookieManager.getInstance().getCookie(url)?.let { addRequestHeader("Cookie", it) }
                setTitle(URLUtil.guessFileName(url, disposition, mimeType))
                setDescription("SHERIF BROWSER")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    URLUtil.guessFileName(url, disposition, mimeType)
                )
                setAllowedOverMetered(true)
                setAllowedOverRoaming(false)
            }
            (getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
            Toast.makeText(this, "بدأ التنزيل — تابع الإشعار", Toast.LENGTH_LONG).show()
        } catch (_: Exception) {
            Toast.makeText(this, "تعذر بدء التنزيل", Toast.LENGTH_SHORT).show()
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::browser.isInitialized && browser.canGoBack() && !showingHome) browser.goBack()
        else showHome()
    }

    override fun onDestroy() {
        if (::browser.isInitialized) {
            browser.stopLoading()
            browser.destroy()
        }
        super.onDestroy()
    }
}
