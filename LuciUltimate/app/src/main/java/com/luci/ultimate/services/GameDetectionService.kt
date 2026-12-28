package com.luci.ultimate.services

import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import android.util.Log
import com.luci.ultimate.managers.ThemeManager

/**
 * Service to detect when games are launched
 * Can auto-start audio equalizer or floating overlay when game starts
 */
class GameDetectionService : Service() {

    private var gameDetectionReceiver: BroadcastReceiver? = null
    private lateinit var themeManager: ThemeManager

    companion object {
        private const val TAG = "GameDetectionService"

        // Supported games package names
        private val SUPPORTED_GAMES = setOf(
            "com.pubg.imobile",        // BGMI
            "com.pubg.krmobile",       // PUBG KR
            "com.garena.game.codm",    // COD Mobile
            "com.mobile.legends",      // Mobile Legends
            "com.epicgames.fortnite"   // Fortnite
        )
    }

    override fun onCreate() {
        super.onCreate()
        themeManager = ThemeManager(this)
        setupGameDetection()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "Game detection service started")
        return START_STICKY
    }

    private fun setupGameDetection() {
        gameDetectionReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                when (intent.action) {
                    Intent.ACTION_PACKAGE_ADDED,
                    Intent.ACTION_PACKAGE_CHANGED -> {
                        // Game installed or updated
                        val packageName = intent.data?.schemeSpecificPart
                        if (packageName in SUPPORTED_GAMES) {
                            Log.d(TAG, "Supported game detected: $packageName")
                            onGameDetected(packageName)
                        }
                    }
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }

        registerReceiver(gameDetectionReceiver, filter)
    }

    private fun onGameDetected(packageName: String?) {
        Log.d(TAG, "Game detected: $packageName")

        // Here you can:
        // 1. Auto-start audio equalizer
        // 2. Show floating overlay
        // 3. Apply game-specific profile
        // 4. Send notification

        // Example: Start audio service
        packageName?.let {
            val prefs = getSharedPreferences("luci_prefs", Context.MODE_PRIVATE)
            val autoStartEq = prefs.getBoolean("auto_start_eq", false)

            if (autoStartEq) {
                val audioIntent = Intent(this, AudioBoostService::class.java)
                startForegroundService(audioIntent)
                Log.d(TAG, "Audio service auto-started for game: $packageName")
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        gameDetectionReceiver?.let {
            unregisterReceiver(it)
        }
        Log.d(TAG, "Game detection service stopped")
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
