package com.ios27.liquidglass.launcher.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import com.ios27.liquidglass.launcher.MainActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FloatingIslandService : Service() {

    private var windowManager: WindowManager? = null
    private var rootView: LinearLayout? = null
    private var statusLabel: TextView? = null
    private var expandedRow: LinearLayout? = null
    private var isExpanded = false
    private val handler = Handler(Looper.getMainLooper())

    private val ticker = object : Runnable {
        override fun run() {
            updatePillText()
            handler.postDelayed(this, 5000L)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        startForegroundNotification()
        attachFloatingPill()
        handler.post(ticker)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(ticker)
        rootView?.let { runCatching { windowManager?.removeView(it) } }
        rootView = null
    }

    private fun dp(value: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        resources.displayMetrics
    ).toInt()

    private fun startForegroundNotification() {
        val channelId = "ios27_floating_island"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "iOS 27 Dynamic Island",
                NotificationManager.IMPORTANCE_MIN
            )
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        val notif = builder
            .setContentTitle("الجزيرة التفاعلية iOS 27")
            .setContentText("الجزيرة نشطة فوق التطبيقات")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
        startForeground(2701, notif)
    }

    private fun attachFloatingPill() {
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val bg = GradientDrawable().apply {
            setColor(Color.parseColor("#EE080A10"))
            cornerRadius = dp(24).toFloat()
            setStroke(dp(1), Color.parseColor("#6638BDF8"))
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = bg
            setPadding(dp(14), dp(6), dp(14), dp(6))
        }

        val label = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 12f
            gravity = Gravity.CENTER
            text = "iOS 27 • 100%"
        }
        statusLabel = label
        container.addView(label)

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            visibility = View.GONE
            setPadding(0, dp(6), 0, dp(2))
        }

        fun makeAction(text: String, onClick: () -> Unit): TextView {
            return TextView(this).apply {
                this.text = text
                setTextColor(Color.parseColor("#7DD3FC"))
                textSize = 12f
                setPadding(dp(10), dp(4), dp(10), dp(4))
                setOnClickListener { onClick() }
            }
        }

        controls.addView(makeAction("⏮") { dispatchMedia(KeyEvent.KEYCODE_MEDIA_PREVIOUS) })
        controls.addView(makeAction("⏯") { dispatchMedia(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) })
        controls.addView(makeAction("⏭") { dispatchMedia(KeyEvent.KEYCODE_MEDIA_NEXT) })
        controls.addView(makeAction("الرئيسية") {
            val i = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(i)
            toggleExpanded()
        })

        expandedRow = controls
        container.addView(controls)

        container.setOnClickListener { toggleExpanded() }

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = dp(8)
        }

        rootView = container
        runCatching { windowManager?.addView(container, params) }
        updatePillText()
    }

    private fun toggleExpanded() {
        isExpanded = !isExpanded
        expandedRow?.visibility = if (isExpanded) View.VISIBLE else View.GONE
    }

    private fun dispatchMedia(code: Int) {
        val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
    }

    private fun updatePillText() {
        val bm = getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val pct = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val time = SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Date())
        val count = NotificationStore.notifications.value.size
        val badge = if (count > 0) " • 🔔$count" else ""
        statusLabel?.text = "$time  •  🔋$pct%$badge"
    }
}
