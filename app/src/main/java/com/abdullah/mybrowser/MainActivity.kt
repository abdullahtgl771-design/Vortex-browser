package com.vortex.browser

import android.Manifest
import android.content.pm.PackageManager
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import android.provider.Settings
import android.text.format.Formatter
import android.util.Base64
import android.view.WindowManager
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.app.AlertDialog
import android.app.DownloadManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.RenderEffect
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.speech.RecognizerIntent
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.util.Xml
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.*
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DownloadItem(val name: String, val url: String, val path: String, val ms: Long, val id: Long = -1L)
class Rule(var host: String, var css: String, var js: String, var on: Boolean)
class Tool(val kind: Int, val title: String, val sub: String, val action: () -> Unit)
class HistItem(val t: String, val u: String, val ms: Long)

class IconView(ctx: Context, private val kind: Int) : View(ctx) {
    var tint: Int = Color.parseColor("#8A8798")
    var count: Int = 1
    var ratio: Float = 0.54f
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val t = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val rect = RectF()

    init {
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.strokeJoin = Paint.Join.ROUND
        t.style = Paint.Style.FILL
        t.textAlign = Paint.Align.CENTER
        t.typeface = Typeface.DEFAULT_BOLD
        isClickable = true
    }

    override fun drawableStateChanged() {
        super.drawableStateChanged()
        invalidate()
    }

    override fun setPressed(pressed: Boolean) {
        super.setPressed(pressed)
        animate().cancel()
        alpha = if (pressed) 0.72f else 1f
    }

    override fun onDraw(c: Canvas) {
        val size = minOf(width, height) * ratio
        val a = if (isPressed) 110 else 255
        p.color = tint; p.alpha = a; t.color = tint; t.alpha = a
        c.save()
        c.translate(width / 2f - size / 2f, height / 2f - size / 2f)
        c.scale(size / 24f, size / 24f)
        p.strokeWidth = 2f
        path.reset()
        when (kind) {
            0 -> { path.moveTo(19f, 12f); path.lineTo(5f, 12f); path.moveTo(12f, 5f); path.lineTo(5f, 12f); path.lineTo(12f, 19f); c.drawPath(path, p) }
            2 -> { path.moveTo(3f, 11f); path.lineTo(12f, 3f); path.lineTo(21f, 11f); path.moveTo(5f, 9.5f); path.lineTo(5f, 21f); path.lineTo(19f, 21f); path.lineTo(19f, 9.5f); path.moveTo(10f, 21f); path.lineTo(10f, 15f); path.lineTo(14f, 15f); path.lineTo(14f, 21f); c.drawPath(path, p) }
            3 -> { c.drawRoundRect(4f, 4f, 20f, 20f, 5f, 5f, p); t.textSize = 10f; c.drawText(count.toString(), 12f, 15.5f, t) }
            4 -> { c.drawCircle(12f, 5f, 1.9f, t); c.drawCircle(12f, 12f, 1.9f, t); c.drawCircle(12f, 19f, 1.9f, t) }
            5 -> { c.drawRoundRect(9f, 2f, 15f, 14f, 3f, 3f, p); rect.set(5f, 5f, 19f, 19f); c.drawArc(rect, 0f, 180f, false, p); c.drawLine(12f, 19f, 12f, 22f, p); c.drawLine(8f, 22f, 16f, 22f, p) }
            6 -> { c.drawCircle(10.5f, 10.5f, 6.5f, p); c.drawLine(15.5f, 15.5f, 21f, 21f, p) }
            7 -> { c.drawLine(6f, 6f, 18f, 18f, p); c.drawLine(18f, 6f, 6f, 18f, p) }
            8 -> { path.moveTo(9f, 5f); path.lineTo(16f, 12f); path.lineTo(9f, 19f); c.drawPath(path, p) }
            9 -> { c.drawLine(12f, 5f, 12f, 19f, p); c.drawLine(5f, 12f, 19f, 12f, p) }
            10 -> { path.moveTo(12f, 3f); path.lineTo(20f, 6f); path.lineTo(20f, 12f); path.quadTo(20f, 18f, 12f, 21f); path.quadTo(4f, 18f, 4f, 12f); path.lineTo(4f, 6f); path.close(); c.drawPath(path, p); c.drawLine(9f, 9f, 15f, 15f, p) }
            11 -> { path.moveTo(5f, 11f); path.lineTo(8f, 4f); path.lineTo(16f, 4f); path.lineTo(19f, 11f); c.drawPath(path, p); c.drawLine(3f, 11f, 21f, 11f, p); c.drawCircle(8f, 16.5f, 2.6f, p); c.drawCircle(16f, 16.5f, 2.6f, p); c.drawLine(10.6f, 16f, 13.4f, 16f, p) }
            13 -> { path.moveTo(4f, 9f); path.lineTo(4f, 4f); path.lineTo(9f, 4f); path.moveTo(15f, 4f); path.lineTo(20f, 4f); path.lineTo(20f, 9f); path.moveTo(20f, 15f); path.lineTo(20f, 20f); path.lineTo(15f, 20f); path.moveTo(9f, 20f); path.lineTo(4f, 20f); path.lineTo(4f, 15f); c.drawPath(path, p) }
            14 -> { c.drawRoundRect(3f, 4f, 21f, 16f, 2f, 2f, p); c.drawLine(12f, 16f, 12f, 20f, p); c.drawLine(8f, 20f, 16f, 20f, p) }
            15 -> { c.drawLine(12f, 4f, 12f, 15f, p); path.moveTo(7f, 10f); path.lineTo(12f, 15f); path.lineTo(17f, 10f); c.drawPath(path, p); c.drawLine(5f, 19f, 19f, 19f, p) }
            16 -> { c.drawCircle(6f, 12f, 2.4f, p); c.drawCircle(18f, 6f, 2.4f, p); c.drawCircle(18f, 18f, 2.4f, p); c.drawLine(8.2f, 11f, 15.8f, 7f, p); c.drawLine(8.2f, 13f, 15.8f, 17f, p) }
            19 -> { path.moveTo(8f, 7f); path.lineTo(3f, 12f); path.lineTo(8f, 17f); path.moveTo(16f, 7f); path.lineTo(21f, 12f); path.lineTo(16f, 17f); c.drawPath(path, p); c.drawLine(14f, 5f, 10f, 19f, p) }
            21 -> { rect.set(4.5f, 4.5f, 19.5f, 19.5f); p.strokeWidth = 2f; c.drawArc(rect, 0f, 310f, false, p); path.moveTo(15f, 16.5f); path.lineTo(19.5f, 14.5f); path.lineTo(17.5f, 10f); c.drawPath(path, p) }
            22 -> { path.moveTo(17f, 17f); path.lineTo(7f, 7f); path.moveTo(7f, 15f); path.lineTo(7f, 7f); path.lineTo(15f, 7f); c.drawPath(path, p) }
            23 -> { c.drawCircle(12f, 12f, 9f, p); path.moveTo(12f, 7f); path.lineTo(12f, 12f); path.lineTo(15.5f, 14f); c.drawPath(path, p) }
            24 -> { c.drawLine(4f, 7f, 20f, 7f, p); path.moveTo(9f, 7f); path.lineTo(9f, 4f); path.lineTo(15f, 4f); path.lineTo(15f, 7f); path.moveTo(6f, 7f); path.lineTo(7f, 20f); path.lineTo(17f, 20f); path.lineTo(18f, 7f); path.moveTo(10f, 11f); path.lineTo(10f, 16f); path.moveTo(14f, 11f); path.lineTo(14f, 16f); c.drawPath(path, p) }
            25 -> { c.drawCircle(12f, 12f, 9f, p); t.textSize = 13f; c.drawText("?", 12f, 16.4f, t) }
            26 -> { c.drawRoundRect(3f, 9f, 21f, 19f, 2.5f, 2.5f, p); path.moveTo(7f, 5f); path.quadTo(12f, 1.5f, 17f, 5f); c.drawPath(path, p) }
            27 -> { c.drawCircle(12f, 12f, 8.5f, p); c.drawCircle(9f, 8.5f, 1.4f, t); c.drawCircle(15f, 8.5f, 1.4f, t); c.drawCircle(8.5f, 14.5f, 1.4f, t); c.drawCircle(15.5f, 14.5f, 1.4f, t) }
            28 -> { c.drawRoundRect(3f, 4f, 21f, 20f, 4f, 4f, p); c.drawLine(7f, 8f, 17f, 8f, p); c.drawLine(7f, 12f, 17f, 12f, p); c.drawLine(7f, 16f, 13f, 16f, p); c.drawCircle(18f, 17f, 2f, t) }
            29 -> { c.drawLine(12f, 2.5f, 12f, 8f, p); c.drawLine(12f, 16f, 12f, 21.5f, p); c.drawLine(2.5f, 12f, 8f, 12f, p); c.drawLine(16f, 12f, 21.5f, 12f, p); c.drawLine(5.2f, 5.2f, 8.5f, 8.5f, p); c.drawLine(15.5f, 15.5f, 18.8f, 18.8f, p); c.drawLine(18.8f, 5.2f, 15.5f, 8.5f, p); c.drawLine(8.5f, 15.5f, 5.2f, 18.8f, p) }
            30 -> { c.drawRoundRect(3f, 4f, 21f, 20f, 3f, 3f, p); c.drawCircle(16f, 9f, 2f, p); path.moveTo(4f, 17f); path.lineTo(9f, 12f); path.lineTo(13f, 16f); path.lineTo(16f, 13f); path.lineTo(20f, 17f); c.drawPath(path, p) }
            31 -> { rect.set(4.5f, 4.5f, 19.5f, 19.5f); c.drawArc(rect, 35f, 290f, false, p); path.moveTo(17f, 3.5f); path.lineTo(20f, 8f); path.lineTo(14.8f, 8.3f); c.drawPath(path, p) }
            33 -> { c.drawCircle(12f, 12f, 9f, p); c.drawCircle(8f, 9f, 1.4f, t); c.drawCircle(13f, 7f, 1.4f, t); c.drawCircle(17f, 11f, 1.4f, t); c.drawCircle(9f, 16f, 1.4f, t); path.moveTo(14f, 20f); path.quadTo(17f, 18f, 19f, 16f); c.drawPath(path, p) }
            34 -> { c.drawCircle(12f, 12f, 4f, p); c.drawLine(12f, 2f, 12f, 5f, p); c.drawLine(12f, 19f, 12f, 22f, p); c.drawLine(2f, 12f, 5f, 12f, p); c.drawLine(19f, 12f, 22f, 12f, p); c.drawLine(4.8f, 4.8f, 7f, 7f, p); c.drawLine(17f, 17f, 19.2f, 19.2f, p); c.drawLine(17f, 7f, 19.2f, 4.8f, p); c.drawLine(4.8f, 19.2f, 7f, 17f, p) }
            35 -> { path.moveTo(17.5f, 3.5f); path.quadTo(8f, 4f, 8f, 12f); path.quadTo(8f, 20f, 17.5f, 20.5f); path.quadTo(12f, 23f, 6f, 19f); path.quadTo(1f, 12f, 6f, 5f); path.quadTo(11f, 1f, 17.5f, 3.5f); c.drawPath(path, p) }
        }
        c.restore()
    }
}

class PullLayout(ctx: Context) : FrameLayout(ctx) {
    var canPull: () -> Boolean = { false }
    var onRefresh: () -> Unit = {}
    private val density = ctx.resources.displayMetrics.density
    private val ind = IconView(ctx, 21)
    private val slop = ViewConfiguration.get(ctx).scaledTouchSlop
    private val maxPull = 110f * density
    private val trigger = 70f * density
    private var startX = 0f
    private var startY = 0f
    private var atTop = false
    private var pulling = false
    private var drag = 0f
    private var refreshing = false
    private var spin: ObjectAnimator? = null

    init {
        val bg = GradientDrawable()
        bg.shape = GradientDrawable.OVAL
        bg.setColor(Color.parseColor("#2A2150"))
        bg.setStroke((1 * density).toInt(), Color.parseColor("#55FFFFFF"))
        ind.background = bg; ind.tint = Color.parseColor("#B9A8FF"); ind.isClickable = false; ind.alpha = 0f; ind.translationY = -60f * density
    }

    fun attach() {
        val l = FrameLayout.LayoutParams((40 * density).toInt(), (40 * density).toInt())
        l.gravity = Gravity.CENTER_HORIZONTAL
        addView(ind, l)
    }

    override fun onInterceptTouchEvent(e: MotionEvent): Boolean {
        if (refreshing) return false
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> { startX = e.x; startY = e.y; atTop = canPull(); pulling = false }
            MotionEvent.ACTION_MOVE -> {
                val dy = e.y - startY
                val dx = e.x - startX
                if (!pulling && atTop && dy > slop && dy > Math.abs(dx) * 1.5f) pulling = true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { /* keep interception until onTouchEvent finishes the gesture */ }
        }
        return pulling
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (!pulling) return super.onTouchEvent(e)
        when (e.actionMasked) {
            MotionEvent.ACTION_MOVE -> {
                drag = ((e.y - startY) * 0.5f).coerceIn(0f, maxPull)
                ind.alpha = (drag / trigger).coerceIn(0f, 1f)
                ind.translationY = -44f * density + drag
                ind.rotation = drag * 4f
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                val fire = e.actionMasked == MotionEvent.ACTION_UP && drag >= trigger
                pulling = false
                if (fire) startRefresh() else hide()
                drag = 0f
            }
        }
        return true
    }

    private fun startRefresh() {
        refreshing = true
        ind.animate().translationY(24f * density).alpha(1f).setDuration(150).start()
        val a = ObjectAnimator.ofFloat(ind, View.ROTATION, ind.rotation, ind.rotation + 360f)
        a.duration = 700; a.repeatCount = ValueAnimator.INFINITE; a.interpolator = LinearInterpolator(); a.start()
        spin = a
        onRefresh()
        postDelayed({ finish() }, 6000L)
    }

    fun finish() {
        if (!refreshing) return
        refreshing = false
        spin?.cancel()
        hide()
    }

    private fun hide() {
        ind.animate().translationY(-60f * density).alpha(0f).setDuration(220).start()
    }
}


class ScheduledDownloadReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val url = intent.getStringExtra("url") ?: return
        try {
            var name = URLUtil.guessFileName(url, null, "video/*")
            val folder = intent.getStringExtra("folder") ?: "Aether"
            val request = DownloadManager.Request(Uri.parse(url))
            request.setTitle(name)
            request.setDescription("Scheduled by Aether Browser")
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            intent.getStringExtra("ua")?.let { request.addRequestHeader("User-Agent", it) }
            CookieManager.getInstance().getCookie(url)?.let { request.addRequestHeader("Cookie", it) }
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, folder + "/" + name)
            val id = (context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
            val prefs = context.getSharedPreferences("vortex", Context.MODE_PRIVATE)
            val history = try { JSONArray(prefs.getString("dl_hist", "[]") ?: "[]") } catch (_: Exception) { JSONArray() }
            val item = JSONObject()
            item.put("n", name)
            item.put("u", url)
            item.put("p", Environment.getExternalStorageDirectory().path + "/Download/" + folder + "/" + name)
            item.put("ms", System.currentTimeMillis())
            item.put("id", id)
            history.put(item)
            prefs.edit().putString("dl_hist", history.toString()).apply()
        } catch (_: Exception) { }
    }
}

class MainActivity : Activity() {

    private val tabs = mutableListOf<WebView>()
    private val incog = HashSet<WebView>()
    private val thumbs = HashMap<WebView, Bitmap>()
    private var cur = -1
    private lateinit var pull: PullLayout
    private lateinit var container: FrameLayout
    private lateinit var overlay: FrameLayout
    private lateinit var urlBar: TextView
    private lateinit var progress: ProgressBar
    private lateinit var pill: LinearLayout
    private lateinit var pillBg: GradientDrawable
    private lateinit var spacer: View
    private lateinit var homeBtn: IconView
    private lateinit var plusBtn: IconView
    private lateinit var tabsBtn: IconView
    private lateinit var menuBtn: IconView
    private lateinit var prefs: SharedPreferences

    private val rules = mutableListOf<Rule>()
    private val webHist = mutableListOf<HistItem>()
    private val searchHist = mutableListOf<String>()
    private val downloadHist = mutableListOf<DownloadItem>()
    private val handler = Handler(Looper.getMainLooper())
    private val cloudSyncRunnable = object : Runnable {
        override fun run() {
            if (isFinishing) return
            syncAetherCloud()
            handler.postDelayed(this, 30_000L)
        }
    }
    private lateinit var toolbarGroup: LinearLayout
    private lateinit var fs: FrameLayout
    private lateinit var fsTop: LinearLayout
    private lateinit var fsTitle: TextView
    private lateinit var fsSpeed: TextView
    private lateinit var fsFit: TextView
    private lateinit var hudBox: LinearLayout
    private lateinit var hudText: TextView
    private lateinit var hudBar: ProgressBar
    private var tbH = 0
    private var toolbarShown = true

    // fullscreen video player state
    private var fsView: View? = null
    private var fsCallback: WebChromeClient.CustomViewCallback? = null
    private var oldBrightness = -1f
    private var fsOrient = 0
    private var speedIdx = 1
    private var fitIdx = 0
    private var fsNoJsToast = false
    private var gDownX = 0f
    private var gDownY = 0f
    private var gMode = 0
    private var gStartVal = 0f
    private var gActive = false
    private var gSkip = false
    private var dtActive = false
    private var lastTapMs = 0L
    private var lastTapX = 0f
    private var downMs = 0L
    private var hudRunnable: Runnable? = null
    private var barRunnable: Runnable? = null
    private val speeds = floatArrayOf(0.5f, 1f, 1.25f, 1.5f, 2f)
    private val fits = arrayOf("Fit", "Fill", "Stretch")
    private val dlFolder: String get() = prefs.getString("download_folder", "Aether") ?: "Aether"
    private val dlPath: String get() = "/storage/emulated/0/Download/" + dlFolder
    private val dnsCache = java.util.concurrent.ConcurrentHashMap<String, Boolean>()

    @Volatile private var suggestToken = 0
    @Volatile private var feedBusy = false
    private var forceFeed = false
    private var overlayGen = 0
    private var toolboxPopup: PopupWindow? = null
    private var toolboxContent: LinearLayout? = null
    private var toolboxBackdrop: View? = null
    private var overlayAnchor: View? = null
    private var overlayMotion: AnimatorSet? = null
    private var overlayStartScale = 0.14f
    private var backdropBlurMotion: android.animation.ValueAnimator? = null
    private var backdropBlurRadius = 0f
    private var overlayCloseDown = false
    private var pendingPerm: PermissionRequest? = null
    private var pendingGeoOrigin: String? = null
    private var pendingGeoCb: GeolocationPermissions.Callback? = null
    private var fileCallback: ValueCallback<Array<Uri>>? = null
    private val REQ_HOME_BG = 79

