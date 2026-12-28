package com.luci.ultimate.services

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.PixelFormat
import android.media.AudioManager
import android.media.audiofx.*
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import com.luci.ultimate.R

class AudioBoostService : Service() {

    private var audioEffect: AudioEffect? = null
    private var floatingBubble: LinearLayout? = null
    private var windowManager: WindowManager? = null
    private lateinit var prefs: SharedPreferences

    companion object {
        private val FREQUENCY_BANDS = floatArrayOf(200f, 800f, 2500f, 6000f, 20000f)
        const val NOTIFICATION_CHANNEL_ID = "luci_audio"
        const val NOTIFICATION_ID = 1001

        // EQ band names
        val BAND_NAMES = arrayOf(
            "Volume", "Boost",
            "Car / Engine", "Gun / Blast",
            "Chat / Voice", "Footstep",
            "Game Background"
        )

        // Default footstep preset values
        val FOOTSTEP_PRESET = intArrayOf(6, 8, 12, 18, 14)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        prefs = getSharedPreferences("luci_prefs", Context.MODE_PRIVATE)

        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())

        applyAudioEffects()
        showFloatingBubble()

        return START_STICKY
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            "Luci Audio Service",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Audio equalizer and boost service"
            setShowBadge(false)
        }

        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }

    private fun createNotification(): Notification {
        return Notification.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setContentTitle("Luci Ultimate")
            .setContentText("Audio equalizer is active")
            .build()
    }

    private fun applyAudioEffects() {
        val eqValues = FloatArray(5) { band ->
            prefs.getInt("eq$band", FOOTSTEP_PRESET[band]) - 12f
        }

        // Release any existing effect
        audioEffect?.release()
        audioEffect = null

        var statusMessage: String

        try {
            // Try DynamicsProcessing first (Android 9+)
            val config = DynamicsProcessing.Config.Builder(
                DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                2, // channels
                true, // preEqInUse
                5, // bandCount
                false, // mbcInUse
                0, // mbcBandCount
                false, // postEqInUse
                0, // postEqBandCount
                true // limiterInUse
            ).build()

            val dynamics = DynamicsProcessing(0, 0, config)
            audioEffect = dynamics

            // Setup equalizer
            val eq = DynamicsProcessing.Eq(true, true, 5)
            for (band in 0 until 5) {
                eq.setBand(
                    band,
                    DynamicsProcessing.EqBand(
                        true,
                        FREQUENCY_BANDS[band],
                        eqValues[band]
                    )
                )
            }
            dynamics.setPreEqAllChannelsTo(eq)

            // Setup limiter for boost
            val boostValue = prefs.getInt("boost", 0) * 0.8f
            val limiter = DynamicsProcessing.Limiter(
                true, // enabled
                true, // linkGroup
                0, // attackTime
                1f, // releaseTime
                80f, // ratio
                8f, // threshold
                -18f, // postGain
                boostValue // boost
            )
            dynamics.setLimiterAllChannelsTo(limiter)

            dynamics.enabled = true
            statusMessage = if (dynamics.enabled) {
                "Equalizer active (DynamicsProcessing)"
            } else {
                "Equalizer failed to activate"
            }

        } catch (e: Exception) {
            // Fallback to standard Equalizer
            audioEffect?.release()
            audioEffect = null

            try {
                val equalizer = Equalizer(0, 0)
                audioEffect = equalizer

                val range = equalizer.bandLevelRange
                for (band in 0 until equalizer.numberOfBands.toInt()) {
                    val centerFreq = equalizer.getCenterFreq(band.toShort()) / 1000
                    var eqBandIndex = 0

                    while (eqBandIndex < 4 && centerFreq > FREQUENCY_BANDS[eqBandIndex]) {
                        eqBandIndex++
                    }

                    val level = (eqValues[eqBandIndex] * 100).toInt().toShort()
                    val clampedLevel = level.coerceIn(range[0], range[1])
                    equalizer.setBandLevel(band.toShort(), clampedLevel)
                }

                equalizer.enabled = true
                statusMessage = if (equalizer.enabled) {
                    "Equalizer active (Standard, boost unavailable)"
                } else {
                    "Equalizer failed to activate"
                }

            } catch (e2: Exception) {
                statusMessage = "Device does not support audio effects"
            }
        }

        prefs.edit().putString("eq_status", statusMessage).apply()
    }

    private fun showFloatingBubble() {
        if (floatingBubble != null || !Settings.canDrawOverlays(this)) return

        windowManager = getSystemService(WindowManager::class.java)

        val layoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 200
        }

        floatingBubble = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            val buttonText = TextView(this@AudioBoostService).apply {
                text = "EQ"
                textSize = 18f
                setTextColor(0xFFFFFFFF.toInt())
                setBackgroundColor(0xEE8B5CFF.toInt())
                setPadding(40, 26, 40, 26)

                setOnClickListener {
                    togglePanel()
                }

                setOnTouchListener(createDragTouchListener(layoutParams))
            }

            addView(buttonText)
        }

        windowManager?.addView(floatingBubble, layoutParams)
    }

    private fun togglePanel() {
        floatingBubble?.let { bubble ->
            if (bubble.childCount > 1) {
                bubble.removeViewAt(1)
            } else {
                val panel = createEqPanel()
                bubble.addView(panel)
            }
        }
    }

    private fun createEqPanel(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xEE151022.toInt())
            setPadding(20, 16, 20, 16)

            val audioManager = getSystemService(AudioManager::class.java)

            for (i in 0 until BAND_NAMES.size) {
                val row = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }

                val label = TextView(context).apply {
                    text = BAND_NAMES[i]
                    textSize = 13f
                    setTextColor(0xFFFFFFFF.toInt())
                    width = (115 * resources.displayMetrics.density).toInt()
                }
                row.addView(label)

                val seekBar = SeekBar(context).apply {
                    max = when (i) {
                        0 -> audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                        1 -> 10
                        else -> 24
                    }

                    progress = when (i) {
                        0 -> audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                        1 -> prefs.getInt("boost", 0)
                        else -> prefs.getInt("eq${i - 2}", FOOTSTEP_PRESET[i - 2])
                    }

                    layoutParams = LinearLayout.LayoutParams(
                        (190 * resources.displayMetrics.density).toInt(),
                        (40 * resources.displayMetrics.density).toInt()
                    )

                    setOnSeekBarChangeListener(createSeekBarListener(i, audioManager))
                }
                row.addView(seekBar)

                addView(row)
            }
        }
    }

    private fun createSeekBarListener(
        bandIndex: Int,
        audioManager: AudioManager
    ): SeekBar.OnSeekBarChangeListener {
        return object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser && bandIndex == 0) {
                    audioManager.setStreamVolume(
                        AudioManager.STREAM_MUSIC,
                        progress,
                        AudioManager.FLAG_SHOW_UI
                    )
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {}

            override fun onStopTrackingTouch(seekBar: SeekBar) {
                if (bandIndex == 0) return

                val key = if (bandIndex == 1) "boost" else "eq${bandIndex - 2}"
                prefs.edit().putInt(key, seekBar.progress).apply()
                applyAudioEffects()
            }
        }
    }

    private fun createDragTouchListener(
        layoutParams: WindowManager.LayoutParams
    ): View.OnTouchListener {
        return object : View.OnTouchListener {
            private var startX = 0f
            private var startY = 0f
            private var initialX = 0
            private var initialY = 0
            private var moved = false
            private var deleteZone: TextView? = null

            override fun onTouch(view: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = event.rawX
                        startY = event.rawY
                        initialX = layoutParams.x
                        initialY = layoutParams.y
                        moved = false

                        view.postDelayed({
                            showDeleteZone()
                            moved = true
                        }, 600)

                        return true
                    }

                    MotionEvent.ACTION_MOVE -> {
                        val dx = event.rawX - startX
                        val dy = event.rawY - startY

                        if (Math.abs(dx) + Math.abs(dy) > 25) {
                            moved = true
                        }

                        if (moved) {
                            layoutParams.x = (initialX + dx).toInt()
                            layoutParams.y = (initialY + dy).toInt()
                            windowManager?.updateViewLayout(floatingBubble, layoutParams)
                        }

                        return true
                    }

                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        deleteZone?.let { zone ->
                            val screenHeight = resources.displayMetrics.heightPixels
                            val shouldDelete = event.rawY > screenHeight * 0.75f

                            windowManager?.removeView(zone)
                            deleteZone = null

                            if (shouldDelete) {
                                removeFloatingBubble()
                            }
                        }

                        if (!moved && event.action == MotionEvent.ACTION_UP) {
                            view.performClick()
                        }

                        return true
                    }
                }
                return false
            }

            private fun showDeleteZone() {
                val deleteText = TextView(this@AudioBoostService).apply {
                    text = "🗑️ Drop here to remove"
                    textSize = 18f
                    setTextColor(0xFFFFFFFF.toInt())
                    setBackgroundColor(0xEED32F2F.toInt())
                    setPadding(40, 26, 40, 26)
                }

                val params = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                }

                deleteZone = deleteText
                windowManager?.addView(deleteText, params)
            }
        }
    }

    private fun removeFloatingBubble() {
        floatingBubble?.let {
            windowManager?.removeView(it)
            floatingBubble = null
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        audioEffect?.release()
        removeFloatingBubble()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