    private var themeMode = "purple"
    private var mainFrame: FrameLayout? = null
    private var appRoot: FrameLayout? = null
    private var maintenanceLayer: FrameLayout? = null
    private var maintenanceActive = false
    private var adblock = true
    private var desktop = false
    private var engineIdx = 0
    private var backgroundAudioEnabled = true
    @Volatile private var mediaPlaying = false
    private var mediaReceiverRegistered = false
    private var detectedVideoUrl: String? = null
    private var videoQuickButton: TextView? = null
    private val mediaQueue = mutableListOf<String>()
    private val mediaControlReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val action = intent?.getStringExtra(MediaPlaybackService.EXTRA_CONTROL) ?: return
            val js = if (action == "play") "document.querySelectorAll('video,audio').forEach(m=>{if(m.paused)m.play().catch(()=>{})})" else "document.querySelectorAll('video,audio').forEach(m=>m.pause())"
            tabs.getOrNull(cur)?.evaluateJavascript(js, null)
        }
    }
    private var feedIdx = 0
    private val showGreeting = true

    private val feedbackUrl = "https://www.facebook.com/share/1CSSRcHBTv/"
    private val homeUrl = "https://aether.local/"
    private val dohUrl: String get() = when (prefs.getString("secure_dns_provider", "adguard")) { "cloudflare" -> "https://cloudflare-dns.com/dns-query"; "google" -> "https://dns.google/dns-query"; else -> "https://dns.adguard-dns.com/dns-query" }

    private val engines = listOf(
        Pair("Google", "https://www.google.com/search?q="),
        Pair("DuckDuckGo", "https://duckduckgo.com/?q="),
        Pair("Bing", "https://www.bing.com/search?q=")
    )

    private val feeds = listOf(
        Pair("Bangla", "https://news.google.com/rss?hl=bn&gl=BD&ceid=BD:bn"),
        Pair("English", "https://news.google.com/rss?hl=en-BD&gl=BD&ceid=BD:en")
    )

    private val cBg: Int get() = when (themeMode) {
        "light" -> Color.parseColor("#F6F5FA")
        "oled" -> Color.BLACK
        else -> Color.parseColor("#07070C")
    }
    private val cGray: Int get() = when (themeMode) {
        "light" -> Color.parseColor("#393642")
        "oled" -> Color.parseColor("#B8B8C2")
        else -> Color.parseColor("#B2B0C2")
    }
    private val cAccent: Int get() = when (themeMode) {
        "light" -> Color.parseColor("#6845D8")
        "oled" -> Color.parseColor("#B69CFF")
        else -> Color.parseColor("#9A86FF")
    }
    private val cText: Int get() = if (themeMode == "light") Color.parseColor("#191625") else Color.parseColor("#FFFFFF")

    private val mp = ViewGroup.LayoutParams.MATCH_PARENT
    private val wc = ViewGroup.LayoutParams.WRAP_CONTENT

    private val blocked = listOf(
        "doubleclick.net", "googlesyndication.com", "googleadservices.com",
        "adservice.google.com", "adnxs.com", "taboola.com", "outbrain.com",
        "popads.net", "propellerads.com", "adsterra.com", "exoclick.com"
    )
    private val desktopUa = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("vortex", MODE_PRIVATE)
        ensureFeatureDefaults()
        themeMode = prefs.getString("theme", "purple") ?: "purple"
        if (themeMode !in listOf("purple", "light", "oled")) themeMode = "purple"
        engineIdx = prefs.getInt("engine", 0).coerceIn(0, engines.size - 1)
        backgroundAudioEnabled = prefs.getBoolean("background_audio", true)
        feedIdx = prefs.getInt("feed", 0).coerceIn(0, feeds.size - 1)
        loadRules()
        loadHistory()
        loadDownloads()
        applyNativeTheme()
        buildUi()
        maintenanceActive = prefs.getBoolean("aether_maintenance_active", false)
        requestNotificationPermissionOnLaunch()
        registerMediaReceiver()
        applyMaintenanceState(maintenanceActive, prefs.getString("aether_maintenance_message", "Aether Browser is temporarily under maintenance.") ?: "Aether Browser is temporarily under maintenance.")
        syncAetherCloud()
        val launchUrl = intent?.data?.toString()
        if (!launchUrl.isNullOrBlank()) newTab(launchUrl) else restoreSession()
    }

    override fun onPause() {
        handler.removeCallbacks(cloudSyncRunnable)
        saveSession()
        if (!backgroundAudioEnabled) {
            tabs.forEach { it.onPause() }
            tabs.firstOrNull()?.pauseTimers()
        }
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        tabs.firstOrNull()?.resumeTimers()
        tabs.forEach { it.onResume() }
        if (::prefs.isInitialized) {
            handler.removeCallbacks(cloudSyncRunnable)
            syncAetherCloud()
            handler.postDelayed(cloudSyncRunnable, 30_000L)
        }
    }

    private val aetherApiBase = "https://aether-admin-abdullah-hossain.vercel.app"

    private fun syncAetherCloud() {
        val now = System.currentTimeMillis()
        if (now - prefs.getLong("aether_last_sync", 0L) < 30 * 1000L) return
        prefs.edit().putLong("aether_last_sync", now).apply()
        Thread {
            var connection: HttpURLConnection? = null
            try {
                connection = (URL("$aetherApiBase/api/public/config").openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 6000
                    readTimeout = 6000
                    setRequestProperty("Accept", "application/json")
                }
                val data = connection.inputStream.bufferedReader().use { it.readText() }
                val root = JSONObject(data)
                val config = root.optJSONObject("remote_config") ?: JSONObject()
                if (config.has("homepage_discover")) {
                    prefs.edit().putBoolean("discover_enabled", config.optBoolean("homepage_discover", true)).apply()
                }
                if (config.has("homepage_shortcuts")) {
                    prefs.edit().putBoolean("cloud_homepage_shortcuts_enabled", config.optBoolean("homepage_shortcuts", true)).apply()
                }
                val maintenance = root.optBoolean("maintenance", false)
                val message = root.optString("maintenance_message", "Aether Browser is temporarily under maintenance.")
                runOnUiThread {
                    if (isFinishing) return@runOnUiThread
                    refreshHomeIfVisible()
                    applyMaintenanceState(maintenance, message)
                    if (!maintenance) {
                        val announcement = root.optJSONObject("announcement")
                        val announcementId = announcement?.optString("id", "") ?: ""
                        if (announcement != null && announcementId.isNotBlank() &&
                            prefs.getString("aether_last_announcement", "") != announcementId) {
                            prefs.edit().putString("aether_last_announcement", announcementId).apply()
                            AlertDialog.Builder(this)
                                .setTitle(announcement.optString("title", "Aether Browser announcement"))
                                .setMessage(announcement.optString("body", ""))
                                .setPositiveButton("Got it", null)
                                .show()
                        } else {
                            val release = root.optJSONObject("latest_release")
                            val releaseVersion = release?.optString("version", "") ?: ""
                            if (release != null && releaseVersion.isNotBlank() &&
                                prefs.getString("aether_last_release_prompt", "") != releaseVersion) {
                                prefs.edit().putString("aether_last_release_prompt", releaseVersion).apply()
                                val downloadUrl = release.optString("download_url", "")
                                val builder = AlertDialog.Builder(this)
                                    .setTitle("Aether Browser update · $releaseVersion")
                                    .setMessage(release.optString("title", "A new version is available.") + "\n\n" + release.optString("notes", ""))
                                    .setNegativeButton("Later", null)
                                if (downloadUrl.startsWith("https://")) {
                                    builder.setPositiveButton("Download") { _, _ ->
                                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(downloadUrl)))
                                    }
                                } else builder.setPositiveButton("OK", null)
                                builder.show()
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                // Remote admin config is optional; browser remains usable offline.
            } finally {
                connection?.disconnect()
            }
        }.start()
    }

    private fun requestNotificationPermissionOnLaunch() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            window.decorView.post {
                if (!isFinishing && !isDestroyed &&
                    checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 901)
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun registerMediaReceiver() {
        if (mediaReceiverRegistered) return
        val filter = IntentFilter(MediaPlaybackService.ACTION_MEDIA_CONTROL)
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(mediaControlReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        else registerReceiver(mediaControlReceiver, filter)
        mediaReceiverRegistered = true
    }

    private fun onWebMediaState(playing: Boolean, title: String?, hasVideo: Boolean) {
        mediaPlaying = playing
        if (playing) {
            val intent = Intent(this, MediaPlaybackService::class.java).apply {
                action = MediaPlaybackService.ACTION_START
                putExtra(MediaPlaybackService.EXTRA_TITLE, title?.take(180)?.ifBlank { "Media playing" } ?: "Media playing")
                putExtra(MediaPlaybackService.EXTRA_PLAYING, true)
            }
            try { if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent) } catch (_: Exception) { }
        } else if (mediaReceiverRegistered) {
            val intent = Intent(this, MediaPlaybackService::class.java).apply {
                action = MediaPlaybackService.ACTION_UPDATE
                putExtra(MediaPlaybackService.EXTRA_TITLE, title?.take(180)?.ifBlank { "Media paused" } ?: "Media paused")
                putExtra(MediaPlaybackService.EXTRA_PLAYING, false)
            }
            try { startService(intent) } catch (_: Exception) { }
        }
     }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (fsView != null) {
            exitFullscreen()
            return
        }
        if (toolboxPopup?.isShowing == true) { dismissToolbox(true); return }
        if (overlay.visibility == View.VISIBLE) {
            closeOverlay()
            return
        }
        val w = tabs.getOrNull(cur)
        if (w != null && w.canGoBack()) w.goBack()
        else if (tabs.size > 1) closeTabAt(cur)
        else finish()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 77 && resultCode == RESULT_OK) {
            val list = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val text = list?.firstOrNull()
            if (!text.isNullOrBlank()) submitQuery(text)
        }
        if (requestCode == 78) {
            val cb = fileCallback
            fileCallback = null
            cb?.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultCode, data))
        }
        if (requestCode == REQ_HOME_BG && resultCode == RESULT_OK) data?.data?.let { saveHomeBackground(it) }
    }


    private fun saveSession() {
        if (!::prefs.isInitialized) return
        val saved = JSONArray()
        var active = 0
        var kept = 0
        for (i in tabs.indices) {
            val w = tabs[i]
            if (incog.contains(w)) continue
            val raw = w.url
            val url = if (raw.isNullOrBlank() || shown(raw).isEmpty() || raw.startsWith(homeUrl)) "home" else raw
            saved.put(url)
            if (i == cur) active = kept
            kept++
        }
        if (saved.length() == 0) saved.put("home")
        prefs.edit().putString("session_tabs", saved.toString()).putInt("session_current", active.coerceIn(0, saved.length() - 1)).apply()
    }

    private fun restoreSession() {
        val raw = prefs.getString("session_tabs", null)
        val saved = try { if (raw.isNullOrBlank()) JSONArray() else JSONArray(raw) } catch (_: Exception) { JSONArray() }
        if (saved.length() == 0) { newTab("home"); return }
        val active = prefs.getInt("session_current", 0).coerceIn(0, saved.length() - 1)
        for (i in 0 until saved.length()) {
            val url = saved.optString(i, "home")
            newTab(if (url == "home") "home" else url)
        }
        if (tabs.isNotEmpty()) switchTo(active.coerceIn(0, tabs.size - 1))
    }

    private fun hasPerm(p: String) = checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 91) {
            val req = pendingPerm
            pendingPerm = null
            if (req != null) {
                val allowed = ArrayList<String>()
                for (r in req.resources) {
                    if (r == PermissionRequest.RESOURCE_VIDEO_CAPTURE && hasPerm(Manifest.permission.CAMERA)) allowed.add(r)
                    if (r == PermissionRequest.RESOURCE_AUDIO_CAPTURE && hasPerm(Manifest.permission.RECORD_AUDIO)) allowed.add(r)
                }
                if (allowed.isEmpty()) req.deny() else req.grant(allowed.toTypedArray())
            }
        }
        if (requestCode == 92) {
            val cb = pendingGeoCb
            val origin = pendingGeoOrigin
            pendingGeoCb = null
            pendingGeoOrigin = null
            if (cb != null && origin != null) {
                val ok = hasPerm(Manifest.permission.ACCESS_FINE_LOCATION) || hasPerm(Manifest.permission.ACCESS_COARSE_LOCATION)
                cb.invoke(origin, ok, false)
            }
        }
    }

    private fun grantWeb(req: PermissionRequest, cam: Boolean, mic: Boolean) {
        val list = ArrayList<String>()
        if (cam) list.add(PermissionRequest.RESOURCE_VIDEO_CAPTURE)
        if (mic) list.add(PermissionRequest.RESOURCE_AUDIO_CAPTURE)
        req.grant(list.toTypedArray())
    }

    private fun handleWebPermission(req: PermissionRequest) {
        val needCam = req.resources.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE)
        val needMic = req.resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)
        if (!needCam && !needMic) {
            req.deny()
            return
        }
        val what = if (needCam && needMic) "camera and microphone" else if (needCam) "camera" else "microphone"
        val host = req.origin.host ?: "This site"
        AlertDialog.Builder(this)
            .setTitle("Permission request")
            .setMessage(host + " wants to use your " + what + ".")
            .setPositiveButton("Allow") { _, _ ->
                val need = ArrayList<String>()
                if (needCam && !hasPerm(Manifest.permission.CAMERA)) need.add(Manifest.permission.CAMERA)
                if (needMic && !hasPerm(Manifest.permission.RECORD_AUDIO)) need.add(Manifest.permission.RECORD_AUDIO)
                if (need.isEmpty()) {
                    grantWeb(req, needCam, needMic)
                } else {
                    pendingPerm?.deny()
                    pendingPerm = req
                    requestPermissions(need.toTypedArray(), 91)
                }
            }
            .setNegativeButton("Block") { _, _ -> req.deny() }
            .setOnCancelListener { req.deny() }
            .show()
    }

    private fun handleGeo(origin: String, cb: GeolocationPermissions.Callback) {
        val host = hostOf(origin) ?: origin
        AlertDialog.Builder(this)
            .setTitle("Location request")
            .setMessage(host + " wants to know your location.")
            .setPositiveButton("Allow") { _, _ ->
                if (hasPerm(Manifest.permission.ACCESS_FINE_LOCATION)) {
                    cb.invoke(origin, true, false)
                } else {
                    pendingGeoCb = cb
                    pendingGeoOrigin = origin
                    requestPermissions(
                        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                        92
                    )
                }
            }
            .setNegativeButton("Block") { _, _ -> cb.invoke(origin, false, false) }
            .setOnCancelListener { cb.invoke(origin, false, false) }
            .show()
    }

    private class DlRow(val bar: ProgressBar, val sub: TextView)

    private fun loadDownloads() {
        try {
            val raw = prefs.getString("dl_hist", "[]") ?: "[]"
            val a = JSONArray(raw)
            for (i in 0 until a.length()) {
                val o = a.getJSONObject(i)
                downloadHist.add(
                    DownloadItem(o.getString("n"), o.getString("u"), o.optString("p"), o.getLong("ms"), o.optLong("id", -1L))
                )
            }
        } catch (e: Exception) {
        }
    }

    private fun saveDownloads() {
        val a = JSONArray()
        for (d in downloadHist) {
            val o = JSONObject()
            o.put("n", d.name)
            o.put("u", d.url)
            o.put("p", d.path)
            o.put("ms", d.ms)
            o.put("id", d.id)
            a.put(o)
        }
        prefs.edit().putString("dl_hist", a.toString()).apply()
    }

    private fun resolveDownloadFileName(url: String, contentDisposition: String?, mime: String?): String {
        var name = URLUtil.guessFileName(url, contentDisposition, mime)
        if (!name.endsWith(".bin", true)) return name

        val base = name.substringBeforeLast(".", name).ifBlank { "download" }
        val urlName = Uri.parse(url).lastPathSegment.orEmpty()
        var extension = urlName.substringAfterLast(".", "").takeIf {
            it.isNotBlank() && it.length <= 8 && it.matches(Regex("[A-Za-z0-9]+")) && !it.equals("bin", true)
        }

        val cleanMime = mime?.substringBefore(";")?.trim()?.lowercase(Locale.ROOT)
        if (extension.isNullOrBlank() && !cleanMime.isNullOrBlank()) {
            extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(cleanMime)
            if (extension.isNullOrBlank()) {
                extension = when {
                    cleanMime == "video/*" -> "mp4"
                    cleanMime == "audio/*" -> "mp3"
                    cleanMime == "image/*" -> "jpg"
                    else -> null
                }
            }
        }
        return if (!extension.isNullOrBlank()) "$base.$extension" else base
    }

    private fun startDownload(dlUrl: String, ua: String?, cd: String?, mime: String?) {
        if (prefBool("download_duplicate_check", true) && downloadHist.any { it.url == dlUrl }) { toast("This URL is already in your download list"); return }
        var fileName = resolveDownloadFileName(dlUrl, cd, mime)
        if (prefBool("download_auto_rename", true)) {
            val base = fileName.substringBeforeLast(".", fileName)
            val ext = fileName.substringAfterLast(".", "").takeIf { fileName.contains(".") }.orEmpty()
            var n = 1
            while (downloadHist.any { it.name.equals(fileName, true) }) fileName = base + " (" + n++ + ")" + if (ext.isNotEmpty()) ".$ext" else ""
        }
        try {
            val req = DownloadManager.Request(Uri.parse(dlUrl))
            if (mime != null && !mime.contains("*")) req.setMimeType(mime)
            if (ua != null) req.addRequestHeader("User-Agent", ua)
            val cookie = CookieManager.getInstance().getCookie(dlUrl)
            if (cookie != null) req.addRequestHeader("Cookie", cookie)
            req.setTitle(fileName)
            req.setNotificationVisibility(if (prefBool("download_notifications", true)) DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED else DownloadManager.Request.VISIBILITY_VISIBLE)
            req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, dlFolder + "/" + fileName)
            val dm = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
            val id = dm.enqueue(req)
            downloadHist.add(0, DownloadItem(fileName, dlUrl, dlPath + "/" + fileName, System.currentTimeMillis(), id))
            while (downloadHist.size > 200) downloadHist.removeAt(downloadHist.size - 1)
            saveDownloads()
            toast("Downloading " + fileName + "  (Toolbox > Downloads)")
        } catch (e: Exception) {
            toast("This file cannot be downloaded directly")
        }
    }

    // returns [status, bytesSoFar, totalBytes] or null if the system no longer knows this download
    private fun queryDl(id: Long): LongArray? {
        val dm = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
        val c = dm.query(DownloadManager.Query().setFilterById(id))
        try {
            if (c != null && c.moveToFirst()) {
                val st = c.getInt(c.getColumnIndex(DownloadManager.COLUMN_STATUS))
                val so = c.getLong(c.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
                val tot = c.getLong(c.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
                return longArrayOf(st.toLong(), so, tot)
            }
        } catch (e: Exception) {
        } finally {
            c?.close()
        }
        return null
    }

    private fun dlPct(st: LongArray): Int =
        if (st[2] > 0) (st[1] * 100 / st[2]).toInt().coerceIn(0, 100) else 0

    // 1 video, 2 audio, 3 other
    private fun dlCat(name: String): Int {
        val n = name.lowercase()
        if (n.endsWith(".mp4") || n.endsWith(".mkv") || n.endsWith(".webm") || n.endsWith(".avi") ||
            n.endsWith(".mov") || n.endsWith(".3gp") || n.endsWith(".m4v")
        ) return 1
        if (n.endsWith(".mp3") || n.endsWith(".wav") || n.endsWith(".aac") || n.endsWith(".m4a") ||
            n.endsWith(".ogg") || n.endsWith(".flac") || n.endsWith(".opus")
        ) return 2
        return 3
    }

    private fun dlSubtitle(d: DownloadItem, st: LongArray?, fmt: SimpleDateFormat, speed: Long): String {
        val date = fmt.format(Date(d.ms))
        if (st == null) return "File removed  |  " + date
        val status = st[0].toInt()
        return when (status) {
            DownloadManager.STATUS_SUCCESSFUL ->
                Formatter.formatFileSize(this, if (st[2] > 0) st[2] else st[1]) + "  |  " + date
            DownloadManager.STATUS_FAILED -> "Failed  |  " + date
            DownloadManager.STATUS_PAUSED -> "Paused  " + dlPct(st) + "%  |  " + date
            DownloadManager.STATUS_PENDING -> "Waiting...  |  " + date
            else -> {
                val totalTxt = if (st[2] > 0) Formatter.formatFileSize(this, st[2]) else "?"
                val spTxt = if (speed > 0L) "  |  " + Formatter.formatFileSize(this, speed) + "/s" else ""
                "Downloading " + dlPct(st) + "%  |  " + Formatter.formatFileSize(this, st[1]) + " of " + totalTxt + spTxt
            }
        }
    }

    private fun openDownloaded(d: DownloadItem) {
        if (d.id < 0) {
            toast("File info missing")
            return
        }
        val st = queryDl(d.id)
        if (st == null || st[0].toInt() != DownloadManager.STATUS_SUCCESSFUL) {
            toast("File is not ready")
            return
        }
        val dm = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
        val uri = dm.getUriForDownloadedFile(d.id)
        if (uri == null) {
            toast("File not found")
            return
        }
        val mime = dm.getMimeTypeForDownloadedFile(d.id) ?: "*/*"
        val i = Intent(Intent.ACTION_VIEW)
        i.setDataAndType(uri, mime)
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        try {
            startActivity(i)
        } catch (e: Exception) {
            toast("No app found to open this file")
        }
    }

    private fun confirmDeleteDownload(d: DownloadItem, after: () -> Unit) {
        val st = if (d.id >= 0) queryDl(d.id) else null
        val code = if (st != null) st[0].toInt() else -1
        val running = code == DownloadManager.STATUS_RUNNING || code == DownloadManager.STATUS_PENDING ||
            code == DownloadManager.STATUS_PAUSED
        val items = if (running) arrayOf("Cancel download") else arrayOf("Remove from list", "Delete file too")
        AlertDialog.Builder(this)
            .setTitle(d.name)
            .setItems(items) { _, i ->
                if ((running || i == 1) && d.id >= 0) {
                    try {
                        (getSystemService(DOWNLOAD_SERVICE) as DownloadManager).remove(d.id)
                    } catch (e: Exception) {
                    }
                }
                downloadHist.remove(d)
                saveDownloads()
                after()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun dlRow(
        d: DownloadItem,
        st: LongArray?,
        fmt: SimpleDateFormat,
        rows: HashMap<Long, DlRow>,
        onChange: () -> Unit
    ): View {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.setPadding(dp(6), dp(10), dp(6), dp(10))

        val ext = d.name.substringAfterLast('.', "").uppercase().take(4)
        val badge = TextView(this)
        badge.text = if (ext.isEmpty()) "FILE" else ext
        badge.gravity = Gravity.CENTER
        badge.textSize = 11f
        badge.setTextColor(cAccent)
        badge.typeface = Typeface.DEFAULT_BOLD
        badge.background = glass(12, 0x28, 0x10)

        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        val t1 = TextView(this)
        t1.text = d.name
        t1.textSize = 15f
        t1.setTextColor(cText)
        t1.maxLines = 1
        t1.ellipsize = TextUtils.TruncateAt.END
        val t2 = TextView(this)
        t2.text = dlSubtitle(d, st, fmt, 0L)
        t2.textSize = 12f
        t2.setTextColor(cGray)
        t2.maxLines = 1
        t2.ellipsize = TextUtils.TruncateAt.END
        val pb = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        pb.max = 100
        pb.progressTintList = ColorStateList.valueOf(cAccent)
        val code = if (st != null) st[0].toInt() else -1
        val running = code == DownloadManager.STATUS_RUNNING || code == DownloadManager.STATUS_PENDING ||
            code == DownloadManager.STATUS_PAUSED
        pb.visibility = if (running) View.VISIBLE else View.GONE
        pb.progress = if (st != null) dlPct(st) else 0
        col.addView(t1)
        col.addView(t2)
        val pbl = lp(mp, dp(3))
        pbl.topMargin = dp(6)
        col.addView(pb, pbl)

        val del = IconView(this, 24)
        del.ratio = 0.45f
        del.tint = cGray
        del.setOnClickListener { confirmDeleteDownload(d, onChange) }

        val bl = lp(dp(46), dp(46))
        bl.rightMargin = dp(12)
        row.addView(badge, bl)
        row.addView(col, lp(0, wc, 1f))
        row.addView(del, lp(dp(40), dp(40)))
        row.setOnClickListener { openDownloaded(d) }
        pressAnim(row)

        if (d.id >= 0) rows[d.id] = DlRow(pb, t2)
        return row
    }

    private fun showDownloadsPage() {
        var fcat = 0
        val page = LinearLayout(this)
        page.orientation = LinearLayout.VERTICAL
        page.background = bgGradient()
        page.setPadding(dp(12), dp(24), dp(12), 0)

        val head = LinearLayout(this)
        head.orientation = LinearLayout.HORIZONTAL
        head.gravity = Gravity.CENTER_VERTICAL
        val title = TextView(this)
        title.text = "Downloads"
        title.textSize = 22f
        title.setTextColor(cText)
        title.setPadding(dp(6), 0, 0, 0)
        val trash = IconView(this, 24)
        val close = IconView(this, 7)
        close.setOnClickListener { closeOverlay() }
        head.addView(title, lp(0, wc, 1f))
        head.addView(trash, lp(dp(44), dp(44)))
        head.addView(close, lp(dp(44), dp(44)))

        val storage = LinearLayout(this)
        storage.orientation = LinearLayout.VERTICAL
        storage.setPadding(dp(6), dp(10), dp(6), dp(6))
        val sText = TextView(this)
        sText.textSize = 12.5f
        sText.setTextColor(cGray)
        var usedFrac = 0f
        try {
            val sf = StatFs(Environment.getExternalStorageDirectory().path)
            val total = sf.totalBytes
            val free = sf.availableBytes
            sText.text = "Storage: " + Formatter.formatFileSize(this, free) + " free of " +
                Formatter.formatFileSize(this, total)
            if (total > 0) usedFrac = (total - free).toFloat() / total.toFloat()
        } catch (e: Exception) {
            sText.text = "Storage"
        }
        val barBg = LinearLayout(this)
        barBg.orientation = LinearLayout.HORIZONTAL
        val bgd = GradientDrawable()
        bgd.cornerRadius = dp(4).toFloat()
        bgd.setColor(Color.argb(0x30, 255, 255, 255))
        barBg.background = bgd
        val fillV = View(this)
        val fd = GradientDrawable()
        fd.cornerRadius = dp(4).toFloat()
        fd.setColor(cAccent)
        fillV.background = fd
        val uf = usedFrac.coerceIn(0.02f, 1f)
        barBg.addView(fillV, lp(0, dp(6), uf))
        barBg.addView(View(this), lp(0, dp(6), 1.02f - uf))
        storage.addView(sText)
        val locText = TextView(this)
        locText.text = "Saved in: " + dlPath
        locText.textSize = 12f
        locText.setTextColor(cAccent)
        locText.setPadding(0, dp(2), 0, 0)
        storage.addView(locText)
        val sbl = lp(mp, dp(6))
        sbl.topMargin = dp(8)
        storage.addView(barBg, sbl)

        var searchQuery = ""
        val searchBox = EditText(this)
        searchBox.hint = "Search downloads"
        searchBox.setSingleLine(true)
        searchBox.setTextColor(cText)
        searchBox.setHintTextColor(cGray)
        searchBox.background = glass(16, 0x28, 0x14)
        searchBox.setPadding(dp(14), dp(8), dp(14), dp(8))
        val chipViews = ArrayList<TextView>()
        val chipsRow = LinearLayout(this)
        chipsRow.orientation = LinearLayout.HORIZONTAL
        chipsRow.setPadding(0, dp(8), 0, dp(8))
        for (n in arrayOf("All", "Videos", "Audio", "Other")) {
            val c = pillTab(n)
            chipViews.add(c)
            chipsRow.addView(c, cellLp())
        }

        val sv = ScrollView(this)
        val list = LinearLayout(this)
        list.orientation = LinearLayout.VERTICAL
        list.setPadding(0, dp(4), 0, dp(24))
        sv.addView(list)

        val rows = HashMap<Long, DlRow>()
        val last = HashMap<Long, Int>()
        val spd = HashMap<Long, LongArray>()
        val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())

        fun refresh() {
            list.removeAllViews()
            rows.clear()
            for ((i, c) in chipViews.withIndex()) styleTab(c, i == fcat)
            val items = downloadHist.filter { (fcat == 0 || dlCat(it.name) == fcat) && (searchQuery.isEmpty() || it.name.contains(searchQuery, true)) }
            if (items.isEmpty()) {
                val tv = TextView(this)
                tv.text = "No downloads yet"
                tv.setTextColor(cGray)
                tv.gravity = Gravity.CENTER
                tv.setPadding(0, dp(50), 0, 0)
                list.addView(tv)
                return
            }
            for (d in items) {
                val st = if (d.id >= 0) queryDl(d.id) else null
                if (st != null) last[d.id] = st[0].toInt()
                list.addView(dlRow(d, st, fmt, rows) { refresh() })
            }
        }

        searchBox.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { searchQuery = s?.toString()?.trim().orEmpty(); refresh() }
            override fun afterTextChanged(s: Editable?) {}
        })
        for ((i, c) in chipViews.withIndex()) {
            c.setOnClickListener {
                fcat = i
                refresh()
            }
        }
        trash.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Clear download list")
                .setMessage("Remove all items from this list? Downloaded files stay on your phone.")
                .setPositiveButton("Clear") { _, _ ->
                    downloadHist.clear()
                    saveDownloads()
                    refresh()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
        refresh()

        page.addView(head)
        page.addView(storage)
        page.addView(searchBox, lp(mp, dp(44)))
        page.addView(chipsRow)
        page.addView(sv, lp(mp, 0, 1f))
        openOverlay(page)

        // live progress while this page is open
        val gen = overlayGen
        val tick = object : Runnable {
            override fun run() {
                if (gen != overlayGen || overlay.visibility != View.VISIBLE) return
                var changed = false
                for (d in downloadHist) {
                    val r = rows[d.id] ?: continue
                    val st = queryDl(d.id)
                    val code = if (st != null) st[0].toInt() else -1
                    if (code != (last[d.id] ?: -2)) {
                        changed = true
                        last[d.id] = code
                    }
                    if (st != null) {
                        val now = System.currentTimeMillis()
                        val prev = spd[d.id]
                        var speed = 0L
                        if (prev != null && now > prev[1]) speed = ((st[1] - prev[0]) * 1000L) / (now - prev[1])
                        if (speed < 0L) speed = 0L
                        spd[d.id] = longArrayOf(st[1], now)
                        r.sub.text = dlSubtitle(d, st, fmt, speed)
                        r.bar.progress = dlPct(st)
                    }
                }
                if (changed) refresh()
                handler.postDelayed(this, 1000L)
            }
        }
        handler.postDelayed(tick, 1000L)
    }


    // ---------- Toolbar hide on scroll ----------

    private fun hideToolbar() {
        if (!toolbarShown) return
        toolbarShown = false
        val l = pull.layoutParams as FrameLayout.LayoutParams
        val bottom = prefBool("toolbar_bottom", false)
        if (bottom) { l.bottomMargin = tbH; l.topMargin = -tbH } else { l.topMargin = tbH; l.bottomMargin = -tbH }
        pull.layoutParams = l
        val shift = if (bottom) tbH.toFloat() else -tbH.toFloat()
        toolbarGroup.animate().translationY(shift).setDuration(220)
            .setInterpolator(DecelerateInterpolator(1.4f)).start()
        pull.animate().translationY(shift).setDuration(220)
            .setInterpolator(DecelerateInterpolator(1.4f)).withEndAction {
                if (!toolbarShown) {
                    val l2 = pull.layoutParams as FrameLayout.LayoutParams
                    l2.topMargin = 0
                    l2.bottomMargin = 0
                    pull.layoutParams = l2
                    pull.translationY = 0f
                }
            }.start()
    }

    private fun showToolbar() {
        if (toolbarShown) return
        toolbarShown = true
        val l = pull.layoutParams as FrameLayout.LayoutParams
        val bottom = prefBool("toolbar_bottom", false)
        if (bottom) { l.bottomMargin = tbH; l.topMargin = -tbH } else { l.topMargin = tbH; l.bottomMargin = -tbH }
        pull.layoutParams = l
        val shift = if (bottom) tbH.toFloat() else -tbH.toFloat()
        pull.translationY = shift
        pull.animate().translationY(0f).setDuration(220)
            .setInterpolator(DecelerateInterpolator(1.4f)).withEndAction {
                if (toolbarShown) {
                    val l2 = pull.layoutParams as FrameLayout.LayoutParams
                    l2.bottomMargin = 0
                    pull.layoutParams = l2
                }
            }.start()
        toolbarGroup.animate().translationY(0f).setDuration(220)
            .setInterpolator(DecelerateInterpolator(1.4f)).start()
    }

    // ---------- Fullscreen video player ----------

    private val vJsInit = """
(function(){
  if(window.__vxV) return;
  function find(doc,depth){
    var best=null;
    try{
      var vs=doc.querySelectorAll('video');
      for(var i=0;i<vs.length;i++){
        var v=vs[i];
        if(!best||(!v.paused&&best.paused)||((v.duration||0)>(best.duration||0)&&v.paused===best.paused)) best=v;
      }
      if(depth<3){
        var fr=doc.querySelectorAll('iframe');
        for(var j=0;j<fr.length;j++){
          try{
            var d=fr[j].contentDocument;
            if(d){var b=find(d,depth+1); if(b&&(!best||(!b.paused&&best.paused))) best=b;}
          }catch(e){}
        }
      }
    }catch(e){}
    return best;
  }
  window.__vxV=function(){return find(document,0);};
})();
"""

    private fun fsChip(text: String, click: () -> Unit): TextView {
        val tv = TextView(this)
        tv.text = text
        tv.textSize = 12.5f
        tv.setTextColor(Color.parseColor("#FFFFFF"))
        tv.gravity = Gravity.CENTER
        tv.setPadding(dp(12), dp(7), dp(12), dp(7))
        tv.background = glass(16, 0x38, 0x18)
        pressAnim(tv)
        tv.setOnClickListener { click() }
        return tv
    }

    private fun buildFullscreenUi(frame: FrameLayout) {
        fs = FrameLayout(this)
        fs.setBackgroundColor(Color.BLACK)
        fs.visibility = View.GONE

        fsTop = LinearLayout(this)
        fsTop.orientation = LinearLayout.HORIZONTAL
        fsTop.gravity = Gravity.CENTER_VERTICAL
        fsTop.setPadding(dp(14), dp(10), dp(14), dp(18))
        fsTop.background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(Color.argb(200, 0, 0, 0), Color.TRANSPARENT)
        )

        val back = IconView(this, 0)
        back.tint = Color.parseColor("#FFFFFF")
        back.setOnClickListener { exitFullscreen() }

        fsTitle = TextView(this)
        fsTitle.setTextColor(Color.parseColor("#FFFFFF"))
        fsTitle.textSize = 14f
        fsTitle.setSingleLine()
        fsTitle.ellipsize = TextUtils.TruncateAt.END
        fsTitle.setPadding(dp(8), 0, dp(8), 0)

        val skip = fsChip("+85s") {
            videoJs("v.currentTime=Math.min(v.duration||1e9,v.currentTime+85)")
            showHud("+85s", -1)
        }
        fsFit = fsChip("Fit") { cycleFit() }
        fsSpeed = fsChip("1.0x") { cycleSpeed() }
        val rot = IconView(this, 26)
        rot.tint = Color.parseColor("#FFFFFF")
        rot.setOnClickListener { cycleRotation() }

        fsTop.addView(back, lp(dp(44), dp(44)))
        fsTop.addView(fsTitle, lp(0, wc, 1f))
        val c1 = lp(wc, wc)
        c1.leftMargin = dp(6)
        fsTop.addView(skip, c1)
        val c2 = lp(wc, wc)
        c2.leftMargin = dp(6)
        fsTop.addView(fsFit, c2)
        val c3 = lp(wc, wc)
        c3.leftMargin = dp(6)
        fsTop.addView(fsSpeed, c3)
        fsTop.addView(rot, lp(dp(44), dp(44)))
        fs.addView(fsTop, FrameLayout.LayoutParams(mp, wc, Gravity.TOP))

        hudBox = LinearLayout(this)
        hudBox.orientation = LinearLayout.VERTICAL
        hudBox.gravity = Gravity.CENTER_HORIZONTAL
        hudBox.setPadding(dp(22), dp(14), dp(22), dp(14))
        val hb = GradientDrawable()
        hb.setColor(Color.argb(190, 12, 10, 28))
        hb.cornerRadius = dp(18).toFloat()
        hb.setStroke(dp(1), Color.argb(0x40, 255, 255, 255))
        hudBox.background = hb
        hudText = TextView(this)
        hudText.setTextColor(Color.parseColor("#FFFFFF"))
        hudText.textSize = 15f
        hudText.gravity = Gravity.CENTER
        hudBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        hudBar.max = 100
        hudBar.progressTintList = ColorStateList.valueOf(cAccent)
        hudBox.addView(hudText)
        val hbl = lp(dp(150), dp(4))
        hbl.topMargin = dp(10)
        hudBox.addView(hudBar, hbl)
        hudBox.visibility = View.GONE
        fs.addView(hudBox, FrameLayout.LayoutParams(wc, wc, Gravity.CENTER))

        frame.addView(fs, FrameLayout.LayoutParams(mp, mp))
    }

    private fun showHud(text: String, pct: Int) {
        hudText.text = text
        if (pct >= 0) {
            hudBar.visibility = View.VISIBLE
            hudBar.progress = pct
        } else {
            hudBar.visibility = View.GONE
        }
        hudBox.animate().cancel()
        hudBox.visibility = View.VISIBLE
        hudBox.alpha = 1f
        hudRunnable?.let { handler.removeCallbacks(it) }
        val r = Runnable {
            hudBox.animate().alpha(0f).setDuration(220).withEndAction {
                hudBox.visibility = View.GONE
            }.start()
        }
        hudRunnable = r
        handler.postDelayed(r, 900L)
    }

    private fun videoJs(body: String) {
        val w = tabs.getOrNull(cur) ?: return
        val js = vJsInit + "(function(){var v=window.__vxV();if(!v)return 'no';" + body + ";return 'ok';})()"
        w.evaluateJavascript(js) { r ->
            if (r != null && r.contains("no") && !fsNoJsToast) {
                fsNoJsToast = true
                toast("This player blocks seek/speed control. Use the site's own controls.")
            }
        }
    }

    private fun cycleSpeed() {
        speedIdx = (speedIdx + 1) % speeds.size
        val s = speeds[speedIdx]
        fsSpeed.text = s.toString() + "x"
        videoJs("v.playbackRate=" + s)
        showHud("Speed " + s + "x", -1)
    }

    private fun cycleFit() {
        fitIdx = (fitIdx + 1) % fits.size
        fsFit.text = fits[fitIdx]
        val css = if (fitIdx == 0) "contain" else if (fitIdx == 1) "cover" else "fill"
        videoJs("v.style.objectFit='" + css + "'")
        showHud(fits[fitIdx], -1)
    }

    private fun cycleRotation() {
        fsOrient = (fsOrient + 1) % 3
        requestedOrientation = when (fsOrient) {
            0 -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            1 -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            else -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        showHud(if (fsOrient == 0) "Landscape" else if (fsOrient == 1) "Portrait" else "Auto rotate", -1)
    }

    @Suppress("DEPRECATION")
    private fun applyImmersive(on: Boolean) {
        val d = window.decorView
        if (on) {
            d.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        } else {
            d.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        }
    }

    private fun scheduleBarHide() {
        barRunnable?.let { handler.removeCallbacks(it) }
        val r = Runnable {
            fsTop.animate().alpha(0f).setDuration(200).withEndAction {
                if (fsTop.alpha < 0.1f) fsTop.visibility = View.GONE
            }.start()
        }
        barRunnable = r
        handler.postDelayed(r, 3500L)
    }

    private fun toggleBar() {
        if (fsTop.visibility == View.VISIBLE && fsTop.alpha > 0.5f) {
            barRunnable?.let { handler.removeCallbacks(it) }
            fsTop.animate().alpha(0f).setDuration(200).withEndAction {
                if (fsTop.alpha < 0.1f) fsTop.visibility = View.GONE
            }.start()
        } else {
            fsTop.animate().cancel()
            fsTop.visibility = View.VISIBLE
            fsTop.animate().alpha(1f).setDuration(200).start()
            scheduleBarHide()
        }
    }

    private fun enterFullscreen(view: View, cb: WebChromeClient.CustomViewCallback) {
        if (fsView != null) {
            cb.onCustomViewHidden()
            return
        }
        fsView = view
        fsCallback = cb
        fsOrient = 0
        speedIdx = 1
        fitIdx = 0
        fsNoJsToast = false
        fsSpeed.text = "1.0x"
        fsFit.text = fits[0]
        fsTitle.text = tabs.getOrNull(cur)?.title ?: ""
        fs.addView(view, 0, FrameLayout.LayoutParams(mp, mp))
        fs.visibility = View.VISIBLE
        fs.alpha = 0f
        fs.animate().alpha(1f).setDuration(220).start()
        fsTop.animate().cancel()
        fsTop.visibility = View.VISIBLE
        fsTop.alpha = 1f
        scheduleBarHide()
        requestedOrientation = if (prefBool("video_auto_rotate", true)) ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE else ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val a = window.attributes
        oldBrightness = a.screenBrightness
        if (Build.VERSION.SDK_INT >= 28) {
            a.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        window.attributes = a
        applyImmersive(true)
    }

    private fun exitFullscreen() {
        val v = fsView ?: return
        val cb = fsCallback
        fsView = null
        fsCallback = null
        hudRunnable?.let { handler.removeCallbacks(it) }
        barRunnable?.let { handler.removeCallbacks(it) }
        hudBox.visibility = View.GONE
        fs.removeView(v)
        fs.visibility = View.GONE
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val a = window.attributes
        a.screenBrightness = oldBrightness
        if (Build.VERSION.SDK_INT >= 28) {
            a.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
        }
        window.attributes = a
        applyImmersive(false)
        cb?.onCustomViewHidden()
    }

    // swipe: right side = brightness, left side = volume. double tap: left/right = seek 10s, center = play/pause
    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (fsView != null && prefBool("video_gestures", true) && videoTouch(ev)) return true
        return super.dispatchTouchEvent(ev)
    }

    private fun videoTouch(ev: MotionEvent): Boolean {
        val w = fs.width.toFloat()
        val h = fs.height.toFloat()
        if (w <= 0f || h <= 0f) return false
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                gDownX = ev.x
                gDownY = ev.y
                gActive = false
                gMode = 0
                dtActive = false
                downMs = ev.eventTime
                if (fsTop.visibility == View.VISIBLE && ev.y < fsTop.height) {
                    gSkip = true
                    return false
                }
                gSkip = false
                if (ev.eventTime - lastTapMs < 300L && Math.abs(ev.x - lastTapX) < dp(80)) {
                    lastTapMs = 0L
                    dtActive = true
                    onDoubleTap(ev.x, w)
                    return true
                }
                return false
            }
            MotionEvent.ACTION_MOVE -> {
                if (dtActive) return true
                if (gSkip) return false
                if (!gActive) {
                    val dx = ev.x - gDownX
                    val dy = ev.y - gDownY
                    if (Math.abs(dy) > dp(14) && Math.abs(dy) > Math.abs(dx) * 1.4f) {
                        gActive = true
                        gMode = if (gDownX > w / 2f) 2 else 1
                        val c = MotionEvent.obtain(ev)
                        c.action = MotionEvent.ACTION_CANCEL
                        super.dispatchTouchEvent(c)
                        c.recycle()
                        gStartVal = if (gMode == 2) curBrightness() else curVolumeFrac()
                    } else {
                        return false
                    }
                }
                val frac = (gDownY - ev.y) / (h * 0.75f)
                val nv = (gStartVal + frac).coerceIn(0f, 1f)
                if (gMode == 2) setBrightness(nv) else setVolumeFrac(nv)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (dtActive) {
                    dtActive = false
                    return true
                }
                if (gSkip) return false
                if (gActive) {
                    gActive = false
                    return true
                }
                if (ev.actionMasked == MotionEvent.ACTION_UP && ev.eventTime - downMs < 250L &&
                    Math.abs(ev.x - gDownX) < dp(12) && Math.abs(ev.y - gDownY) < dp(12)
                ) {
                    lastTapMs = ev.eventTime
                    lastTapX = ev.x
                    toggleBar()
                }
                return false
            }
        }
        return false
    }

    private fun onDoubleTap(x: Float, w: Float) {
        if (x < w * 0.35f) {
            videoJs("v.currentTime=Math.max(0,v.currentTime-10)")
            showHud("-10s", -1)
        } else if (x > w * 0.65f) {
            videoJs("v.currentTime=Math.min(v.duration||1e9,v.currentTime+10)")
            showHud("+10s", -1)
        } else {
            videoJs("if(v.paused){v.play()}else{v.pause()}")
            showHud("Play / Pause", -1)
        }
    }

    private fun curBrightness(): Float {
        val b = window.attributes.screenBrightness
        if (b >= 0f) return b
        return try {
            Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS) / 255f
        } catch (e: Exception) {
            0.5f
        }
    }

    private fun setBrightness(v: Float) {
        val nv = v.coerceIn(0.02f, 1f)
        val a = window.attributes
        a.screenBrightness = nv
        window.attributes = a
        showHud("Brightness " + (nv * 100).toInt() + "%", (nv * 100).toInt())
    }

    private fun curVolumeFrac(): Float {
        val am = getSystemService(AUDIO_SERVICE) as AudioManager
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        if (max <= 0) return 0f
        return am.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / max.toFloat()
    }

    private fun setVolumeFrac(v: Float) {
        val am = getSystemService(AUDIO_SERVICE) as AudioManager
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        am.setStreamVolume(AudioManager.STREAM_MUSIC, Math.round(v * max), 0)
        showHud("Volume " + (v * 100).toInt() + "%", (v * 100).toInt())
    }


    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun lp(w: Int, h: Int, weight: Float = 0f) = LinearLayout.LayoutParams(w, h, weight)
    private fun cellLp(): LinearLayout.LayoutParams {
        val l = LinearLayout.LayoutParams(0, wc, 1f)
        l.setMargins(dp(6), dp(6), dp(6), dp(6))
        return l
    }
    private fun toast(m: String) = Toast.makeText(this, m, Toast.LENGTH_SHORT).show()
    private fun onOff(b: Boolean) = if (b) "ON" else "OFF"

    private fun bgGradient(): GradientDrawable {
        val colors = when (themeMode) {
            "light" -> intArrayOf(Color.parseColor("#F7F7FA"), Color.parseColor("#F1F0F6"), Color.parseColor("#EDECF3"))
            "oled" -> intArrayOf(Color.BLACK, Color.BLACK, Color.BLACK)
            else -> intArrayOf(Color.parseColor("#150B33"), Color.parseColor("#07070C"), Color.parseColor("#0E0824"))
        }
        return GradientDrawable(GradientDrawable.Orientation.TL_BR, colors)
    }

    private fun glass(radius: Int, top: Int = 0x2E, bottom: Int = 0x12): GradientDrawable {
        val light = themeMode == "light"
        val rgb = intArrayOf(255, 255, 255)
        val aTop = if (light) maxOf(top, 0xB8) else top
        val aBottom = if (light) maxOf(bottom, 0x92) else bottom
        val g = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(Color.argb(aTop, rgb[0], rgb[1], rgb[2]), Color.argb(aBottom, rgb[0], rgb[1], rgb[2]))
        )
        g.cornerRadius = dp(radius).toFloat()
        g.setStroke(dp(1), if (light) Color.argb(0x30, 35, 30, 55) else Color.argb(0x40, 255, 255, 255))
        return g
    }

    private fun applyNativeTheme() {
        val light = themeMode == "light"
        window.statusBarColor = when (themeMode) {
            "light" -> Color.parseColor("#F6F5FA")
            "oled" -> Color.BLACK
            else -> Color.parseColor("#120A2B")
        }
        window.navigationBarColor = when (themeMode) {
            "light" -> Color.parseColor("#EEEAF4")
            "oled" -> Color.BLACK
            else -> Color.parseColor("#0E0824")
        }
        var flags = if (light) View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR else 0
        if (Build.VERSION.SDK_INT >= 26 && light) flags = flags or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        window.decorView.systemUiVisibility = flags
        window.setBackgroundDrawable(bgGradient())
        mainFrame?.background = bgGradient()
        for (w in tabs) {
            if (shown(w.url).isEmpty()) {
                w.evaluateJavascript("window.vxSetTheme&&window.vxSetTheme(" + JSONObject.quote(themeMode) + ")", null)
            }
        }
    }

    private fun lineThemeRefresh() {
        mainFrame?.background = bgGradient()
        if (Build.VERSION.SDK_INT >= 31) mainFrame?.setRenderEffect(null)
    }

    private fun refreshToolbarBackground(isHome: Boolean = tabs.getOrNull(cur)?.let { shown(it.url).isEmpty() } ?: true) {
        // Homepage: let the WebView's fixed backdrop-filter layer provide the blur.
        // Regular websites: keep the browser toolbar solid black.
        toolbarGroup.background = android.graphics.drawable.ColorDrawable(
            if (isHome) Color.TRANSPARENT else Color.BLACK
        )
    }
    private fun setTheme(mode: String) {
        if (mode !in listOf("purple", "light", "oled")) return
        themeMode = mode
        prefs.edit().putString("theme", mode).apply()
        applyNativeTheme()
        urlBar.setTextColor(cText)
        urlBar.setHintTextColor(cGray)
        pill.background = glass(22)
        pillBg = pill.background as GradientDrawable
        homeBtn.tint = cGray
        plusBtn.tint = cGray
        tabsBtn.tint = cGray
        progress.progressTintList = ColorStateList.valueOf(cAccent)
        lineThemeRefresh()
        refreshToolbarBackground()
        for (w in tabs) {
            w.setBackgroundColor(cBg)
            if (shown(w.url).isEmpty()) w.evaluateJavascript("window.vxSetTheme&&window.vxSetTheme(" + JSONObject.quote(themeMode) + ")", null)
        }
        toast("Theme: " + when (mode) { "light" -> "Light"; "oled" -> "OLED Dark"; else -> "Purple" })
    }

    private fun showThemeDialog() {
        val modes = listOf("purple" to "Purple", "light" to "Light", "oled" to "OLED Dark")
        showToolboxSubpage("Appearance", "Choose your browser theme", modes.mapIndexed { i, pair ->
            Tool(33 + i, pair.second, if (themeMode == pair.first) "Currently selected" else "Tap to apply") {
                setTheme(pair.first)
                val colors = when (themeMode) {
                    "light" -> intArrayOf(Color.parseColor("#F7F6FA"), Color.parseColor("#EFEEF4"))
                    "oled" -> intArrayOf(Color.parseColor("#18181B"), Color.parseColor("#09090B"))
                    else -> intArrayOf(Color.parseColor("#292632"), Color.parseColor("#191720"))
                }
                val bg = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors)
                bg.cornerRadius = dp(26).toFloat()
                bg.setStroke(dp(1), if (themeMode == "light") Color.argb(0x38, 35, 30, 55) else Color.argb(0x44, 255, 255, 255))
                toolboxPopup?.contentView?.background = bg
                if (Build.VERSION.SDK_INT >= 31) mainFrame?.setRenderEffect(RenderEffect.createBlurEffect(dp(10).toFloat(), dp(10).toFloat(), Shader.TileMode.CLAMP))
                showThemeDialog()
            }
        })
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun pressAnim(v: View) {
        v.setOnTouchListener { view, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> { view.animate().cancel(); view.alpha = 0.82f }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> view.animate().alpha(1f).setDuration(100).start()
            }
            false
        }
    }

    private fun staggerIn(views: List<View>) {
        for ((i, v) in views.withIndex()) {
            v.alpha = 0f; v.translationY = dp(18).toFloat()
            v.animate().alpha(1f).translationY(0f).setStartDelay(50L + i * 30L).setDuration(260).setInterpolator(DecelerateInterpolator(1.6f)).start()
        }
    }

    private fun animateIn(v: View) {
        // Keep the WebView's coordinate space stable; scaling its parent during touch feels like screen wobble.
        v.animate().cancel()
        v.scaleX = 1f
        v.scaleY = 1f
        v.alpha = 0f
        v.animate().alpha(1f).setDuration(160).setInterpolator(DecelerateInterpolator(1.2f)).start()
    }

    private fun showKeyboard(v: View) {
        v.postDelayed({
            v.requestFocus()
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(v, InputMethodManager.SHOW_IMPLICIT)
        }, 250L)
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(overlay.windowToken, 0)
    }

    private fun startVoice() {
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Search with Aether")
        try { startActivityForResult(i, 77) } catch (e: Exception) { toast("Voice search not available") }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun buildUi() {
        val frame = FrameLayout(this)
        val main = FrameLayout(this)
        mainFrame = main
        main.background = bgGradient()

        val toolbar = LinearLayout(this)
        toolbar.orientation = LinearLayout.HORIZONTAL
        toolbar.gravity = Gravity.CENTER_VERTICAL
        toolbar.setPadding(dp(6), dp(6), dp(6), dp(6))

        homeBtn = IconView(this, 2)
        homeBtn.setOnClickListener { showHome(tabs[cur]) }

        pill = LinearLayout(this)
        pill.orientation = LinearLayout.HORIZONTAL
        pill.gravity = Gravity.CENTER_VERTICAL
        pillBg = glass(22)
        pill.background = pillBg
        pill.setOnClickListener { openSearch(currentEditText()) }

        urlBar = TextView(this)
        urlBar.hint = "Search or enter URL"
        urlBar.textSize = 15f
        urlBar.setTextColor(cText)
        urlBar.setHintTextColor(Color.parseColor("#7C7C96"))
        urlBar.setSingleLine()
        urlBar.ellipsize = TextUtils.TruncateAt.END
        urlBar.gravity = Gravity.CENTER_VERTICAL
        urlBar.setPadding(dp(16), 0, 0, 0)

        val mic = IconView(this, 5); mic.tint = cAccent
        mic.setOnClickListener { startVoice() }

        pill.addView(urlBar, lp(0, mp, 1f))
        pill.addView(mic, lp(dp(40), dp(40)))

        spacer = View(this)
        plusBtn = IconView(this, 9); plusBtn.ratio = 0.6f
        plusBtn.setOnClickListener { newTab("home") }
        tabsBtn = IconView(this, 3)
        tabsBtn.setOnClickListener { showTabsPage() }
        menuBtn = IconView(this, 4); menuBtn.tint = cGray
        homeBtn.tint = cGray
        plusBtn.tint = cGray
        tabsBtn.tint = cGray
        menuBtn.setOnClickListener { showToolbox() }

        toolbar.addView(homeBtn, lp(dp(44), dp(44)))
        val pl = lp(0, dp(40), 1f); pl.setMargins(dp(4), 0, dp(4), 0)
        toolbar.addView(pill, pl)
        toolbar.addView(spacer, lp(0, 1, 1f))
        toolbar.addView(plusBtn, lp(dp(44), dp(44)))
        toolbar.addView(tabsBtn, lp(dp(44), dp(44)))
        toolbar.addView(menuBtn, lp(dp(44), dp(44)))

        val line = View(this)
        line.visibility = View.GONE

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        progress.max = 100; progress.visibility = View.GONE
        progress.progressTintList = ColorStateList.valueOf(cAccent)

        container = FrameLayout(this)
        pull = PullLayout(this)
        pull.addView(container, FrameLayout.LayoutParams(mp, mp))
        pull.attach()
        pull.canPull = {
            val w = tabs.getOrNull(cur)
            w != null && !w.canScrollVertically(-1)
        }
        pull.onRefresh = {
            val w = tabs[cur]
            if (shown(w.url).isEmpty()) {
                forceFeed = true; showHome(w)
            } else {
                w.reload()
            }
        }

        tbH = dp(57)
        toolbarGroup = LinearLayout(this)
        toolbarGroup.orientation = LinearLayout.VERTICAL
        toolbarGroup.addView(toolbar, lp(mp, dp(56)))
        toolbarGroup.addView(line, lp(mp, dp(1)))
        applyToolbarVisibility()
        refreshToolbarBackground(true)

        pull.addView(progress, FrameLayout.LayoutParams(mp, dp(2)))
        val pullLp = FrameLayout.LayoutParams(mp, mp)
        pullLp.topMargin = 0
        main.addView(pull, pullLp)
        val toolbarParams = FrameLayout.LayoutParams(mp, tbH, if (prefBool("toolbar_bottom", false)) Gravity.BOTTOM else Gravity.TOP)
        main.addView(toolbarGroup, toolbarParams)

        overlay = FrameLayout(this)
        overlay.visibility = View.GONE

        frame.addView(main, FrameLayout.LayoutParams(mp, mp))
        frame.addView(overlay, FrameLayout.LayoutParams(mp, mp))
        buildFullscreenUi(frame)
        appRoot = frame
        setContentView(frame)
        val maintenance = createMaintenanceLayer()
        maintenanceLayer = maintenance
        frame.addView(maintenance, FrameLayout.LayoutParams(mp, mp))
    }

    private fun createMaintenanceLayer(): FrameLayout {
        val layer = FrameLayout(this).apply {
            setBackgroundColor(Color.rgb(8, 7, 15))
            isClickable = true
            isFocusable = true
            visibility = View.GONE
            elevation = dp(40).toFloat()
        }
        val backdrop = View(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(25, 16, 48), Color.rgb(8, 7, 15), Color.rgb(13, 10, 27))
            )
        }
        layer.addView(backdrop, FrameLayout.LayoutParams(mp, mp))
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(28), dp(36), dp(28), dp(36))
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(26), dp(30), dp(26), dp(30))
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.argb(235, 35, 27, 58), Color.argb(238, 17, 15, 28))
            ).apply {
                cornerRadius = dp(28).toFloat()
                setStroke(dp(1), Color.argb(65, 190, 164, 255))
            }
        }
        val logoId = resources.getIdentifier("logo", "drawable", packageName)
        if (logoId != 0) {
            val logo = ImageView(this).apply {
                setImageResource(logoId)
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            card.addView(logo, LinearLayout.LayoutParams(dp(82), dp(82)).apply { bottomMargin = dp(24) })
        }
        val tag = TextView(this).apply {
            text = "AETHER BROWSER  •  SERVICE NOTICE"
            textSize = 10f
            letterSpacing = 0.16f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(184, 157, 255))
        }
        card.addView(tag, lp(mp, wc))
        val title = TextView(this).apply {
            text = "UNDER\\nMAINTENANCE"
            textSize = 31f
            letterSpacing = 0.035f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setPadding(0, dp(16), 0, dp(14))
        }
        card.addView(title, lp(mp, wc))
        val line = View(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.TRANSPARENT, Color.rgb(164, 125, 255), Color.TRANSPARENT)
            )
        }
        card.addView(line, LinearLayout.LayoutParams(dp(112), dp(2)).apply { bottomMargin = dp(20) })
        val message = TextView(this).apply {
            this.tag = "maintenance-message"
            text = "Aether Browser is temporarily under maintenance. Please try again soon."
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(213, 207, 229))
            setLineSpacing(dp(5).toFloat(), 1f)
        }
        card.addView(message, lp(mp, wc))
        val footer = TextView(this).apply {
            text = "WE'LL BE BACK SHORTLY"
            textSize = 10f
            letterSpacing = 0.18f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(151, 139, 177))
            setPadding(0, dp(28), 0, 0)
        }
        card.addView(footer, lp(mp, wc))
        content.addView(card, LinearLayout.LayoutParams(mp, wc))
        layer.addView(content, FrameLayout.LayoutParams(mp, mp))
        return layer
    }

    private fun applyMaintenanceState(enabled: Boolean, message: String) {
        maintenanceActive = enabled
        prefs.edit()
            .putBoolean("aether_maintenance_active", enabled)
            .putString("aether_maintenance_message", message)
            .apply()
        val layer = maintenanceLayer ?: return
        val label = layer.findViewWithTag<TextView>("maintenance-message")
        label?.text = message.ifBlank { "Aether Browser is temporarily under maintenance. Please try again soon." }
        if (enabled) {
            layer.visibility = View.VISIBLE
            layer.bringToFront()
            layer.alpha = 0f
            layer.animate().cancel()
            layer.animate().alpha(1f).setDuration(260).setInterpolator(DecelerateInterpolator(1.4f)).start()
        } else {
            layer.animate().cancel()
            layer.animate().alpha(0f).setDuration(180).withEndAction {
                layer.visibility = View.GONE
                layer.alpha = 1f
            }.start()
        }
    }

    private fun updateToolbar(u: String?) {
        val home = shown(u).isEmpty()
        refreshToolbarBackground(home)
        val wasHidden = pill.visibility != View.VISIBLE
        pill.visibility = if (home) View.GONE else View.VISIBLE
        spacer.visibility = if (home) View.VISIBLE else View.GONE
        plusBtn.visibility = if (home) View.GONE else View.VISIBLE
        if (!home && wasHidden) {
            pill.alpha = 0f
            pill.animate().alpha(1f).setDuration(220).start()
        }
        val w = tabs.getOrNull(cur)
        val inc = w != null && incog.contains(w)
        pillBg.setStroke(dp(1), if (inc) cAccent else Color.argb(0x40, 255, 255, 255))
    }

    private fun openCornerOverlay(root: View, panel: View) {
        overlayGen++; overlay.removeAllViews(); overlay.addView(root, FrameLayout.LayoutParams(mp,mp)); overlay.visibility=View.VISIBLE
        if(Build.VERSION.SDK_INT>=31) mainFrame?.setRenderEffect(RenderEffect.createBlurEffect(dp(16).toFloat(),dp(16).toFloat(),Shader.TileMode.CLAMP))
        root.alpha=0f
        root.animate().alpha(1f).setDuration(120).start()
        panel.post {
            panel.pivotX=panel.width.toFloat(); panel.pivotY=0f
            panel.scaleX=.82f; panel.scaleY=.82f; panel.translationX=dp(12).toFloat(); panel.translationY=-dp(8).toFloat(); panel.alpha=0f
            panel.animate().scaleX(1f).scaleY(1f).translationX(0f).translationY(0f).alpha(1f)
                .setDuration(280).setInterpolator(DecelerateInterpolator(1.7f)).start()
        }
    }
    private fun overlayPivotFor(anchor: View?, target: View): Pair<Float, Float> {
        if (anchor == null || target.width == 0 || target.height == 0) return Pair(target.width / 2f, target.height / 2f)
        val anchorPos = IntArray(2); val targetPos = IntArray(2)
        // Use one coordinate space: overlay children share the activity window; PopupWindow
        // content lives in a separate window, so its anchor and panel must use screen coordinates.
        if (anchor.windowToken === target.windowToken) {
            anchor.getLocationInWindow(anchorPos); target.getLocationInWindow(targetPos)
        } else {
            anchor.getLocationOnScreen(anchorPos); target.getLocationOnScreen(targetPos)
        }
        return Pair(
            (anchorPos[0] + anchor.width / 2f - targetPos[0]).coerceIn(0f, target.width.toFloat()),
            (anchorPos[1] + anchor.height / 2f - targetPos[1]).coerceIn(0f, target.height.toFloat())
        )
    }

    private fun runParallelOverlayAnimation(target: View, opening: Boolean, anchored: Boolean, startScale: Float? = null, onEnd: (() -> Unit)? = null) {
        overlayMotion?.cancel()
        target.animate().cancel()
        val small = startScale ?: if (anchored) 0.14f else 0.96f
        val startAlpha = if (anchored) 0.28f else 0f
        val duration = if (opening) { if (anchored) 360L else 250L } else { if (anchored) 260L else 170L }
        val scale = if (opening) 1f else small
        val alpha = if (opening) 1f else 0f
        val tx = if (opening) 0f else if (anchored) dp(2).toFloat() else 0f
        val ty = if (opening) 0f else if (anchored) dp(2).toFloat() else dp(8).toFloat()
        val set = AnimatorSet()
        set.playTogether(
            ObjectAnimator.ofFloat(target, View.SCALE_X, target.scaleX, scale),
            ObjectAnimator.ofFloat(target, View.SCALE_Y, target.scaleY, scale),
            ObjectAnimator.ofFloat(target, View.ALPHA, target.alpha, alpha),
            ObjectAnimator.ofFloat(target, View.TRANSLATION_X, target.translationX, tx),
            ObjectAnimator.ofFloat(target, View.TRANSLATION_Y, target.translationY, ty)
        )
        set.duration = duration
        set.interpolator = if (opening) DecelerateInterpolator(1.65f) else AccelerateInterpolator(1.45f)
        overlayMotion = set
        set.addListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                if (overlayMotion === set) overlayMotion = null
                onEnd?.invoke()
            }
        })
        set.start()
    }

    private fun animateBackdropBlur(opening: Boolean) {
        if (Build.VERSION.SDK_INT < 31) return
        backdropBlurMotion?.cancel()
        val from = backdropBlurRadius
        val to = if (opening) 16f else 0f
        val animator = android.animation.ValueAnimator.ofFloat(from, to)
        animator.duration = if (opening) 340L else 220L
        animator.interpolator = DecelerateInterpolator(1.5f)
        animator.addUpdateListener {
            val radius = it.animatedValue as Float
            backdropBlurRadius = radius
            mainFrame?.setRenderEffect(
                if (radius > 0.15f) RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP) else null
            )
        }
        backdropBlurMotion = animator
        animator.start()
    }

    private fun openOverlay(v: View, anchor: View? = null, startScale: Float = if (anchor != null) 0.14f else 0.96f) {
        overlayCloseDown = false
        overlayGen++
        overlayAnchor = anchor
        overlayStartScale = startScale
        overlay.removeAllViews()
        overlay.addView(v, FrameLayout.LayoutParams(mp, mp))
        overlay.visibility = View.VISIBLE
        animateBackdropBlur(true)
        v.post {
            val pivot = overlayPivotFor(anchor, v)
            v.pivotX = pivot.first; v.pivotY = pivot.second
            v.scaleX = startScale
            v.scaleY = startScale
            v.alpha = if (anchor != null) 0.22f else 0f
            v.translationX = 0f
            v.translationY = if (anchor != null) dp(7).toFloat() else dp(10).toFloat()
            runParallelOverlayAnimation(v, true, anchor != null, startScale)
        }
    }

    private fun closeOverlay() {
        if (overlay.visibility != View.VISIBLE) { hideKeyboard(); return }
        val gen = ++overlayGen
        val child = overlay.getChildAt(0)
        if (child == null) { overlay.visibility = View.GONE; return }
        val anchor = overlayAnchor
        val pivot = overlayPivotFor(anchor, child)
        child.pivotX = pivot.first; child.pivotY = pivot.second
        animateBackdropBlur(false)
        val finishClose = {
            if (gen == overlayGen) {
                overlay.visibility = View.GONE
                overlay.removeAllViews()
                overlayAnchor = null
                overlayCloseDown = false
                hideKeyboard()
                if (Build.VERSION.SDK_INT >= 31) mainFrame?.setRenderEffect(null)
                backdropBlurRadius = 0f
            }
        }
        if (overlayCloseDown) {
            overlayMotion?.cancel()
            child.animate().cancel()
            child.animate().alpha(0f).translationY(dp(34).toFloat())
                .setDuration(240L).setInterpolator(AccelerateInterpolator(1.15f))
                .withEndAction { finishClose() }.start()
        } else {
            runParallelOverlayAnimation(child, false, anchor != null, overlayStartScale) { finishClose() }
        }
    }

    private fun looksLikeUrl(t: String): Boolean =
        t.startsWith("http://") || t.startsWith("https://") || (!t.contains(" ") && t.contains("."))

    private fun normalize(q: String): String {
        val t = q.trim()
        return when {
            t.startsWith("http://") || t.startsWith("https://") -> t
            !t.contains(" ") && t.contains(".") -> "https://$t"
            else -> engines[engineIdx].second + Uri.encode(t)
        }
    }

    private fun shown(u: String?): String {
        if (u == null || u.startsWith(homeUrl) || u == "about:blank") return ""
        return u
    }

    private fun display(u: String?): String =
        shown(u).removePrefix("https://").removePrefix("http://").removePrefix("www.")

    private fun currentEditText(): String {
        val u = tabs.getOrNull(cur)?.url
        return if (u == null || shown(u).isEmpty()) "" else u
    }

    private fun hostOf(url: String?): String? {
        if (url == null) return null
        return try { Uri.parse(url).host } catch (e: Exception) { null }
    }

    private fun submitQuery(q: String) {
        val t = q.trim()
        if (t.isEmpty()) return
        val w = tabs[cur]
        if (!looksLikeUrl(t) && !incog.contains(w)) addSearchHistory(t)
        w.loadUrl(normalize(t))
        w.requestFocus()
    }

    private fun shareText(s: String) {
        val i = Intent(Intent.ACTION_SEND)
        i.type = "text/plain"
        i.putExtra(Intent.EXTRA_TEXT, s)
        startActivity(Intent.createChooser(i, "Share"))
    }

    private fun handleAether(u: String) {
        val uri = Uri.parse(u)
        when (uri.host) {
            "voice" -> startVoice()
            "search" -> openSearch("")
            "feed" -> loadFeed(true)
            "feedlang" -> cycleFeed()
            "share" -> {
                val target = uri.getQueryParameter("u")
                if (target != null) shareText(target)
            }
        }
    }

    private fun loadHistory() {
        try {
            val raw = prefs.getString("web_hist", "[]") ?: "[]"
            val a = JSONArray(raw)
            for (i in 0 until a.length()) {
                val o = a.getJSONObject(i)
                webHist.add(HistItem(o.getString("t"), o.getString("u"), o.getLong("ms")))
            }
            val raw2 = prefs.getString("search_hist", "[]") ?: "[]"
            val s = JSONArray(raw2)
            for (i in 0 until s.length()) searchHist.add(s.getString(i))
        } catch (e: Exception) {}
    }

    private fun saveWebHist() {
        val a = JSONArray()
        for (h in webHist) {
            val o = JSONObject(); o.put("t", h.t); o.put("u", h.u); o.put("ms", h.ms); a.put(o)
        }
        prefs.edit().putString("web_hist", a.toString()).apply()
    }

    private fun saveSearchHist() {
        val a = JSONArray()
        for (s in searchHist) a.put(s)
        prefs.edit().putString("search_hist", a.toString()).apply()
    }

    private fun addWebHistory(title: String, url: String) {
        if (webHist.isNotEmpty() && webHist[0].u == url) {
            webHist[0] = HistItem(title, url, System.currentTimeMillis())
        } else {
            webHist.add(0, HistItem(title, url, System.currentTimeMillis()))
            while (webHist.size > 300) webHist.removeAt(webHist.size - 1)
        }
        saveWebHist()
    }

    private fun addSearchHistory(q: String) {
        searchHist.removeAll { it.equals(q, true) }
        searchHist.add(0, q)
        while (searchHist.size > 100) searchHist.removeAt(searchHist.size - 1)
        saveSearchHist()
    }

    private fun showClearDialog(after: (() -> Unit)? = null) {
        val opts = arrayOf("Website history", "Search history", "Both")
        AlertDialog.Builder(this)
            .setTitle("Clear history")
            .setItems(opts) { _, i ->
                if (i == 0 || i == 2) { webHist.clear(); saveWebHist() }
                if (i == 1 || i == 2) { searchHist.clear(); saveSearchHist() }
                toast("History cleared"); after?.invoke()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun histRow(lead: View, title: String, sub: String, click: () -> Unit, onLong: () -> Unit): View {
        val row = LinearLayout(this); row.orientation = LinearLayout.HORIZONTAL; row.gravity = Gravity.CENTER_VERTICAL
        row.setPadding(dp(6), dp(8), dp(6), dp(8))
        val col = LinearLayout(this); col.orientation = LinearLayout.VERTICAL
        val t1 = TextView(this); t1.text = title; t1.textSize = 15f; t1.setTextColor(cText); t1.maxLines = 1; t1.ellipsize = TextUtils.TruncateAt.END
        col.addView(t1)
        if (sub.isNotEmpty()) {
            val t2 = TextView(this); t2.text = sub; t2.textSize = 12f; t2.setTextColor(cGray); t2.maxLines = 1; t2.ellipsize = TextUtils.TruncateAt.END
            col.addView(t2)
        }
        val l0 = lp(dp(40), dp(40)); l0.rightMargin = dp(12)
        row.addView(lead, l0); row.addView(col, lp(0, wc, 1f))
        row.setOnClickListener { click() }
        row.setOnLongClickListener { onLong(); true }
        return row
    }

    private fun avatar(letter: String): TextView {
        val tv = TextView(this); tv.text = letter; tv.gravity = Gravity.CENTER; tv.textSize = 16f; tv.setTextColor(cAccent)
        val g = GradientDrawable(); g.shape = GradientDrawable.OVAL
        g.setColor(Color.argb(0x26, 255, 255, 255)); g.setStroke(dp(1), Color.argb(0x33, 255, 255, 255))
        tv.background = g
        return tv
    }

    private fun fillHistory(list: LinearLayout, searches: Boolean, onChange: () -> Unit) {
        list.removeAllViews()
        val empty = if (searches) searchHist.isEmpty() else webHist.isEmpty()
        if (empty) {
            val tv = TextView(this); tv.text = "No history yet"; tv.setTextColor(cGray); tv.gravity = Gravity.CENTER; tv.setPadding(0, dp(40), 0, 0)
            list.addView(tv); return
        }
        if (searches) {
            for (s in searchHist.toList()) {
                val ic = IconView(this, 23); ic.tint = cGray; ic.isClickable = false
                list.addView(histRow(ic, s, "", { closeOverlay(); submitQuery(s) }, { searchHist.remove(s); saveSearchHist(); toast("Removed"); onChange() }))
            }
        } else {
            val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
            for (h in webHist.take(200).toList()) {
                val host = hostOf(h.u) ?: h.u
                val letter = host.removePrefix("www.").take(1).uppercase()
                list.addView(histRow(avatar(letter), h.t, fmt.format(Date(h.ms)) + "  |  " + host, { closeOverlay(); tabs[cur].loadUrl(h.u) }, { webHist.remove(h); saveWebHist(); toast("Removed"); onChange() }))
            }
        }
    }

    private fun styleTab(tv: TextView, selected: Boolean) {
        if (selected) { tv.background = glass(18, 0x40, 0x1C); tv.setTextColor(cAccent) }
        else { tv.background = null; tv.setTextColor(cGray) }
    }

    private fun pillTab(text: String): TextView {
        val tv = TextView(this); tv.text = text; tv.textSize = 14f; tv.gravity = Gravity.CENTER; tv.setPadding(0, dp(10), 0, dp(10))
        return tv
    }

    private fun showHistory(startSearches: Boolean) {
        var mode = startSearches
        val page = LinearLayout(this); page.orientation = LinearLayout.VERTICAL; page.background = bgGradient()
        page.setPadding(dp(12), dp(24), dp(12), 0)

        val head = LinearLayout(this); head.orientation = LinearLayout.HORIZONTAL; head.gravity = Gravity.CENTER_VERTICAL
        val title = TextView(this); title.text = "History"; title.textSize = 22f; title.setTextColor(cText); title.setPadding(dp(6), 0, 0, 0)
        val trash = IconView(this, 24); val close = IconView(this, 7)
        close.setOnClickListener { closeOverlay() }
        head.addView(title, lp(0, wc, 1f)); head.addView(trash, lp(dp(44), dp(44))); head.addView(close, lp(dp(44), dp(44)))

        val tabW = pillTab("Websites"); val tabS = pillTab("Searches")
        val tabsRow = LinearLayout(this); tabsRow.orientation = LinearLayout.HORIZONTAL; tabsRow.setPadding(0, dp(8), 0, dp(8))
        tabsRow.addView(tabW, cellLp()); tabsRow.addView(tabS, cellLp())

        val sv = ScrollView(this)
        val list = LinearLayout(this); list.orientation = LinearLayout.VERTICAL; list.setPadding(0, dp(4), 0, dp(24))
        sv.addView(list)

        fun refresh() {
            fillHistory(list, mode) { refresh() }
            styleTab(tabW, !mode); styleTab(tabS, mode)
        }
        tabW.setOnClickListener { mode = false; refresh() }
        tabS.setOnClickListener { mode = true; refresh() }
        trash.setOnClickListener { showClearDialog { refresh() } }
        refresh()

        page.addView(head); page.addView(tabsRow); page.addView(sv, lp(mp, 0, 1f))
        openOverlay(page)
    }

    private fun fetchSuggest(q: String, cb: (List<String>) -> Unit) {
        val t = q.trim(); val token = ++suggestToken
        if (t.isEmpty()) return
        Thread {
            try {
                Thread.sleep(160)
                if (token != suggestToken) return@Thread
                val con = URL("https://suggestqueries.google.com/complete/search?client=firefox&q=" + Uri.encode(t)).openConnection() as HttpURLConnection
                con.connectTimeout = 3000; con.readTimeout = 3000
                val txt = con.inputStream.use { String(it.readBytes(), Charsets.UTF_8) }
                val arr = JSONArray(txt).getJSONArray(1)
                val out = ArrayList<String>()
                for (i in 0 until arr.length()) out.add(arr.getString(i))
                if (token == suggestToken) runOnUiThread { cb(out) }
            } catch (e: Exception) {}
        }.start()
    }

    private fun suggestRow(list: LinearLayout, et: EditText, kind: Int, text: String): View {
        val row = LinearLayout(this); row.orientation = LinearLayout.HORIZONTAL; row.gravity = Gravity.CENTER_VERTICAL
        row.setPadding(dp(6), 0, dp(6), 0)
        val ic = IconView(this, kind); ic.tint = cGray; ic.ratio = 0.45f; ic.isClickable = false
        val tv = TextView(this); tv.text = text; tv.textSize = 16f; tv.setTextColor(cText); tv.maxLines = 1; tv.ellipsize = TextUtils.TruncateAt.END
        val fill = IconView(this, 22); fill.tint = cGray; fill.ratio = 0.45f
        fill.setOnClickListener { et.setText(text); et.setSelection(text.length) }
        row.addView(ic, lp(dp(40), dp(48))); row.addView(tv, lp(0, wc, 1f)); row.addView(fill, lp(dp(44), dp(48)))
        row.setOnClickListener { closeOverlay(); submitQuery(text) }
        if (kind == 23) {
            row.setOnLongClickListener {
                searchHist.removeAll { it.equals(text, true) }
                saveSearchHist(); toast("Removed"); fillSuggestions(list, et, emptyList())
                true
            }
        }
        return row
    }

    private fun fillSuggestions(list: LinearLayout, et: EditText, live: List<String>) {
        list.removeAllViews()
        val t = et.text.toString().trim()
        val items = ArrayList<Pair<Int, String>>()
        if (t.isEmpty()) {
            for (s in searchHist.take(8)) items.add(Pair(23, s))
        } else {
            items.add(Pair(6, t))
            for (s in searchHist) {
                if (items.size < 4 && s.contains(t, true) && !s.equals(t, true)) items.add(Pair(23, s))
            }
            for (s in live) {
                if (items.size < 11 && items.none { it.second.equals(s, true) }) items.add(Pair(6, s))
            }
        }
        for (p in items) list.addView(suggestRow(list, et, p.first, p.second))
    }

    private fun openSearch(prefill: String) {
        val page = LinearLayout(this); page.orientation = LinearLayout.VERTICAL; page.background = bgGradient()
        page.setPadding(dp(10), dp(24), dp(10), 0)

        val row = LinearLayout(this); row.orientation = LinearLayout.HORIZONTAL; row.gravity = Gravity.CENTER_VERTICAL
        val back = IconView(this, 0)
        back.setOnClickListener { closeOverlay() }

        val box = LinearLayout(this); box.orientation = LinearLayout.HORIZONTAL; box.gravity = Gravity.CENTER_VERTICAL
        box.background = glass(24)

        val et = EditText(this)
        et.setSingleLine(); et.hint = "Search or enter URL"; et.textSize = 16f; et.setTextColor(cText)
        et.setHintTextColor(Color.parseColor("#7C7C96")); et.setBackgroundColor(Color.TRANSPARENT)
        et.setPadding(dp(16), 0, 0, 0); et.imeOptions = EditorInfo.IME_ACTION_GO

        val clear = IconView(this, 7); clear.ratio = 0.45f; clear.tint = cGray
        clear.setOnClickListener { et.setText("") }
        val mic = IconView(this, 5); mic.tint = cAccent
        mic.setOnClickListener { closeOverlay(); startVoice() }

        box.addView(et, lp(0, dp(46), 1f)); box.addView(clear, lp(dp(36), dp(46))); box.addView(mic, lp(dp(40), dp(46)))
        row.addView(back, lp(dp(44), dp(44))); row.addView(box, lp(0, wc, 1f))

        val sv = ScrollView(this)
        val list = LinearLayout(this); list.orientation = LinearLayout.VERTICAL; list.setPadding(0, dp(10), 0, dp(24))
        sv.addView(list)

        page.addView(row); page.addView(sv, lp(mp, 0, 1f))

        et.setText(prefill)
        fillSuggestions(list, et, emptyList())
        et.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val q = s?.toString() ?: ""
                fillSuggestions(list, et, emptyList())
                fetchSuggest(q) { live -> if (et.text.toString() == q) fillSuggestions(list, et, live) }
            }
        })
        et.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_GO || event?.keyCode == KeyEvent.KEYCODE_ENTER) {
                val q = et.text.toString(); closeOverlay(); submitQuery(q); true
            } else false
        }
        // Search gets its own upward entrance: lift the page first, then reveal the input.
        overlayCloseDown = true
        overlayGen++
        overlayAnchor = null
        overlay.removeAllViews()
        overlay.addView(page, FrameLayout.LayoutParams(mp, mp))
        overlay.visibility = View.VISIBLE
        animateBackdropBlur(true)
        page.alpha = 0f
        page.translationY = dp(34).toFloat()
        page.scaleX = 1f
        page.scaleY = 1f
        box.alpha = 0f
        box.translationY = dp(12).toFloat()
        page.animate().alpha(1f).translationY(0f).setDuration(280L)
            .setInterpolator(DecelerateInterpolator(1.5f)).start()
        box.animate().alpha(1f).translationY(0f).setStartDelay(110L).setDuration(240L)
            .setInterpolator(DecelerateInterpolator(1.5f)).start()
        et.selectAll()
        page.postDelayed({ if (overlay.getChildAt(0) === page) showKeyboard(et) }, 390L)
    }

    private fun homeShortcuts(): JSONArray {
        val raw=prefs.getString("home_shortcuts",null)
        if(raw!=null) {
            val saved=try{JSONArray(raw)}catch(e:Exception){JSONArray()}
            if(saved.length()>=6) return saved
        }
        val a=JSONArray()
        listOf("YouTube|https://m.youtube.com","Google|https://www.google.com","GitHub|https://github.com","Facebook|https://m.facebook.com","Wikipedia|https://en.wikipedia.org","X|https://x.com","Reddit|https://www.reddit.com","Gmail|https://mail.google.com").forEach{val p=it.split("|",limit=2);a.put(JSONObject().put("name",p[0]).put("url",p[1]))}
        prefs.edit().putString("home_shortcuts",a.toString()).apply();return a
    }
    private fun refreshHomeIfVisible(){tabs.getOrNull(cur)?.let{if(shown(it.url).isEmpty())showHome(it)}}
    private fun saveHomeBackground(uri:Uri){
        try{val original=contentResolver.openInputStream(uri)?.use{BitmapFactory.decodeStream(it)}?:throw Exception()
            val scale=minOf(1f,1600f/maxOf(original.width,original.height));val bmp=if(scale<1f)Bitmap.createScaledBitmap(original,(original.width*scale).toInt(),(original.height*scale).toInt(),true)else original
            val out=ByteArrayOutputStream();bmp.compress(Bitmap.CompressFormat.JPEG,80,out);prefs.edit().putString("home_bg_data",Base64.encodeToString(out.toByteArray(),Base64.NO_WRAP)).apply()
            if(bmp!==original)bmp.recycle();original.recycle();refreshToolbarBackground();refreshHomeIfVisible();toast("Homepage background updated")
        }catch(e:Exception){toast("Could not use this image")}
    }
    private fun showHomepageSettings() {
        val discover = prefs.getBoolean("discover_enabled", true)
        val hasBg = !prefs.getString("home_bg_data", null).isNullOrEmpty()
        val items = listOf(
            Tool(28, "Manage shortcuts", "${homeShortcuts().length()} shortcuts · add, edit or remove") { manageHomeShortcuts() },
            Tool(30, "Search bar widget", "Change style and show or hide buttons") { showSearchWidgetSettings() },
            Tool(29, "Discover", if (discover) "Enabled · tap to turn off" else "Disabled · tap to turn on") {
                prefs.edit().putBoolean("discover_enabled", !discover).apply()
                refreshHomeIfVisible()
                showHomepageSettings()
            },
            Tool(30, "Homepage background", if (hasBg) "Custom image is set" else "Choose your own photo") {
                dismissToolbox()
                val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE); type = "image/*"
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                }
                startActivityForResult(i, REQ_HOME_BG)
            },
            Tool(31, "Reset background", if (hasBg) "Restore the default background" else "Already using default background") {
                prefs.edit().remove("home_bg_data").apply()
                refreshToolbarBackground()
                refreshHomeIfVisible()
                showHomepageSettings()
            }
        )
        showToolboxSubpage("Homepage Settings", "Personalize your start page", items)
    }
    private fun manageHomeShortcuts() {
        val a = homeShortcuts()
        val items = ArrayList<Tool>()
        items.add(Tool(9, "Add shortcut", "Add a website to your homepage") { editHomeShortcut(-1) })
        for (i in 0 until a.length()) {
            val item = a.optJSONObject(i) ?: continue
            items.add(Tool(6, item.optString("name", "Website"), item.optString("url")) { editHomeShortcut(i) })
        }
        showToolboxSubpage("Homepage shortcuts", "At least 6 shortcuts are kept", items)
    }
    private fun editHomeShortcut(index:Int){
        val a=homeShortcuts();val old=if(index>=0)a.getJSONObject(index)else JSONObject()
        val box=LinearLayout(this);box.orientation=LinearLayout.VERTICAL;box.setPadding(dp(18),dp(8),dp(18),0)
        val name=EditText(this);name.hint="Shortcut name";name.setSingleLine();name.setText(old.optString("name"))
        val url=EditText(this);url.hint="Website URL";url.setSingleLine();url.inputType=android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI;url.setText(old.optString("url"));box.addView(name);box.addView(url)
        val dialog=AlertDialog.Builder(this).setTitle(if (index >= 0) "Edit shortcut" else "Add shortcut").setView(box).setPositiveButton("Save",null).setNegativeButton("Cancel",null).create()
        dialog.setOnShowListener{dialog.getButton(-1).setOnClickListener{
            val n=name.text.toString().trim();var u=url.text.toString().trim()
            if(n.isEmpty()||u.isEmpty()){toast("Enter name and URL");return@setOnClickListener}
            if(!u.startsWith("http://")&&!u.startsWith("https://"))u="https://$u"
            val item=JSONObject().put("name",n).put("url",u)
            if(index>=0)a.put(index,item)else a.put(item)
            prefs.edit().putString("home_shortcuts",a.toString()).apply();dialog.dismiss();refreshHomeIfVisible();manageHomeShortcuts()
        }}
        dialog.show()
    }
    private fun showHome(w: WebView) {
        w.loadDataWithBaseURL(homeUrl, homeHtml(), "text/html", "utf-8", homeUrl)
    }

    private fun homeHtml(): String {
        val greetDiv = if (showGreeting) "<div id=\"clock\" class=\"a2\"></div>" else ""
        val shortcutData = JSONObject.quote(homeShortcuts().toString())
        val homeBg = prefs.getString("home_bg_data", null) ?: ""
        val discoverDisplay = if (prefs.getBoolean("discover_enabled", true)) "block" else "none"
        val searchWidgetStyle = prefs.getString("search_widget_style", "glass") ?: "glass"
        val searchVoice = prefs.getBoolean("search_widget_voice", true)
        val searchLens = prefs.getBoolean("search_widget_lens", true)
        val voiceStyle = if (searchVoice) "" else "display:none"
        val lensStyle = if (searchLens) "" else "display:none"
        val dividerStyle = if (searchVoice && searchLens) "" else "display:none"
        return """
<!DOCTYPE html><html><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>Aether</title>
<style>
*{box-sizing:border-box;margin:0;padding:0;-webkit-tap-highlight-color:transparent}
body{font-family:sans-serif;color:var(--text);background:var(--bg);min-height:100vh;overflow-x:hidden}
body::before{content:"";position:fixed;top:0;left:0;right:0;height:57px;z-index:2;pointer-events:none;background:rgba(18,14,30,.16);backdrop-filter:blur(22px) saturate(1.35);-webkit-backdrop-filter:blur(22px) saturate(1.35)}
body[data-theme="light"]::before{background:rgba(255,255,255,.18)}

:root{--bg:#07070c;--text:#fff;--muted:#a9a9c4;--surface:rgba(255,255,255,.08);--border:rgba(255,255,255,.15);--accent:#9a86ff;--accent2:#b18cff;--divider:rgba(255,255,255,.08)}
body[data-theme="light"]{--bg:#f6f5fa;--text:#191625;--muted:#6f6b7d;--surface:rgba(255,255,255,.78);--border:rgba(35,30,55,.14);--accent:#6845d8;--accent2:#9b7af2;--divider:rgba(35,30,55,.12)}
body[data-theme="oled"]{--bg:#000;--text:#f6f4ff;--muted:#aaa5b8;--surface:#101014;--border:rgba(255,255,255,.13);--accent:#b69cff;--accent2:#d0c0ff;--divider:rgba(255,255,255,.1)}
body[data-theme="light"] .waves,body[data-theme="oled"] .waves,body.has-home-bg .waves{display:none}
.waves{position:fixed;left:0;top:0;width:100%;height:100%;z-index:0;pointer-events:none}
.wrap{position:relative;z-index:1;display:flex;flex-direction:column;align-items:center;padding:99px 16px 40px}
.glass{background:var(--surface);border:1px solid var(--border);box-shadow:0 8px 24px rgba(0,0,0,.18);backdrop-filter:blur(18px);-webkit-backdrop-filter:blur(18px)}
@keyframes up{from{opacity:0;transform:translateY(16px)}to{opacity:1;transform:none}}
.a1{animation:up .6s .02s both}.a2{animation:up .6s .10s both}.a3{animation:up .6s .18s both}.a4{animation:up .6s .26s both}.a5{animation:up .6s .34s both}
.logo{font-family:system-ui,-apple-system,"Segoe UI",sans-serif;font-size:32px;font-weight:800;letter-spacing:8px;padding-left:8px;color:var(--text);text-shadow:0 3px 18px rgba(154,134,255,.22)}
.logo span{color:var(--accent2);text-shadow:0 0 18px rgba(177,140,255,.48)}
.ul{width:60px;height:3px;border-radius:2px;background:linear-gradient(90deg,var(--accent),var(--accent2));margin-top:12px}
#clock{margin-top:16px;font-size:17px;color:var(--muted)}
.sb{margin-top:26px;width:100%;max-width:520px;height:58px;border-radius:29px;display:flex;align-items:center;padding:0 10px 0 16px;gap:12px}
.sb .ph{flex:1;font-size:17px;color:var(--muted)}
.sb svg{flex:none}
.sb .dv{width:1px;height:24px;background:rgba(255,255,255,.15)}
.sb .ic{display:flex;align-items:center;justify-content:center;width:36px;height:36px}
.grid{margin-top:30px;display:grid;grid-template-columns:repeat(4,1fr);gap:20px 6px;width:100%;max-width:520px}
body[data-theme="light"]{--muted:#292733}body[data-theme="oled"]{--muted:#bcbcc7}body[data-theme="purple"]{--muted:#b8b7ca}
body.has-home-bg{background-image:linear-gradient(rgba(8,8,14,.42),rgba(8,8,14,.58)),var(--home-bg);background-size:cover;background-position:center;background-attachment:fixed}
body.has-home-bg .waves{display:none}
body.has-home-bg[data-theme="light"]{background-image:linear-gradient(rgba(255,255,255,.42),rgba(255,255,255,.58)),var(--home-bg)}
.sb.glass{background:rgba(255,255,255,.13);backdrop-filter:blur(28px) saturate(1.3);-webkit-backdrop-filter:blur(28px) saturate(1.3);border-color:rgba(255,255,255,.22)}
.sb.solid{background:var(--surface);backdrop-filter:none;-webkit-backdrop-filter:none;border-color:var(--border)}
.sb.minimal{background:transparent;backdrop-filter:none;-webkit-backdrop-filter:none;border-color:transparent;box-shadow:none}
body[data-theme="light"] .sb.glass{background:rgba(255,255,255,.72)}
.shortcut-icon{width:34px;height:34px;object-fit:cover;border-radius:50%;border:0;background:#000}.shortcut-fallback{width:34px;height:34px;border-radius:50%;border:0;display:flex;align-items:center;justify-content:center;background:var(--accent);color:white;font-weight:700}
.sc{display:flex;flex-direction:column;align-items:center;gap:9px;color:var(--text);text-decoration:none;font-size:13px;font-weight:500;transition:transform .15s}
.sc:active{opacity:.72}
.sc i{width:60px;height:60px;border-radius:19px;display:flex;align-items:center;justify-content:center;background:var(--surface);border:1px solid var(--border);box-shadow:0 6px 16px rgba(0,0,0,.16);backdrop-filter:blur(18px);-webkit-backdrop-filter:blur(18px);overflow:hidden}
.sc svg{width:34px;height:34px;filter:drop-shadow(0 1px 1px rgba(0,0,0,.10))}
.sc:nth-child(1) i,.sc:nth-child(2) i,.sc:nth-child(5) i,.sc:nth-child(7) i,.sc:nth-child(8) i{background:#000;border-color:#000}
.sc:nth-child(3) i{background:#24292f;border-color:#454b54}
.sc:nth-child(4) i{background:#1877f2;border-color:#1877f2}
.sc:nth-child(6) i{background:#080808;border-color:#303030}
.sc:nth-child(5) svg text{fill:#202124}
.card{margin-top:30px;width:100%;max-width:520px;border-radius:26px;padding:6px 16px 12px}
#discoverCard.glass{position:relative;overflow:hidden;background:rgba(24,22,32,.34);border:1px solid rgba(255,255,255,.20);backdrop-filter:blur(32px) saturate(1.4);-webkit-backdrop-filter:blur(32px) saturate(1.4);box-shadow:0 10px 30px rgba(0,0,0,.16)}
body[data-theme="light"] #discoverCard.glass{background:rgba(255,255,255,.36);border-color:rgba(40,32,65,.20);box-shadow:0 10px 28px rgba(45,35,75,.10);backdrop-filter:blur(32px) saturate(1.3);-webkit-backdrop-filter:blur(32px) saturate(1.3)}
body[data-theme="oled"] #discoverCard.glass{background:rgba(18,18,22,.52);border-color:rgba(255,255,255,.16);backdrop-filter:blur(32px) saturate(1.25);-webkit-backdrop-filter:blur(32px) saturate(1.25)}
#discoverCard .it{background:rgba(255,255,255,.025)}
body[data-theme="light"] #discoverCard .it{background:rgba(255,255,255,.18)}
.ch{display:flex;align-items:center;gap:12px;padding:12px 0}
.ch b{flex:1;font-weight:500;font-size:19px}
.ib{display:flex;flex:0 0 40px;align-items:center;justify-content:center;width:40px;height:40px;min-width:40px;padding:0;margin:0;color:var(--muted);text-decoration:none;box-sizing:border-box;background:transparent!important;border:0!important;border-radius:50%;outline:none!important;box-shadow:none!important;-webkit-appearance:none;appearance:none;-webkit-tap-highlight-color:transparent}
.ib:focus,.ib:focus-visible,.ib:active{background:transparent!important;outline:none!important;box-shadow:none!important}
.ib svg{display:block;width:20px;height:20px;flex:none;transform:none;pointer-events:none}
@keyframes sp{to{transform:rotate(360deg)}}
.spin svg{animation:sp .9s linear infinite}
.it{display:block;padding:14px 2px;border-top:1px solid var(--divider);color:var(--text);text-decoration:none}
.it b{display:block;font-weight:500;font-size:15.5px;line-height:1.4}
.meta{margin-top:9px;font-size:12px;color:var(--muted);display:flex;align-items:center;gap:8px}
.meta span:nth-child(2){flex:1}
.av{width:20px;height:20px;border-radius:50%;background:rgba(154,134,255,.18);color:var(--accent2);display:flex;align-items:center;justify-content:center;font-size:11px}
.shr{display:flex;width:30px;height:24px;align-items:center;justify-content:flex-end;font-style:normal}
@keyframes sh{0%{opacity:.35}50%{opacity:.7}100%{opacity:.35}}
.sk{height:56px;border-radius:12px;background:var(--surface);margin:10px 0;animation:sh 1.3s infinite}
.err{padding:22px 4px;color:var(--muted);font-size:14px;text-align:center}
</style></head><body>
<svg class="waves" viewBox="0 0 400 800" preserveAspectRatio="none">
<defs>
<linearGradient id="g1" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#7c5cff" stop-opacity="0"/><stop offset="1" stop-color="#7c5cff" stop-opacity=".38"/></linearGradient>
<linearGradient id="g2" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#9a6bff" stop-opacity="0"/><stop offset="1" stop-color="#9a6bff" stop-opacity=".24"/></linearGradient>
<linearGradient id="fl" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#b18cff"/><stop offset="1" stop-color="#6a3cff"/></linearGradient>
</defs>
<path d="M-20,130 C80,70 200,180 420,50 L420,-20 L-20,-20 Z" fill="url(#g1)"/>
<path d="M-20,200 C110,120 240,220 420,110 L420,-20 L-20,-20 Z" fill="url(#g2)"/>
<path d="M-20,690 C100,650 230,750 420,670 L420,820 L-20,820 Z" fill="url(#g1)"/>
<path d="M-20,745 C130,700 250,790 420,730 L420,820 L-20,820 Z" fill="url(#g2)"/>
</svg>
<div class="wrap">
<div class="logo a1">AETHE<span>R</span></div>
<div class="ul a1"></div>
$greetDiv
<div class="sb $searchWidgetStyle a3" onclick="location.href='aether://search'">
<svg width="26" height="26" viewBox="0 0 48 48"><path fill="#EA4335" d="M24 9.5c3.54 0 6.71 1.22 9.21 3.6l6.85-6.85C35.9 2.38 30.47 0 24 0 14.62 0 6.51 5.38 2.56 13.22l7.98 6.19C12.43 13.72 17.74 9.5 24 9.5z"/><path fill="#4285F4" d="M46.98 24.55c0-1.57-.15-3.09-.38-4.55H24v9.02h12.94c-.58 2.96-2.26 5.48-4.78 7.18l7.73 6c4.51-4.18 7.09-10.36 7.09-17.65z"/><path fill="#FBBC05" d="M10.53 28.59c-.48-1.45-.76-2.99-.76-4.59s.27-3.14.76-4.59l-7.98-6.19C.92 16.46 0 20.12 0 24c0 3.88.92 7.54 2.56 10.78l7.97-6.19z"/><path fill="#34A853" d="M24 48c6.48 0 11.93-2.13 15.89-5.81l-7.73-6c-2.15 1.45-4.92 2.3-8.16 2.3-6.26 0-11.57-4.22-13.47-9.91l-7.98 6.19C6.51 42.62 14.62 48 24 48z"/></svg>
<span class="ph">Search or enter URL</span>
<span class="ic" style="$voiceStyle" onclick="event.stopPropagation();location.href='aether://voice'"><svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="var(--text)" stroke-width="2" stroke-linecap="round"><rect x="9" y="2" width="6" height="12" rx="3"/><path d="M5 11a7 7 0 0 0 14 0M12 18v4M8 22h8"/></svg></span>
<span class="dv" style="$dividerStyle"></span>
<span class="ic" style="$lensStyle" onclick="event.stopPropagation();location.href='https://lens.google.com/'"><svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 8V5a1 1 0 0 1 1-1h3M16 4h3a1 1 0 0 1 1 1v3M20 16v3a1 1 0 0 1-1 1h-3M8 20H5a1 1 0 0 1-1-1v-3"/><circle cx="12" cy="12" r="3.5"/></svg></span>
</div>
<div class="grid a4" id="shortcuts"></div>
<div class="card glass a5" id="discoverCard" style="display:$discoverDisplay">
<div class="ch">
<svg width="26" height="26" viewBox="0 0 24 24"><path d="M12 2c1 3-1 4.5-2.5 6.5C8 10.5 7 12 7 14.5A5 5 0 0 0 17 14.5c0-2-1-3.2-2-4.5 0 1.2-.6 2-1.4 2.4C14 9.5 13.5 5 12 2z" fill="url(#fl)"/></svg>
<b>Discover</b>
<a class="ib" id="rf" href="aether://feed" onclick="this.classList.add('spin')"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20 12a8 8 0 1 1-2.3-5.6"/><path d="M20 4v5h-5"/></svg></a>
<a class="ib" href="aether://feedlang"><svg width="22" height="22" viewBox="0 0 24 24" fill="currentColor"><circle cx="12" cy="5" r="1.9"/><circle cx="12" cy="12" r="1.9"/><circle cx="12" cy="19" r="1.9"/></svg></a>
</div>
<div id="feed"><div class="sk"></div><div class="sk"></div><div class="sk"></div></div>
</div>
</div>
<script>
window.vxSetTheme=function(t){document.body.setAttribute('data-theme',t||'purple');};
window.vxSetDiscover=function(on){var d=document.getElementById('discoverCard');if(d)d.style.display=on?'block':'none';};
(function(){var arr=[];try{arr=JSON.parse($shortcutData);}catch(e){}var grid=document.getElementById('shortcuts');arr.forEach(function(x){var a=document.createElement('a');a.className='sc';a.href=x.url;var i=document.createElement('i');i.className='glass';var im=document.createElement('img');im.className='shortcut-icon';try{im.src='https://www.google.com/s2/favicons?domain='+encodeURIComponent(new URL(x.url).hostname)+'&sz=128';}catch(e){}var fb=document.createElement('span');fb.className='shortcut-fallback';fb.textContent=(x.name||'?').charAt(0).toUpperCase();im.onerror=function(){im.replaceWith(fb);};i.appendChild(im);a.appendChild(i);var t=document.createElement('span');t.textContent=x.name;a.appendChild(t);grid.appendChild(a);});if('$homeBg'.length>0){document.body.classList.add('has-home-bg');document.body.style.setProperty('--home-bg','url("data:image/jpeg;base64,$homeBg")');}})();
function greet(h){
  if(h>=5&&h<12) return 'Good morning';
  if(h>=12&&h<17) return 'Good afternoon';
  if(h>=17&&h<20) return 'Good evening';
  return 'Good night';
}
function tick(){
  var c=document.getElementById('clock');
  if(!c) return;
  var d=new Date();
  c.textContent=greet(d.getHours())+' | '+d.toLocaleTimeString('en-US',{hour:'2-digit',minute:'2-digit'});
}
tick(); setInterval(tick,20000);
function ago(ms){
  var m=Math.floor((Date.now()-ms)/60000);
  if(m<1) return 'now';
  if(m<60) return m+'m ago';
  var h=Math.floor(m/60);
  if(h<24) return h+'h ago';
  return Math.floor(h/24)+'d ago';
}
var SHARE='<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="var(--muted)" stroke-width="2" stroke-linecap="round"><circle cx="6" cy="12" r="2.4"/><circle cx="18" cy="6" r="2.4"/><circle cx="18" cy="18" r="2.4"/><path d="M8.2 11L15.8 7M8.2 13L15.8 17"/></svg>';
window.vxFeed=function(json){
  var items;
  try{ items=JSON.parse(json); }catch(e){ return; }
  var f=document.getElementById('feed');
  f.innerHTML='';
  var rf=document.getElementById('rf'); if(rf) rf.classList.remove('spin');
  items.forEach(function(x){
    var a=document.createElement('a'); a.className='it'; a.href=x.l;
    var b=document.createElement('b'); b.textContent=x.t; a.appendChild(b);
    var m=document.createElement('div'); m.className='meta';
    var av=document.createElement('span'); av.className='av'; av.textContent=(x.s||'?').charAt(0).toUpperCase(); m.appendChild(av);
    var sp=document.createElement('span'); sp.textContent=(x.s||'')+(x.m?' \u00b7 '+ago(x.m):''); m.appendChild(sp);
    var sh=document.createElement('i'); sh.className='shr'; sh.innerHTML=SHARE;
    sh.onclick=function(ev){ ev.preventDefault(); ev.stopPropagation(); location.href='aether://share?u='+encodeURIComponent(x.l); };
    m.appendChild(sh); a.appendChild(m); f.appendChild(a);
  });
};
window.vxFeedErr=function(){
  var rf=document.getElementById('rf'); if(rf) rf.classList.remove('spin');
  var f=document.getElementById('feed');
  if(f.querySelector('.sk')) f.innerHTML='<div class="err">Could not load news. Pull down to retry.</div>';
};
</script></body></html>
"""
    }

    private fun feedJs(js: String) {
        for (w in tabs) {
            if (shown(w.url).isEmpty()) w.evaluateJavascript(js, null)
        }
    }

    private fun pushFeed(json: String) {
        feedJs("window.vxFeed&&window.vxFeed(" + JSONObject.quote(json) + ")")
    }

    private fun loadFeed(force: Boolean) {
        if (!prefs.getBoolean("discover_enabled", true)) { feedJs("window.vxSetDiscover&&window.vxSetDiscover(false)"); return }
        val cached = prefs.getString("feed_json" + feedIdx, null)
        val time = prefs.getLong("feed_time" + feedIdx, 0L)
        if (cached != null) pushFeed(cached)
        if (!force && cached != null && System.currentTimeMillis() - time < 30 * 60 * 1000L) return
        if (feedBusy) return
        feedBusy = true
        val idx = feedIdx
        Thread {
            val json = fetchFeed(idx)
            runOnUiThread {
                feedBusy = false
                if (json != null) {
                    prefs.edit().putString("feed_json" + idx, json).putLong("feed_time" + idx, System.currentTimeMillis()).apply()
                    if (idx == feedIdx) pushFeed(json)
                } else {
                    feedJs("window.vxFeedErr&&window.vxFeedErr()")
                }
                pull.finish()
            }
        }.start()
    }

    private fun cycleFeed() {
        feedIdx = (feedIdx + 1) % feeds.size
        prefs.edit().putInt("feed", feedIdx).apply()
        toast("Discover: " + feeds[feedIdx].first)
        loadFeed(true)
    }

    private fun fetchFeed(idx: Int): String? {
        return try {
            val con = URL(feeds[idx].second).openConnection() as HttpURLConnection
            con.connectTimeout = 6000; con.readTimeout = 8000
            con.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Mobile Safari/537.36")
            val data = con.inputStream.use { it.readBytes() }
            parseRss(data)
        } catch (e: Exception) { null }
    }

    private fun parseRss(data: ByteArray): String? {
        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(data), "UTF-8")
        val arr = JSONArray()
        val fmt = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", Locale.ENGLISH)
        var inItem = false; var title = ""; var link = ""; var date = ""; var src = ""
        var ev = parser.eventType
        while (ev != XmlPullParser.END_DOCUMENT && arr.length() < 14) {
            if (ev == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "item" -> { inItem = true; title = ""; link = ""; date = ""; src = "" }
                    "title" -> { if (inItem) title = parser.nextText() }
                    "link" -> { if (inItem) link = parser.nextText() }
                    "pubDate" -> { if (inItem) date = parser.nextText() }
                    "source" -> { if (inItem) src = parser.nextText() }
                }
            } else if (ev == XmlPullParser.END_TAG && parser.name == "item") {
                inItem = false
                var t = title; var s = src
                val cut = t.lastIndexOf(" - ")
                if (cut > 0) {
                    if (s.isEmpty()) s = t.substring(cut + 3)
                    t = t.substring(0, cut)
                }
                var ms = 0L
                try { ms = fmt.parse(date)?.time ?: 0L } catch (e: Exception) {}
                if (t.isNotEmpty() && link.isNotEmpty()) {
                    val o = JSONObject()
                    o.put("t", t); o.put("s", s); o.put("l", link); o.put("m", ms)
                    arr.put(o)
                }
            }
            ev = parser.next()
        }
        return if (arr.length() > 0) arr.toString() else null
    }

    private fun skipName(d: ByteArray, start: Int): Int {
        var p = start
        while (p < d.size) {
            val len = d[p].toInt() and 0xFF
            if (len == 0) return p + 1
            if ((len and 0xC0) == 0xC0) return p + 2
            p += len + 1
        }
        return p
    }

    private fun parseBlocked(d: ByteArray): Boolean {
        if (d.size < 12) return false
        val rcode = d[3].toInt() and 0x0F
        if (rcode == 3 || rcode == 5) return true
        val qd = ((d[4].toInt() and 0xFF) shl 8) or (d[5].toInt() and 0xFF)
        val an = ((d[6].toInt() and 0xFF) shl 8) or (d[7].toInt() and 0xFF)
        var pos = 12
        for (q in 0 until qd) pos = skipName(d, pos) + 4
        for (a in 0 until an) {
            pos = skipName(d, pos)
            if (pos + 10 > d.size) return false
            val type = ((d[pos].toInt() and 0xFF) shl 8) or (d[pos + 1].toInt() and 0xFF)
            val rdlen = ((d[pos + 8].toInt() and 0xFF) shl 8) or (d[pos + 9].toInt() and 0xFF)
            pos += 10
            if (pos + rdlen > d.size) return false
            if ((type == 1 && rdlen == 4) || (type == 28 && rdlen == 16)) {
                var zero = true
                for (k in 0 until rdlen) { if (d[pos + k].toInt() != 0) zero = false }
                if (zero) return true
            }
            pos += rdlen
        }
        return false
    }

    private fun dohBlocked(host: String): Boolean {
        val cached = dnsCache[host]
        if (cached != null) return cached
        var ok = false; var result = false
        try {
            val out = ByteArrayOutputStream()
            out.write(byteArrayOf(0x12, 0x34, 0x01, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00))
            for (label in host.split(".")) {
                if (label.isEmpty()) continue
                val b = label.toByteArray()
                out.write(b.size); out.write(b)
            }
            out.write(0)
            out.write(byteArrayOf(0x00, 0x01, 0x00, 0x01))
            val con = URL(dohUrl).openConnection() as HttpURLConnection
            con.requestMethod = "POST"; con.connectTimeout = 2500; con.readTimeout = 2500; con.doOutput = true
            con.setRequestProperty("Content-Type", "application/dns-message")
            con.setRequestProperty("Accept", "application/dns-message")
            con.outputStream.use { it.write(out.toByteArray()) }
            if (con.responseCode == 200) {
                val data = con.inputStream.use { it.readBytes() }
                result = parseBlocked(data); ok = true
            }
            con.disconnect()
        } catch (e: Exception) {}
        if (ok) dnsCache[host] = result
        return result
    }

    private fun youtubeRule(): Rule {
        val css = ".ytp-ad-overlay-container,.ytp-ad-image-overlay,#masthead-ad,ytd-ad-slot-renderer,ytd-promoted-sparkles-web-renderer,.ytd-display-ad-renderer{display:none!important}"
        val js = """
(function(){
  if(window.__vxYT) return; window.__vxYT=1;
  setInterval(function(){
    var b=document.querySelector('.ytp-ad-skip-button,.ytp-skip-ad-button,.ytp-ad-skip-button-modern');
    if(b) b.click();
    var p=document.querySelector('.html5-video-player');
    var v=document.querySelector('video');
    if(!p||!v) return;
    var ad=p.classList.contains('ad-showing');
    if(ad && !window.__vxM){ window.__vxM=1; v.muted=true; }
    if(ad && isFinite(v.duration) && v.duration>0){ v.currentTime=v.duration; }
    if(!ad && window.__vxM){ window.__vxM=0; v.muted=false; }
  },400);
})();
"""
        return Rule("youtube.com", css, js, true)
    }

    private fun loadRules() {
        val raw = prefs.getString("rules", null)
        if (raw == null) {
            rules.add(youtubeRule()); saveRules(); return
        }
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                rules.add(Rule(o.getString("host"), o.optString("css"), o.optString("js"), o.optBoolean("on", true)))
            }
        } catch (e: Exception) {}
    }

    private fun saveRules() {
        val arr = JSONArray()
        for (r in rules) {
            val o = JSONObject(); o.put("host", r.host); o.put("css", r.css); o.put("js", r.js); o.put("on", r.on)
            arr.put(o)
        }
        prefs.edit().putString("rules", arr.toString()).apply()
    }

    private fun matches(host: String, ruleHost: String): Boolean = host == ruleHost || host.endsWith(".$ruleHost")

    private fun cssJs(id: String, css: String): String =
        "(function(){var s=document.getElementById('$id');if(!s){s=document.createElement('style');s.id='$id';document.documentElement.appendChild(s);}s.textContent=" + JSONObject.quote(css) + ";})();"

    private fun inject(w: WebView, url: String?) {
        val host = hostOf(url) ?: return
        for ((i, r) in rules.withIndex()) {
            if (!r.on || !matches(host, r.host)) continue
            if (r.css.isNotBlank()) w.evaluateJavascript(cssJs("vxcss" + i, r.css), null)
            if (r.js.isNotBlank()) w.evaluateJavascript("try{" + r.js + "\n}catch(e){}", null)
        }
    }

    private fun showRuleEditor(hostIn: String) {
        val existing = rules.firstOrNull { it.host == hostIn }
        val pad = dp(16)
        val col = LinearLayout(this); col.orientation = LinearLayout.VERTICAL; col.setPadding(pad, pad, pad, pad)

        val hostEt = EditText(this); hostEt.setSingleLine(); hostEt.hint = "domain (e.g. youtube.com)"; hostEt.setText(hostIn)
        val cssEt = EditText(this); cssEt.hint = "Custom CSS"; cssEt.minLines = 4; cssEt.gravity = Gravity.TOP; cssEt.setText(existing?.css ?: "")
        val jsEt = EditText(this); jsEt.hint = "Custom JS"; jsEt.minLines = 6; jsEt.gravity = Gravity.TOP; jsEt.setText(existing?.js ?: "")
        val onCb = CheckBox(this); onCb.text = "Enabled"; onCb.isChecked = existing?.on ?: true

        col.addView(hostEt); col.addView(cssEt); col.addView(jsEt); col.addView(onCb)
        val sv = ScrollView(this); sv.addView(col)

        AlertDialog.Builder(this)
            .setTitle("Site injector")
            .setView(sv)
            .setPositiveButton("Save") { _, _ ->
                val h = hostEt.text.toString().trim().lowercase()
                if (h.isNotEmpty()) {
                    rules.removeAll { it.host == hostIn || it.host == h }
                    rules.add(Rule(h, cssEt.text.toString(), jsEt.text.toString(), onCb.isChecked))
                    saveRules(); tabs[cur].reload()
                }
            }
            .setNegativeButton("Delete") { _, _ ->
                rules.removeAll { it.host == hostIn }
                saveRules(); tabs[cur].reload()
            }
            .setNeutralButton("Cancel", null)
            .show()
    }

    private fun editSiteRule() {
        val h = hostOf(tabs[cur].url)
        if (h == null || h == "aether.local") { toast("Open a site first"); return }
        showRuleEditor(h.removePrefix("www.").removePrefix("m."))
    }

    private fun screenshot() {
        val w = tabs[cur]
        if (w.width <= 0 || w.height <= 0) return
        try {
            val bmp = Bitmap.createBitmap(w.width, w.height, Bitmap.Config.ARGB_8888)
            w.draw(Canvas(bmp))
            val cv = ContentValues()
            cv.put(MediaStore.Images.Media.DISPLAY_NAME, "Aether_" + System.currentTimeMillis() + ".png")
            cv.put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= 29) cv.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Aether")
            val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv) ?: return
            contentResolver.openOutputStream(uri)?.use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            toast("Saved: Pictures/Aether")
        } catch (e: Exception) { toast("Screenshot save failed") }
    }

    private fun toggleDesktop() {
        desktop = !desktop
        tabs[cur].settings.userAgentString = if (desktop) desktopUa else WebSettings.getDefaultUserAgent(this)
        tabs[cur].reload()
    }

    private fun sharePage() {
        val u = tabs[cur].url
        if (u == null || shown(u).isEmpty()) { toast("Open a site first"); return }
        shareText(u)
    }

    private fun cycleEngine() {
        engineIdx = (engineIdx + 1) % engines.size
        prefs.edit().putInt("engine", engineIdx).apply()
        toast("Search engine: " + engines[engineIdx].first)
    }


    private fun loadEngineLogo(target: ImageView, domain: String) {
        Thread {
            var connection: HttpURLConnection? = null
            try {
                connection = URL("https://www.google.com/s2/favicons?domain=" + domain + "&sz=128")
                    .openConnection() as HttpURLConnection
                connection.connectTimeout = 4000
                connection.readTimeout = 4000
                connection.instanceFollowRedirects = true
                val bitmap = connection.inputStream.use { BitmapFactory.decodeStream(it) }
                if (bitmap != null) runOnUiThread { target.setImageBitmap(bitmap) }
            } catch (_: Exception) {
                // Keep the built-in search icon as an offline fallback.
            } finally {
                connection?.disconnect()
            }
        }.start()
    }

    private fun showSearchEngineSettings() {
        val dialogBody = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(8), dp(18), dp(8))
        }
        val hint = TextView(this).apply {
            text = "Choose the provider used when you search from the address bar and homepage."
            textSize = 12.5f
            setTextColor(cGray)
            setPadding(dp(2), 0, dp(2), dp(12))
        }
        dialogBody.addView(hint)
        val dialog = AlertDialog.Builder(this).setTitle("Search Engine").setView(dialogBody)
            .setNegativeButton("Close", null).create()
        val names = arrayOf("Google", "DuckDuckGo", "Bing")
        val descriptions = arrayOf("Fast, familiar web search", "Privacy-focused search", "Microsoft web search")
        for (i in names.indices) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(10), dp(12), dp(10))
                background = glass(18, 0x32, 0x18)
            }
            val logo = ImageView(this).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                setPadding(dp(8), dp(8), dp(8), dp(8))
                setImageResource(android.R.drawable.ic_menu_search)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(if (themeMode == "light") Color.parseColor("#F0EEF6") else Color.parseColor("#292536"))
                }
            }
            loadEngineLogo(logo, arrayOf("google.com", "duckduckgo.com", "bing.com")[i])
            row.addView(logo, lp(dp(46), dp(46)))
            val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), 0, 0, 0) }
            texts.addView(TextView(this).apply { text = names[i]; textSize = 15f; setTextColor(cText); typeface = Typeface.DEFAULT_BOLD })
            texts.addView(TextView(this).apply { text = descriptions[i]; textSize = 11.5f; setTextColor(cGray) })
            row.addView(texts, lp(0, wc, 1f))
            val chosen = TextView(this).apply {
                text = if (engineIdx == i) "✓" else ""
                textSize = 20f
                setTextColor(cAccent)
                gravity = Gravity.CENTER
            }
            row.addView(chosen, lp(dp(28), dp(40)))
            val params = lp(mp, wc).apply { setMargins(0, dp(5), 0, dp(5)) }
            dialogBody.addView(row, params)
            pressAnim(row)
            row.setOnClickListener {
                engineIdx = i
                prefs.edit().putInt("engine", engineIdx).apply()
                dialog.dismiss()
                toast("Search engine: " + engines[engineIdx].first)
            }
        }
        dialog.show()
    }

    private fun showSearchWidgetSettings() {
        val selected = when (prefs.getString("search_widget_style", "glass")) {
            "solid" -> 1
            "minimal" -> 2
            else -> 0
        }
        val values = arrayOf("glass", "solid", "minimal")
        val names = arrayOf("Glass", "Solid", "Minimal")
        val descriptions = arrayOf("Soft blur with a translucent surface", "Clear filled surface with stronger contrast", "Clean and lightweight")
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(6), dp(18), dp(8))
        }
        root.addView(TextView(this).apply {
            text = "Match your Aether homepage with a search bar style."
            textSize = 12.5f
            setTextColor(cGray)
            setPadding(dp(2), 0, dp(2), dp(12))
        })
        val preview = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(12), dp(12), dp(12))
        }
        val previewBg = glass(18, 0x45, 0x25)
        preview.background = previewBg
        val previewText = TextView(this).apply {
            text = "Search the web..."
            textSize = 14f
            setTextColor(cGray)
        }
        preview.addView(previewText, lp(0, dp(34), 1f))
        preview.addView(TextView(this).apply { text = "🎙"; textSize = 18f; gravity = Gravity.CENTER }, lp(dp(34), dp(34)))
        preview.addView(TextView(this).apply { text = "⌕"; textSize = 24f; gravity = Gravity.CENTER; setTextColor(cAccent) }, lp(dp(34), dp(34)))
        root.addView(preview, lp(mp, wc))
        val dialog = AlertDialog.Builder(this).setTitle("Search Bar Widget").setView(root)
            .setNegativeButton("Close", null).create()
        for (i in names.indices) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(10), dp(12), dp(10))
                background = glass(16, 0x30, 0x16)
            }
            val radio = TextView(this).apply {
                text = if (selected == i) "●" else "○"
                textSize = 19f
                setTextColor(cAccent)
                gravity = Gravity.CENTER
            }
            row.addView(radio, lp(dp(30), dp(34)))
            val labels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(8), 0, 0, 0) }
            labels.addView(TextView(this).apply { text = names[i]; textSize = 14f; setTextColor(cText); typeface = Typeface.DEFAULT_BOLD })
            labels.addView(TextView(this).apply { text = descriptions[i]; textSize = 11f; setTextColor(cGray) })
            row.addView(labels, lp(0, wc, 1f))
            val p = lp(mp, wc).apply { setMargins(0, dp(5), 0, dp(5)) }
            root.addView(row, p)
            pressAnim(row)
            row.setOnClickListener {
                prefs.edit().putString("search_widget_style", values[i]).apply()
                refreshHomeIfVisible()
                dialog.dismiss()
            }
        }
        val voice = Switch(this).apply {
            text = "Voice search button"
            setTextColor(cText)
            isChecked = prefs.getBoolean("search_widget_voice", true)
            setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean("search_widget_voice", checked).apply(); refreshHomeIfVisible() }
        }
        val lens = Switch(this).apply {
            text = "Google Lens button"
            setTextColor(cText)
            isChecked = prefs.getBoolean("search_widget_lens", true)
            setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean("search_widget_lens", checked).apply(); refreshHomeIfVisible() }
        }
        root.addView(voice)
        root.addView(lens)
        dialog.show()
    }

    private fun showSearchWidgetButtons() {
        showSearchWidgetSettings()
    }

    private fun toggleBackgroundAudio() {
        backgroundAudioEnabled = !backgroundAudioEnabled
        prefs.edit().putBoolean("background_audio", backgroundAudioEnabled).apply()
        toast(if (backgroundAudioEnabled) "Background audio enabled" else "Background audio disabled")
        dismissToolbox()
    }

    private fun installAndCreateShortcut() {
        val url = tabs.getOrNull(cur)?.url
        if (url.isNullOrBlank() || shown(url).isEmpty()) { toast("Open a website first"); return }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) { toast("Shortcut pinning is not supported"); return }
        val manager = getSystemService(ShortcutManager::class.java)
        if (manager == null || !manager.isRequestPinShortcutSupported) { toast("Your launcher does not support pinned shortcuts"); return }
        val title = (tabs.getOrNull(cur)?.title ?: hostOf(url) ?: "Website").take(35)
        val intent = Intent(this, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse(url)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val info = ShortcutInfo.Builder(this, "aether_" + url.hashCode())
            .setShortLabel(title.take(25))
            .setLongLabel(title)
            .setIcon(Icon.createWithResource(this, R.mipmap.ic_launcher))
            .setIntent(intent)
            .build()
        if (manager.requestPinShortcut(info, null)) toast("Shortcut request sent") else toast("Could not create shortcut")
    }


    private fun showHelp() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgGradient()
            setPadding(dp(20), dp(26), dp(20), dp(24))
        }
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val back = IconView(this, 0).apply { tint = cGray; setOnClickListener { closeOverlay() } }
        header.addView(back, lp(dp(42), dp(44)))
        header.addView(TextView(this).apply {
            text = "Help & Feedback"
            textSize = 20f
            setTextColor(cText)
            typeface = Typeface.DEFAULT_BOLD
        }, lp(0, wc, 1f))
        val close = IconView(this, 7).apply { tint = cGray; setOnClickListener { closeOverlay() } }
        header.addView(close, lp(dp(40), dp(44)))
        page.addView(header)
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(28), dp(20), dp(26))
            background = glass(24, 0x42, 0x20)
        }
        val mark = TextView(this).apply {
            text = "?"
            textSize = 34f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(cAccent) }
        }
        hero.addView(mark, lp(dp(66), dp(66)))
        hero.addView(TextView(this).apply {
            text = "How can we help?"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(cText)
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, dp(6))
        })
        hero.addView(TextView(this).apply {
            text = "Found a bug, need help, or have an idea to improve Aether? Send us a message."
            textSize = 13f
            setTextColor(cGray)
            gravity = Gravity.CENTER
        })
        val heroParams = lp(mp, wc).apply { setMargins(0, dp(22), 0, dp(18)) }
        page.addView(hero, heroParams)
        page.addView(tile(Tool(25, "Report a bug", "Tell us what went wrong") { closeOverlay(); newTab(feedbackUrl) }))
        page.addView(tile(Tool(16, "Share feedback", "Suggest a feature or improvement") { closeOverlay(); newTab(feedbackUrl) }))
        page.addView(tile(Tool(6, "Contact developer", "Open the Aether support page") { closeOverlay(); newTab(feedbackUrl) }))
        val scroll = ScrollView(this).apply { isFillViewport = true; addView(page) }
        openOverlay(scroll)
    }


    private fun ensureFeatureDefaults() {
        val defaults = listOf(
            "tracker_blocking" to true,
            "cookie_control" to true,
            "third_party_cookies" to false,
            "https_only" to true,
            "fingerprint_protection" to true,
            "clipboard_warn" to true,
            "password_warn" to true,
            "popup_blocker" to true,
            "safe_browsing" to true,
            "auto_clear_history" to false,
            "video_download_detect" to true,
            "background_audio" to true,
            "video_screenshot" to true,
            "video_ab_repeat" to true,
            "video_audio_only" to true,
            "video_auto_rotate" to true,
            "video_gestures" to true,
            "download_auto_rename" to true,
            "download_notifications" to true,
            "download_duplicate_check" to true,
            "toolbar_home" to true,
            "toolbar_new_tab" to true,
            "toolbar_tabs" to true,
            "toolbar_menu" to true,
            "toolbar_bottom" to false,
            "tab_animation" to true,
            "external_links_new_tab" to true
        )
        val editor = prefs.edit()
        var changed = false
        defaults.forEach { (key, value) ->
            if (!prefs.contains(key)) {
                editor.putBoolean(key, value)
                changed = true
            }
        }
        if (changed) editor.apply()
    }

    private fun prefBool(key: String, def: Boolean = false) = prefs.getBoolean(key, def)

    private fun applyPrivacySettings(w: WebView) {
        val cm = CookieManager.getInstance()
        cm.setAcceptCookie(prefBool("cookie_control", true))
        cm.setAcceptThirdPartyCookies(w, prefBool("third_party_cookies", false))
        w.settings.safeBrowsingEnabled = prefBool("safe_browsing", true)
        w.settings.javaScriptCanOpenWindowsAutomatically = !prefBool("popup_blocker", true)
        w.settings.setSupportMultipleWindows(prefBool("external_links_new_tab", true))
        if (prefBool("fingerprint_protection", false)) {
            w.settings.userAgentString = "Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
        } else if (!desktop) {
            w.settings.userAgentString = WebSettings.getDefaultUserAgent(this)
        }
    }

    private fun showSitePermissionManager() {
        val items = arrayOf("Clear saved location permissions", "Open Android app permissions")
        AlertDialog.Builder(this).setTitle("Website Permissions")
            .setItems(items) { _, which ->
                if (which == 0) {
                    GeolocationPermissions.getInstance().clearAll()
                    toast("Saved location permissions cleared")
                } else {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + packageName))
                    try { startActivity(intent) } catch (_: Exception) { toast("Settings unavailable") }
                }
            }.setNegativeButton("Close", null).show()
    }

    private fun showPrivacySettings() {
        val labels = arrayOf("Block known trackers", "Accept cookies", "Allow third-party cookies", "HTTPS-only navigation", "Fingerprinting reduction", "Clipboard read warning", "Warn before sending passwords over HTTP", "Block pop-up windows", "Google Safe Browsing", "Auto-clear history when app closes")
        val keys = arrayOf("tracker_blocking", "cookie_control", "third_party_cookies", "https_only", "fingerprint_protection", "clipboard_warn", "password_warn", "popup_blocker", "safe_browsing", "auto_clear_history")
        val defaults = booleanArrayOf(true, true, false, false, false, true, true, true, true, false)
        val checked = BooleanArray(keys.size) { i -> prefBool(keys[i], defaults[i]) }
        AlertDialog.Builder(this).setTitle("Privacy & Security")
            .setMultiChoiceItems(labels, checked) { _, i, value ->
                prefs.edit().putBoolean(keys[i], value).apply()
                if (i == 0) dnsCache.clear()
                tabs.forEach { applyPrivacySettings(it); if (i == 1 || i == 2) it.reload() }
                tabs.getOrNull(cur)?.let { installPrivacyGuards(it) }
            }
            .setNeutralButton("Secure DNS") { _, _ -> showDnsProviderSettings() }
            .setPositiveButton("Clear data") { _, _ -> showClearDataCategories() }
            .setNegativeButton("Done", null).show()
    }

    private fun showDnsProviderSettings() {
        val names = arrayOf("AdGuard DNS", "Cloudflare DNS", "Google DNS")
        val values = arrayOf("adguard", "cloudflare", "google")
        val current = values.indexOf(prefs.getString("secure_dns_provider", "adguard")).coerceAtLeast(0)
        AlertDialog.Builder(this).setTitle("Secure DNS provider")
            .setSingleChoiceItems(names, current) { d, which ->
                prefs.edit().putString("secure_dns_provider", values[which]).apply()
                dnsCache.clear()
                d.dismiss()
                toast(names[which] + " selected")
            }
            .setNeutralButton("Android Private DNS status") { _, _ ->
                val mode = Settings.Global.getString(contentResolver, "private_dns_mode") ?: "unknown"
                val provider = Settings.Global.getString(contentResolver, "private_dns_specifier") ?: "Not specified"
                AlertDialog.Builder(this).setTitle("Android Private DNS")
                    .setMessage("Mode: " + mode + "\nProvider: " + provider + "\nAether DNS-over-HTTPS is separate from Android Private DNS.")
                    .setPositiveButton("OK", null).show()
            }.setNegativeButton("Close", null).show()
    }

    private fun showClearDataCategories() {
        val labels = arrayOf("Browsing history", "Search history", "Cookies", "Cached files", "Form data", "Saved download list", "Website storage")
        val checked = booleanArrayOf(true, true, false, true, false, false, false)
        AlertDialog.Builder(this).setTitle("Clear browsing data")
            .setMultiChoiceItems(labels, checked) { _, i, value -> checked[i] = value }
            .setPositiveButton("Clear selected") { _, _ ->
                if (checked[0]) { webHist.clear(); saveWebHist() }
                if (checked[1]) { searchHist.clear(); saveSearchHist() }
                if (checked[2]) CookieManager.getInstance().removeAllCookies(null)
                if (checked[3]) tabs.forEach { it.clearCache(true) }
                if (checked[4]) tabs.forEach { it.clearFormData() }
                if (checked[5]) { downloadHist.clear(); saveDownloads() }
                if (checked[6]) WebStorage.getInstance().deleteAllData()
                toast("Selected data cleared")
            }.setNegativeButton("Cancel", null).show()
    }

    private fun installPrivacyGuards(w: WebView) {
        val clipboard = prefBool("clipboard_warn", true)
        val password = prefBool("password_warn", true)
        val fingerprint = prefBool("fingerprint_protection", false)
        val script = "(function(){window.__aetherPrivacyGuards=1;" +
            "if(" + clipboard + "){try{if(navigator.clipboard&&navigator.clipboard.readText){const old=navigator.clipboard.readText.bind(navigator.clipboard);navigator.clipboard.readText=()=>confirm('Allow this website to read your clipboard?')?old():Promise.reject(new Error('Denied'));}}catch(e){}}" +
            "if(" + password + "&&location.protocol==='http:'){document.addEventListener('submit',e=>{if(e.target&&e.target.querySelector('input[type=password]')&&!confirm('This page is not secure. Send your password over HTTP?'))e.preventDefault();},true);}" +
            "if(" + fingerprint + "){try{Object.defineProperty(navigator,'hardwareConcurrency',{get:()=>4});Object.defineProperty(navigator,'deviceMemory',{get:()=>4});}catch(e){}}" +
            "})();"
        w.evaluateJavascript(script, null)
    }


    private fun showVideoSettings() {
        val labels = arrayOf("Detect direct video files and show download button", "Background audio", "Video screenshot", "Enable A-B repeat controls", "Audio-only playback mode", "Auto-rotate fullscreen video", "Video gesture controls")
        val keys = arrayOf("video_download_detect", "background_audio", "video_screenshot", "video_ab_repeat", "video_audio_only", "video_auto_rotate", "video_gestures")
        val checked = BooleanArray(keys.size) { i -> prefBool(keys[i], true) }
        AlertDialog.Builder(this).setTitle("Video & Media")
            .setMultiChoiceItems(labels, checked) { _, i, value ->
                prefs.edit().putBoolean(keys[i], value).apply()
                if (i == 1) backgroundAudioEnabled = value
                if (i == 0 && !value) { detectedVideoUrl = null; refreshVideoQuickButton() }
                if (i == 0 && value) tabs.getOrNull(cur)?.let { installMediaMonitor(it) }
            }
            .setNeutralButton("Video tools") { _, _ -> showVideoQuickActions() }
            .setPositiveButton("Playback speed") { _, _ ->
                val options = arrayOf("0.5×", "1×", "1.25×", "1.5×", "2×")
                AlertDialog.Builder(this).setTitle("Playback speed")
                    .setItems(options) { _, n -> videoJs("var v=document.querySelector('video');if(v)v.playbackRate=" + floatArrayOf(0.5f,1f,1.25f,1.5f,2f)[n]) }.show()
            }.setNegativeButton("Done", null).show()
    }

    private fun refreshVideoQuickButton() {
        if (!::container.isInitialized) return
        videoQuickButton?.let { if (it.parent === container) container.removeView(it) }
        videoQuickButton = null
        if (!prefBool("video_download_detect", true) || detectedVideoUrl.isNullOrBlank()) return
        val button = TextView(this)
        button.text = "↓  Video"
        button.textSize = 13f
        button.setTextColor(Color.WHITE)
        button.gravity = Gravity.CENTER
        button.setPadding(dp(16), dp(10), dp(16), dp(10))
        button.background = glass(22, 0xE8, 0xD0)
        button.elevation = dp(10).toFloat()
        button.setOnClickListener { showVideoQuickActions() }
        val params = FrameLayout.LayoutParams(wc, wc, Gravity.BOTTOM or Gravity.END)
        params.setMargins(0, 0, dp(18), dp(22))
        container.addView(button, params)
        videoQuickButton = button
    }

    private fun showVideoQuickActions() {
        val url = detectedVideoUrl
        val labels = arrayOf("Download detected video", "Capture video screenshot", "Toggle video loop", "Toggle audio-only mode", "Set A-B repeat", "Volume boost", "Subtitle appearance", "Media queue", "Schedule detected video")
        AlertDialog.Builder(this).setTitle("Video tools").setItems(labels) { _, which ->
            when (which) {
                0 -> if (!url.isNullOrBlank()) startDownload(url, tabs.getOrNull(cur)?.settings?.userAgentString, null, "video/*") else toast("No direct video URL detected")
                1 -> captureVideoFrame()
                2 -> videoJs("var v=document.querySelector('video');if(v)v.loop=!v.loop")
                3 -> {
                    if (!prefBool("video_audio_only", true)) { toast("Enable Audio-only mode in Video & Media settings"); return@setItems }
                    videoJs("var v=document.querySelector('video');if(v){v.style.opacity=v.style.opacity==='0'?'1':'0';v.style.pointerEvents=v.style.opacity==='0'?'none':''}")
                }
                4 -> showAbRepeatDialog()
                5 -> showVolumeBoostDialog()
                6 -> showSubtitleSettings()
                7 -> showMediaQueue()
                8 -> showScheduleDownloadDialog()
            }
        }.setNegativeButton("Close", null).show()
    }

    private fun captureVideoFrame() {
        if (!prefBool("video_screenshot", true)) { toast("Enable Video screenshot in settings"); return }
        videoJs("try{var v=document.querySelector('video');if(v){var c=document.createElement('canvas');c.width=v.videoWidth;c.height=v.videoHeight;c.getContext('2d').drawImage(v,0,0);if(window.AetherVideo)AetherVideo.saveFrame(c.toDataURL('image/png').split(',')[1]);}}catch(e){}")
    }

    private fun saveVideoFrame(data: String?) {
        try {
            if (data.isNullOrBlank()) { toast("Video frame unavailable"); return }
            val bytes = Base64.decode(data, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: run { toast("Could not capture frame"); return }
            MediaStore.Images.Media.insertImage(contentResolver, bitmap, "Aether video screenshot", "Captured in Aether Browser")
            bitmap.recycle()
            toast("Video screenshot saved")
        } catch (_: Exception) { toast("This video does not allow frame capture") }
    }


    private fun showVolumeBoostDialog() {
        val options = arrayOf("Normal volume", "1.5× boost", "2× boost")
        AlertDialog.Builder(this).setTitle("Video volume boost")
            .setItems(options) { _, which ->
                val gain = floatArrayOf(1f, 1.5f, 2f)[which]
                videoJs("try{var v=document.querySelector('video');if(v){if(!v.__aetherGain){var c=new (window.AudioContext||window.webkitAudioContext)();var src=c.createMediaElementSource(v);var g=c.createGain();src.connect(g);g.connect(c.destination);v.__aetherGain=g;v.__aetherAudioContext=c;}v.__aetherGain.gain.value=" + gain + ";v.__aetherAudioContext.resume();}}catch(e){}")
                if (which > 0) toast("Volume boost may be blocked by protected players")
            }.show()
    }

    private fun showSubtitleSettings() {
        val options = arrayOf("Small subtitles", "Medium subtitles", "Large subtitles", "High contrast subtitles")
        AlertDialog.Builder(this).setTitle("Subtitle appearance")
            .setItems(options) { _, which ->
                val size = arrayOf("16px", "22px", "30px", "24px")[which]
                val bg = if (which == 3) "rgba(0,0,0,.92)" else "rgba(0,0,0,.68)"
                videoJs("var id='aether-cue-style';var s=document.getElementById(id)||document.createElement('style');s.id=id;s.textContent='video::cue{font-size:" + size + ";background-color:" + bg + ";color:#fff;text-shadow:none}';document.head.appendChild(s)")
            }.show()
    }

    private fun showMediaQueue() {
        if (mediaQueue.isEmpty()) { toast("No direct video links found on this page"); return }
        val labels = mediaQueue.map { Uri.parse(it).lastPathSegment ?: it }.toTypedArray()
        AlertDialog.Builder(this).setTitle("Media queue")
            .setItems(labels) { _, which -> newTab(mediaQueue.getOrNull(which) ?: return@setItems) }
            .setNegativeButton("Close", null).show()
    }

    private fun showAbRepeatDialog() {
        if (!prefBool("video_ab_repeat", true)) { toast("Enable A-B repeat in Video & Media settings"); return }
        val a = EditText(this).apply { hint = "Start time (seconds)"; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL }
        val b = EditText(this).apply { hint = "End time (seconds)"; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL }
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0); addView(a); addView(b) }
        AlertDialog.Builder(this).setTitle("A-B repeat").setView(box)
            .setPositiveButton("Start") { _, _ ->
                val start = a.text.toString().toFloatOrNull()
                val end = b.text.toString().toFloatOrNull()
                if (start != null && end != null && end > start) {
                    videoJs("var v=document.querySelector('video');if(v){if(v.__aetherAB)clearInterval(v.__aetherAB);v.currentTime=" + start + ";v.__aetherAB=setInterval(()=>{if(v.currentTime>=" + end + ")v.currentTime=" + start + "},120)}")
                } else toast("Enter valid A and B times")
            }.setNegativeButton("Cancel", null).show()
    }


    private fun showScheduleDownloadDialog() {
        val url = detectedVideoUrl
        if (url.isNullOrBlank()) { toast("Open a direct video file first"); return }
        val delays = longArrayOf(60_000L, 5 * 60_000L, 15 * 60_000L, 60 * 60_000L)
        val labels = arrayOf("In 1 minute", "In 5 minutes", "In 15 minutes", "In 1 hour")
        AlertDialog.Builder(this).setTitle("Schedule video download")
            .setItems(labels) { _, which ->
                val intent = Intent(this, ScheduledDownloadReceiver::class.java)
                    .putExtra("url", url)
                    .putExtra("folder", dlFolder)
                    .putExtra("ua", tabs.getOrNull(cur)?.settings?.userAgentString)
                val pending = android.app.PendingIntent.getBroadcast(
                    this, url.hashCode(), intent,
                    android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                )
                val alarm = getSystemService(ALARM_SERVICE) as android.app.AlarmManager
                alarm.setAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + delays[which], pending)
                toast("Video download scheduled " + labels[which].lowercase())
            }.setNegativeButton("Cancel", null).show()
    }

    private fun showDownloadSettings() {
        val labels = arrayOf("Automatically rename duplicate filenames", "Show download completion notifications", "Detect duplicate download URLs")
        val keys = arrayOf("download_auto_rename", "download_notifications", "download_duplicate_check")
        val checked = BooleanArray(keys.size) { i -> prefBool(keys[i], true) }
        AlertDialog.Builder(this).setTitle("Downloads")
            .setMultiChoiceItems(labels, checked) { _, i, value -> prefs.edit().putBoolean(keys[i], value).apply() }
            .setNeutralButton("Choose folder") { _, _ -> showDownloadFolderDialog() }
            .setPositiveButton("Done", null).show()
    }

    private fun showDownloadFolderDialog() {
        val folders = arrayOf("Aether", "Movies/Aether", "Documents/Aether", "Pictures/Aether", "Music/Aether")
        val current = folders.indexOf(dlFolder).coerceAtLeast(0)
        AlertDialog.Builder(this).setTitle("Download folder")
            .setSingleChoiceItems(folders, current) { d, which ->
                prefs.edit().putString("download_folder", folders[which]).apply()
                d.dismiss()
                toast("Downloads will be saved in Download/" + folders[which])
            }.setNegativeButton("Cancel", null).show()
    }

    private fun showUiSettings() {
        val labels = arrayOf("Show Home button", "Show New Tab button", "Show Tabs button", "Show Menu button", "Place toolbar at bottom", "Animate tab switching", "Open external links in new tabs")
        val keys = arrayOf("toolbar_home", "toolbar_new_tab", "toolbar_tabs", "toolbar_menu", "toolbar_bottom", "tab_animation", "external_links_new_tab")
        val checked = BooleanArray(keys.size) { i -> prefBool(keys[i], true) }
        AlertDialog.Builder(this).setTitle("UI & Navigation")
            .setMultiChoiceItems(labels, checked) { _, i, value ->
                prefs.edit().putBoolean(keys[i], value).apply()
                if (i < 4) applyToolbarVisibility()
                if (i == 6) tabs.forEach { applyPrivacySettings(it) }
                if (i == 4 && ::toolbarGroup.isInitialized) {
                    val lp = toolbarGroup.layoutParams as FrameLayout.LayoutParams
                    lp.gravity = if (value) Gravity.BOTTOM else Gravity.TOP
                    toolbarGroup.layoutParams = lp
                    toolbarGroup.translationY = 0f
                }
            }.setPositiveButton("Done", null).show()
    }

    private fun applyToolbarVisibility() {
        if (!::homeBtn.isInitialized) return
        homeBtn.visibility = if (prefBool("toolbar_home", true)) View.VISIBLE else View.GONE
        plusBtn.visibility = if (prefBool("toolbar_new_tab", true)) View.VISIBLE else View.GONE
        tabsBtn.visibility = if (prefBool("toolbar_tabs", true)) View.VISIBLE else View.GONE
        menuBtn.visibility = if (prefBool("toolbar_menu", true)) View.VISIBLE else View.GONE
    }

    private fun showToolbox() {
        dismissToolbox()
        val panel = ScrollView(this)
        panel.isFillViewport = false
        panel.isVerticalScrollBarEnabled = false
        val panelColors = when (themeMode) {
            "light" -> intArrayOf(Color.parseColor("#F7F6FA"), Color.parseColor("#EFEEF4"))
            "oled" -> intArrayOf(Color.parseColor("#18181B"), Color.parseColor("#09090B"))
            else -> intArrayOf(Color.parseColor("#292632"), Color.parseColor("#191720"))
        }
        val panelBg = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, panelColors)
        panelBg.cornerRadius = dp(26).toFloat()
        panelBg.setStroke(dp(1), if (themeMode == "light") Color.argb(0x38, 35, 30, 55) else Color.argb(0x44, 255, 255, 255))
        panel.background = panelBg
        panel.clipToOutline = true
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }
        toolboxContent = col
        panel.addView(col)
        val tools = listOf(
            Tool(28, "Homepage Settings", "Shortcuts, Discover & background") { showHomepageSettings() },
            Tool(27, "Theme", "Purple, Light & OLED Dark") { showThemeDialog() },
            Tool(21, "Reload", "Reload the current page") { dismissToolbox(); tabs.getOrNull(cur)?.reload() },
            Tool(10, "Ad Blocker", "AdGuard DNS: " + onOff(adblock)) { adblock = !adblock; tabs[cur].reload(); dismissToolbox() },
            Tool(11, "Incognito Mode", "Browse privately") { dismissToolbox(); newTab("home", true) },
            Tool(13, "Screenshot", "Capture screen") { dismissToolbox(); screenshot() },
            Tool(14, "Desktop Mode", "Desktop site: " + onOff(desktop)) { dismissToolbox(); toggleDesktop() },
            Tool(15, "Downloads", "Progress and saved files") { dismissToolbox(); showDownloadsPage() },
            Tool(16, "Share Page", "Share current page") { dismissToolbox(); sharePage() },
            Tool(6, "Search Engine", engines[engineIdx].first + " · choose provider") { dismissToolbox(); showSearchEngineSettings() },
            Tool(5, "Background Audio", if (backgroundAudioEnabled) "Enabled · keep audio playing in background" else "Disabled · tap to enable") { toggleBackgroundAudio() },
            Tool(26, "Install and create shortcut", "Add this website to your home screen") { dismissToolbox(); installAndCreateShortcut() },
            Tool(23, "History", "Websites and searches") { dismissToolbox(); showHistory(false) },
            Tool(24, "Clear History", "Delete browsing data") { dismissToolbox(); showClearDialog() },
            Tool(25, "Help & Feedback", "Help, bug reports & suggestions") { dismissToolbox(); showHelp() }
        )
        populateToolboxPage("Aether Browser", "Quick tools & settings", tools, false)
        val width = minOf(resources.displayMetrics.widthPixels - dp(28), dp(390))
        val height = minOf(resources.displayMetrics.heightPixels - tbH - dp(28), dp(660))
        // A transparent activity-window backdrop handles outside taps with the same close motion.
        overlay.removeAllViews()
        val backdrop = View(this)
        backdrop.setBackgroundColor(Color.TRANSPARENT)
        backdrop.setOnClickListener { dismissToolbox(true) }
        overlay.addView(backdrop, FrameLayout.LayoutParams(mp, mp))
        overlay.visibility = View.VISIBLE
        toolboxBackdrop = backdrop

        val popup = PopupWindow(panel, width, height, false)
        // Keep Back handling in the Activity; outside taps are handled by the backdrop above.
        popup.isOutsideTouchable = false
        popup.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(Color.TRANSPARENT))
        popup.elevation = dp(18).toFloat()
        popup.setOnDismissListener {
            toolboxPopup = null
            toolboxContent = null
            toolboxBackdrop = null
            overlay.removeAllViews()
            overlay.visibility = View.GONE
            if (Build.VERSION.SDK_INT >= 31) mainFrame?.setRenderEffect(null)
        }
        toolboxPopup = popup
        if (Build.VERSION.SDK_INT >= 31) mainFrame?.setRenderEffect(RenderEffect.createBlurEffect(dp(10).toFloat(), dp(10).toFloat(), Shader.TileMode.CLAMP))
        popup.showAsDropDown(menuBtn, -dp(8), dp(4), Gravity.END)
        panel.post {
            val pivot = overlayPivotFor(menuBtn, panel)
            panel.pivotX = pivot.first
            panel.pivotY = pivot.second
            panel.alpha = 0.28f
            panel.scaleX = 0.14f
            panel.scaleY = 0.14f
            panel.translationX = 0f
            panel.translationY = 0f
            runParallelOverlayAnimation(panel, true, true)
        }
    }

    private fun dismissToolbox(animate: Boolean = false) {
        val popup = toolboxPopup ?: return
        val panel = popup.contentView
        if (animate && popup.isShowing && panel != null) {
            val pivot = overlayPivotFor(menuBtn, panel)
            panel.pivotX = pivot.first
            panel.pivotY = pivot.second
            runParallelOverlayAnimation(panel, false, true) {
                if (toolboxPopup === popup) popup.dismiss()
            }
            return
        }
        popup.dismiss()
        toolboxPopup = null
        toolboxContent = null
        if (Build.VERSION.SDK_INT >= 31) mainFrame?.setRenderEffect(null)
    }

    private fun populateToolboxPage(title: String, subtitle: String, tools: List<Tool>, showBack: Boolean) {
        val col = toolboxContent ?: return
        col.removeAllViews()
        val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(2), dp(2), dp(2), dp(12)) }
        if (showBack) {
            val back = IconView(this, 0).apply { tint = cGray }
            back.setOnClickListener { showToolbox() }
            head.addView(back, lp(dp(40), dp(42)))
        } else {
            val logoId = resources.getIdentifier("logo", "drawable", packageName)
            if (logoId != 0) {
                val iv = ImageView(this).apply { setImageResource(logoId); scaleType = ImageView.ScaleType.CENTER_CROP }
                head.addView(iv, lp(dp(42), dp(42)))
            }
        }
        val titles = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), 0, 0, 0) }
        val n1 = TextView(this).apply { text = title; textSize = 18f; setTextColor(cText); typeface = Typeface.DEFAULT_BOLD }
        val sub = TextView(this).apply { text = subtitle; textSize = 12f; setTextColor(cGray) }
        titles.addView(n1); titles.addView(sub)
        head.addView(titles, lp(0, wc, 1f))
        val close = IconView(this, 7).apply { tint = cGray; setOnClickListener { dismissToolbox(true) } }
        head.addView(close, lp(dp(38), dp(40)))
        col.addView(head)
        for (tool in tools) {
            val row = tile(tool, true)
            val p = lp(mp, wc); p.setMargins(0, dp(4), 0, dp(4))
            col.addView(row, p)
        }
    }

    private fun showToolboxSubpage(title: String, subtitle: String, tools: List<Tool>) {
        populateToolboxPage(title, subtitle, tools, true)
        toolboxContent?.post { toolboxPopup?.contentView?.requestLayout() }
    }

    private fun tile(tool: Tool, keepOpen: Boolean = false): View {
        val card = LinearLayout(this); card.orientation = LinearLayout.HORIZONTAL
        card.gravity = Gravity.CENTER_VERTICAL
        card.setPadding(dp(12), dp(10), dp(10), dp(10))
        card.background = glass(18, 0x36, 0x20)
        val iconBg = FrameLayout(this)
        iconBg.background = glass(14, 0x40, 0x28)
        val ic = IconView(this, tool.kind); ic.tint = cAccent; ic.ratio = 0.58f; ic.isClickable = false
        iconBg.addView(ic, FrameLayout.LayoutParams(mp, mp))
        val texts = LinearLayout(this); texts.orientation = LinearLayout.VERTICAL
        texts.setPadding(dp(14), 0, 0, 0)
        val t1 = TextView(this); t1.text = tool.title; t1.textSize = 15.5f; t1.setTextColor(cText); t1.typeface = Typeface.DEFAULT
        val t2 = TextView(this); t2.text = tool.sub; t2.textSize = 11.5f; t2.setTextColor(cGray); t2.maxLines = 1; t2.ellipsize = TextUtils.TruncateAt.END
        texts.addView(t1); texts.addView(t2)
        val ch = IconView(this, 8); ch.tint = cGray; ch.ratio = 0.48f; ch.isClickable = false
        card.addView(iconBg, lp(dp(42), dp(42)))
        card.addView(texts, lp(0, wc, 1f))
        card.addView(ch, lp(dp(26), dp(36)))
        pressAnim(card)
        card.setOnClickListener { if (!keepOpen) dismissToolbox(); tool.action() }
        return card
    }

    private fun captureThumb(w: WebView) {
        if (w.width <= 0 || w.height <= 0) return
        try {
            val sc = 0.4f
            val bmp = Bitmap.createBitmap((w.width * sc).toInt(), (w.height * sc).toInt(), Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp); c.scale(sc, sc); w.draw(c)
            thumbs[w] = bmp
        } catch (e: Exception) {}
    }

    private fun showTabsPage() {
        tabs.getOrNull(cur)?.let { captureThumb(it) }
        val page = LinearLayout(this); page.orientation = LinearLayout.VERTICAL; page.background = bgGradient()

        val head = LinearLayout(this); head.orientation = LinearLayout.HORIZONTAL; head.gravity = Gravity.CENTER_VERTICAL
        head.setPadding(dp(18), dp(24), dp(10), dp(10))
        val title = TextView(this); title.text = "Tabs (" + tabs.size + ")"; title.textSize = 20f; title.setTextColor(cText)
        val add = IconView(this, 9); add.tint = cAccent; add.setOnClickListener { closeOverlay(); newTab("home") }
        val close = IconView(this, 7); close.setOnClickListener { closeOverlay() }
        head.addView(title, lp(0, wc, 1f)); head.addView(add, lp(dp(44), dp(44))); head.addView(close, lp(dp(44), dp(44)))

        val sv = ScrollView(this)
        val col = LinearLayout(this); col.orientation = LinearLayout.VERTICAL; col.setPadding(dp(10), dp(4), dp(10), dp(24))
        val cards = ArrayList<View>()
        for (pair in tabs.indices.toList().chunked(2)) {
            val row = LinearLayout(this); row.orientation = LinearLayout.HORIZONTAL
            for (i in pair) {
                val cv = tabCard(i); cards.add(cv); row.addView(cv, cellLp())
            }
            if (pair.size == 1) row.addView(View(this), cellLp())
            col.addView(row)
        }
        sv.addView(col)
        page.addView(head); page.addView(sv, lp(mp, 0, 1f))
        openOverlay(page)
        // Let the parent panel finish its anchored motion without child animations fighting it.
    }

    private fun tabCard(i: Int): View {
        val w = tabs[i]
        val card = LinearLayout(this); card.orientation = LinearLayout.VERTICAL; card.minimumHeight = dp(210); card.setPadding(dp(9), dp(9), dp(9), dp(9))
        val bg = glass(18)
        if (i == cur) bg.setStroke(dp(2), cAccent)
        card.background = bg

        val raw = w.title; val host = hostOf(w.url)
        var name = if (shown(w.url).isEmpty()) "Home" else if (!raw.isNullOrBlank()) raw else (host ?: "Tab")
        if (incog.contains(w)) name = "Incognito: " + name

        val head = LinearLayout(this); head.orientation = LinearLayout.HORIZONTAL; head.gravity = Gravity.CENTER_VERTICAL
        val tv = TextView(this); tv.text = name; tv.textSize = 12f; tv.setTextColor(cText); tv.maxLines = 1; tv.ellipsize = TextUtils.TruncateAt.END; tv.setPadding(dp(4), 0, 0, 0)
        val x = IconView(this, 7); x.ratio = 0.5f
        x.setOnClickListener {
            closeTabAt(i)
            closeOverlay()
            handler.postDelayed({
                if (!isFinishing && overlay.visibility != View.VISIBLE) showTabsPage()
            }, 230L)
        }
        head.addView(tv, lp(0, wc, 1f)); head.addView(x, lp(dp(32), dp(32)))

        val iv = ImageView(this); iv.scaleType = ImageView.ScaleType.CENTER_CROP; iv.setBackgroundColor(cBg)
        val th = thumbs[w]
        if (th != null) iv.setImageBitmap(th)

        card.addView(head); card.addView(iv, lp(mp, dp(170)))
        pressAnim(card)
        card.setOnClickListener { closeOverlay(); switchTo(i) }
        card.alpha = 0.96f
        return card
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun newTab(url: String, incognito: Boolean = false) {
        val w = WebView(this)
        w.setBackgroundColor(cBg)
        val s = w.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = true
        s.builtInZoomControls = true
        s.displayZoomControls = false
        s.loadWithOverviewMode = true
        s.useWideViewPort = true
        s.mediaPlaybackRequiresUserGesture = false
        if (desktop) s.userAgentString = desktopUa
        if (incognito) {
            incog.add(w)
            s.cacheMode = WebSettings.LOAD_NO_CACHE
            s.saveFormData = false
        }

        w.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val u = request.url.toString()
                if (u.startsWith("aether://")) { handleAether(u); return true }
                if (request.isForMainFrame && prefBool("https_only", false) && request.url.scheme == "http") {
                    view.loadUrl(request.url.buildUpon().scheme("https").build().toString())
                    return true
                }
                return false
            }

            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                if ((adblock || prefBool("tracker_blocking", true)) && !request.isForMainFrame) {
                    val sch = request.url.scheme
                    val host = request.url.host ?: ""
                    val isIp = host.all { it.isDigit() || it == '.' || it == ':' }
                    if ((sch == "http" || sch == "https") && host.isNotEmpty() && host != "aether.local" && !isIp) {
                        val trackers = listOf("facebook.net", "connect.facebook.net", "googletagmanager.com", "hotjar.com", "mixpanel.com", "segment.io", "scorecardresearch.com", "quantserve.com", "clarity.ms")
                        if ((adblock && blocked.any { host == it || host.endsWith(".$it") }) || (prefBool("tracker_blocking", true) && trackers.any { host == it || host.endsWith(".$it") }) || (adblock && dohBlocked(host))) {
                            return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
                        }
                    }
                }
                return null
            }

            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                if (view === tabs.getOrNull(cur)) {
                    mediaPlaying = false
                    urlBar.text = display(url)
                    updateToolbar(url)
                    showToolbar()
                }
            }

            override fun onPageFinished(view: WebView, url: String) {
                inject(view, url)
                installPrivacyGuards(view)
                installMediaMonitor(view)
                if (url.startsWith(homeUrl)) {
                    view.evaluateJavascript("window.vxSetTheme&&window.vxSetTheme(" + JSONObject.quote(themeMode) + ");window.vxSetDiscover&&window.vxSetDiscover(" + prefs.getBoolean("discover_enabled", true) + ")", null)
                    val f = forceFeed; forceFeed = false; loadFeed(f)
                } else if (!incog.contains(view) && shown(url).isNotEmpty() && (url.startsWith("http://") || url.startsWith("https://"))) {
                    val ttl = view.title
                    addWebHistory(if (!ttl.isNullOrBlank()) ttl else (hostOf(url) ?: url), url)
                }
                if (view === tabs.getOrNull(cur)) {
                    updateToolbar(url)
                    if (!url.startsWith(homeUrl)) pull.finish()
                }
            }
        }

        w.addJavascriptInterface(object {
            @JavascriptInterface fun onMediaState(playing: Boolean, title: String?, hasVideo: Boolean) {
                runOnUiThread {
                    // Ignore callbacks from background tabs; they must not trigger PiP.
                    if (w === tabs.getOrNull(cur)) onWebMediaState(playing, title, hasVideo)
                }
            }
        }, "AetherMedia")
        w.addJavascriptInterface(object {
            @JavascriptInterface fun onVideoFound(url: String?) { runOnUiThread { if (w === tabs.getOrNull(cur)) { detectedVideoUrl = url; refreshVideoQuickButton() } } }
            @JavascriptInterface fun saveFrame(data: String?) { runOnUiThread { saveVideoFrame(data) } }
            @JavascriptInterface fun onQueueFound(json: String?) { runOnUiThread { try { mediaQueue.clear(); val a = JSONArray(json ?: "[]"); for (i in 0 until a.length()) mediaQueue.add(a.getString(i)) } catch (_: Exception) {} } }
        }, "AetherVideo")

        w.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                if (view !== tabs.getOrNull(cur)) return
                progress.progress = newProgress
                progress.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
            }

            override fun onPermissionRequest(request: PermissionRequest) { runOnUiThread { handleWebPermission(request) } }
            override fun onGeolocationPermissionsShowPrompt(origin: String, callback: GeolocationPermissions.Callback) { handleGeo(origin, callback) }

            override fun onCreateWindow(view: WebView, isDialog: Boolean, isUserGesture: Boolean, resultMsg: android.os.Message): Boolean {
                if (!prefBool("external_links_new_tab", true) || !isUserGesture) return false
                val temp = WebView(this@MainActivity)
                temp.webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(v: WebView, request: WebResourceRequest): Boolean {
                        val target = request.url.toString()
                        if (target.startsWith("http://") || target.startsWith("https://")) newTab(target)
                        v.stopLoading()
                        v.destroy()
                        return true
                    }
                }
                val transport = resultMsg.obj as WebView.WebViewTransport
                transport.webView = temp
                resultMsg.sendToTarget()
                return true
            }

            override fun onShowFileChooser(webView: WebView, filePathCallback: ValueCallback<Array<Uri>>, fileChooserParams: WebChromeClient.FileChooserParams): Boolean {
                fileCallback?.onReceiveValue(null)
                fileCallback = filePathCallback
                return try {
                    startActivityForResult(fileChooserParams.createIntent(), 78); true
                } catch (e: Exception) {
                    fileCallback = null; toast("File picker not available"); false
                }
            }

            override fun onShowCustomView(view: View?, callback: WebChromeClient.CustomViewCallback?) {
                if (view == null || callback == null) return
                enterFullscreen(view, callback)
            }

            override fun onHideCustomView() {
                exitFullscreen()
            }
        }

        w.setDownloadListener { dlUrl, userAgent, contentDisposition, mime, _ ->
            startDownload(dlUrl, userAgent, contentDisposition, mime)
        }
        w.setOnLongClickListener {
            val hit = w.hitTestResult
            val imageUrl = hit.extra
            if ((hit.type == WebView.HitTestResult.IMAGE_TYPE || hit.type == WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE) && !imageUrl.isNullOrBlank()) {
                startDownload(imageUrl, w.settings.userAgentString, null, "image/*")
                true
            } else false
        }
        applyPrivacySettings(w)

        // Keep the address/navigation bar fixed. Moving it while WebView scrolls
        // changes the touch coordinate space and caused visible wobble on some devices.
        w.setOnScrollChangeListener { _, _, _, _, _ -> }

        tabs.add(w)
        switchTo(tabs.size - 1)
        if (url == "home") showHome(w) else w.loadUrl(normalize(url))
    }

    private fun installMediaMonitor(web: WebView) {
        val script = """(function(){
          if(window.__aetherMediaMonitor)return; window.__aetherMediaMonitor=true;
          const collect=root=>{let found=[...root.querySelectorAll('video,audio')];root.querySelectorAll('*').forEach(el=>{if(el.shadowRoot)found=found.concat(collect(el.shadowRoot))});return found};
          const report=()=>{try{const all=collect(document);const active=all.filter(m=>!m.paused&&!m.ended);const video=active.some(m=>m.tagName==='VIDEO');if(window.AetherMedia)AetherMedia.onMediaState(active.length>0,document.title||location.hostname,video)}catch(e){}};
          const bind=m=>{if(m.__aetherBound)return;m.__aetherBound=true;['play','playing','pause','ended','emptied','loadedmetadata'].forEach(e=>m.addEventListener(e,report,true));};
          const videoScan=()=>{try{const vs=collect(document).filter(m=>m.tagName==='VIDEO');const urls=[...new Set(vs.map(v=>v.currentSrc||v.src||'').filter(u=>/^https?:/.test(u)))];if(window.AetherVideo){if(urls.length)AetherVideo.onVideoFound(urls[0]);AetherVideo.onQueueFound(JSON.stringify(urls));}}catch(e){}};
          const scan=()=>{collect(document).forEach(bind);report();if(true)videoScan()};
          new MutationObserver(scan).observe(document.documentElement,{childList:true,subtree:true});document.addEventListener('visibilitychange',report,true);scan();setInterval(scan,1200);
        })();""";
        web.evaluateJavascript(script, null)
    }

    override fun onDestroy() {
        if (prefBool("auto_clear_history", false)) { webHist.clear(); searchHist.clear(); saveWebHist(); saveSearchHist() }
        if (prefBool("auto_clear_history", false)) { webHist.clear(); searchHist.clear(); saveWebHist(); saveSearchHist() }
        if (mediaReceiverRegistered) {
            try { unregisterReceiver(mediaControlReceiver) } catch (_: Exception) { }
            mediaReceiverRegistered = false
        }
        super.onDestroy()
    }

    private fun switchTo(i: Int) {
        tabs.getOrNull(cur)?.let { captureThumb(it) }
        container.removeAllViews()
        cur = i
        container.addView(tabs[i], FrameLayout.LayoutParams(mp, mp))
        if (prefBool("tab_animation", true)) animateIn(container)
        refreshVideoQuickButton()
        urlBar.text = display(tabs[i].url)
        tabsBtn.count = tabs.size
        tabsBtn.invalidate()
        updateToolbar(tabs[i].url)
        showToolbar()
    }

    private fun wipeIfIncognito(w: WebView) {
        if (incog.remove(w)) {
            w.clearCache(true); w.clearHistory(); w.clearFormData()
        }
    }

    private fun closeTabAt(i: Int) {
        if (tabs.size == 1) {
            val old = tabs[0]
            container.removeAllViews()
            tabs.clear()
            wipeIfIncognito(old); thumbs.remove(old); old.destroy()
            cur = -1; newTab("home")
            return
        }
        val wasCur = (i == cur)
        val w = tabs[i]
        if (wasCur) container.removeAllViews()
        tabs.removeAt(i)
        wipeIfIncognito(w); thumbs.remove(w); w.destroy()
        if (wasCur) {
            switchTo(minOf(i, tabs.size - 1))
        } else {
            if (i < cur) cur--
            tabsBtn.count = tabs.size
            tabsBtn.invalidate()
        }
    }
}