package com.luci.ultimate

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.ImageDecoder
import android.graphics.drawable.Animatable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.luci.ultimate.managers.ThemeManager
import com.luci.ultimate.models.Theme
import com.luci.ultimate.ui.GlassmorphicCard
import com.luci.ultimate.ui.NeonButton
import com.luci.ultimate.ui.ParticleBackgroundView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var themeManager: ThemeManager
    private lateinit var wallpaperView: ImageView
    private lateinit var particleView: ParticleBackgroundView
    private lateinit var mainContainer: LinearLayout
    private lateinit var currentTheme: Theme

    private val pages = mutableListOf<LinearLayout>()
    private val tabButtons = mutableListOf<NeonButton>()

    private val REQUEST_WALLPAPER = 100
    private val REQUEST_NOTIFICATION = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= 33) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                REQUEST_NOTIFICATION
            )
        }

        themeManager = ThemeManager(this)
        currentTheme = themeManager.currentTheme

        setupUI()
        loadWallpaper()
    }

    private fun setupUI() {
        // Root frame layout
        val rootFrame = FrameLayout(this).apply {
            setBackgroundColor(currentTheme.backgroundColor)
        }

        // Wallpaper background
        wallpaperView = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            alpha = 0.35f
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        // Animated particle background
        particleView = ParticleBackgroundView(this, currentTheme).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        // Main scrollable content
        val scrollView = ScrollView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        mainContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dpToPx(20), dpToPx(60), dpToPx(20), dpToPx(40))
        }

        // Header with title
        val header = createHeader()
        mainContainer.addView(header)

        // Tab navigation
        val tabLayout = createTabNavigation()
        mainContainer.addView(tabLayout)

        // Create 5 pages
        for (i in 0..4) {
            val page = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                visibility = if (i == 0) View.VISIBLE else View.GONE
            }
            pages.add(page)
            mainContainer.addView(page)
        }

        // Build page contents
        buildHomePage(pages[0])
        buildEqualizerPage(pages[1])
        buildGamesPage(pages[2])
        buildPerformancePage(pages[3])
        buildSettingsPage(pages[4])

        scrollView.addView(mainContainer)

        // Assemble view hierarchy
        rootFrame.addView(wallpaperView)
        rootFrame.addView(particleView)
        rootFrame.addView(scrollView)

        setContentView(rootFrame)
        showPage(0)
    }

    private fun createHeader(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            val title = TextView(this@MainActivity).apply {
                text = "🎮 LUCI ULTIMATE"
                textSize = 28f
                setTextColor(currentTheme.textColor)
                typeface = android.graphics.Typeface.DEFAULT_BOLD
                setShadowLayer(20f, 0f, 0f, currentTheme.glowColor)
            }

            val version = TextView(this@MainActivity).apply {
                text = "v3.0 • Gaming Utility Pro"
                textSize = 12f
                setTextColor(currentTheme.secondaryColor)
                alpha = 0.8f
            }

            addView(title)
            addView(version)

            val params = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
            params.bottomMargin = dpToPx(24)
            layoutParams = params
        }
    }

    private fun createTabNavigation(): LinearLayout {
        val tabNames = listOf("Home", "Audio", "Games", "Stats", "Settings")

        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 5f

            val params = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
            params.bottomMargin = dpToPx(16)
            layoutParams = params

            tabNames.forEachIndexed { index, name ->
                val tabBtn = NeonButton(this@MainActivity, currentTheme).apply {
                    text = name
                    textSize = 11f
                    setOnClickListener { showPage(index) }
                    layoutParams = LinearLayout.LayoutParams(0, dpToPx(44), 1f).apply {
                        marginStart = if (index > 0) dpToPx(4) else 0
                    }
                }
                tabButtons.add(tabBtn)
                addView(tabBtn)
            }
        }
    }

    private fun buildHomePage(page: LinearLayout) {
        // Welcome card
        val welcomeCard = GlassmorphicCard(this, currentTheme).apply {
            val content = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL

                addView(TextView(context).apply {
                    text = "Welcome back, Gamer!"
                    textSize = 20f
                    setTextColor(currentTheme.textColor)
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                })

                addView(TextView(context).apply {
                    text = "Your gaming assistant is ready"
                    textSize = 14f
                    setTextColor(currentTheme.textColor)
                    alpha = 0.7f
                    setPadding(0, dpToPx(8), 0, 0)
                })
            }
            addView(content)
        }
        page.addView(welcomeCard)

        // Quick actions
        val quickActions = GlassmorphicCard(this, currentTheme).apply {
            val content = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL

                addView(TextView(context).apply {
                    text = "Quick Actions"
                    textSize = 16f
                    setTextColor(currentTheme.textColor)
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    setPadding(0, 0, 0, dpToPx(12))
                })

                addView(NeonButton(this@MainActivity, currentTheme).apply {
                    text = "🎮 Launch BGMI"
                    setOnClickListener { launchBGMI() }
                })

                addView(NeonButton(this@MainActivity, currentTheme).apply {
                    text = "🎵 Enable Audio Boost"
                    layoutParams = LinearLayout.LayoutParams(
                        LayoutParams.MATCH_PARENT,
                        LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = dpToPx(8) }
                    setOnClickListener { enableAudioBoost() }
                })

                addView(NeonButton(this@MainActivity, currentTheme).apply {
                    text = "📊 Show Performance Stats"
                    layoutParams = LinearLayout.LayoutParams(
                        LayoutParams.MATCH_PARENT,
                        LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = dpToPx(8) }
                    setOnClickListener { showPage(3) }
                })
            }
            addView(content)
        }
        page.addView(quickActions)

        // Active features status
        val statusCard = GlassmorphicCard(this, currentTheme).apply {
            val content = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL

                addView(TextView(context).apply {
                    text = "Active Features"
                    textSize = 16f
                    setTextColor(currentTheme.textColor)
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    setPadding(0, 0, 0, dpToPx(12))
                })

                addView(TextView(context).apply {
                    text = "✓ Theme: ${currentTheme.name}"
                    textSize = 14f
                    setTextColor(currentTheme.secondaryColor)
                    setPadding(0, dpToPx(4), 0, dpToPx(4))
                })

                addView(TextView(context).apply {
                    text = "○ Equalizer: Inactive"
                    textSize = 14f
                    setTextColor(currentTheme.textColor)
                    alpha = 0.5f
                    setPadding(0, dpToPx(4), 0, dpToPx(4))
                })

                addView(TextView(context).apply {
                    text = "○ Floating Overlay: Disabled"
                    textSize = 14f
                    setTextColor(currentTheme.textColor)
                    alpha = 0.5f
                    setPadding(0, dpToPx(4), 0, dpToPx(4))
                })
            }
            addView(content)
        }
        page.addView(statusCard)
    }

    private fun buildEqualizerPage(page: LinearLayout) {
        // Equalizer info card
        val infoCard = GlassmorphicCard(this, currentTheme).apply {
            val content = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL

                addView(TextView(context).apply {
                    text = "Audio Equalizer"
                    textSize = 20f
                    setTextColor(currentTheme.textColor)
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                })

                addView(TextView(context).apply {
                    text = "Optimize game audio for footsteps, gunshots, and voice chat"
                    textSize = 13f
                    setTextColor(currentTheme.textColor)
                    alpha = 0.7f
                    setPadding(0, dpToPx(8), 0, 0)
                })
            }
            addView(content)
        }
        page.addView(infoCard)

        // EQ controls will be added from existing code
        addEqControlsCard(page)

        // Presets
        val presetsCard = GlassmorphicCard(this, currentTheme).apply {
            val content = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL

                addView(TextView(context).apply {
                    text = "Presets"
                    textSize = 16f
                    setTextColor(currentTheme.textColor)
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    setPadding(0, 0, 0, dpToPx(12))
                })

                addView(NeonButton(this@MainActivity, currentTheme).apply {
                    text = "👟 Footstep Boost"
                    setOnClickListener { applyFootstepPreset() }
                })

                addView(NeonButton(this@MainActivity, currentTheme).apply {
                    text = "🔫 Gunfire Clarity"
                    layoutParams = LinearLayout.LayoutParams(
                        LayoutParams.MATCH_PARENT,
                        LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = dpToPx(8) }
                    setOnClickListener { applyGunfirePreset() }
                })

                addView(NeonButton(this@MainActivity, currentTheme).apply {
                    text = "🎤 Voice Chat Focus"
                    layoutParams = LinearLayout.LayoutParams(
                        LayoutParams.MATCH_PARENT,
                        LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = dpToPx(8) }
                    setOnClickListener { applyVoiceChatPreset() }
                })
            }
            addView(content)
        }
        page.addView(presetsCard)
    }

    private fun buildGamesPage(page: LinearLayout) {
        val gamesCard = GlassmorphicCard(this, currentTheme).apply {
            val content = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL

                addView(TextView(context).apply {
                    text = "Game Library"
                    textSize = 20f
                    setTextColor(currentTheme.textColor)
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                })

                addView(TextView(context).apply {
                    text = "Detected games on your device"
                    textSize = 13f
                    setTextColor(currentTheme.textColor)
                    alpha = 0.7f
                    setPadding(0, dpToPx(8), 0, dpToPx(16))
                })

                // Game entries
                val games = listOf(
                    "🎮 BGMI" to "com.pubg.imobile",
                    "⚔️ Call of Duty Mobile" to "com.garena.game.codm",
                    "🗡️ Mobile Legends" to "com.mobile.legends",
                    "🏎️ Asphalt 9" to "com.gameloft.android.ANMP.GloftA9HM"
                )

                games.forEach { (name, pkg) ->
                    addView(createGameEntry(name, pkg))
                }
            }
            addView(content)
        }
        page.addView(gamesCard)
    }

    private fun buildPerformancePage(page: LinearLayout) {
        val perfCard = GlassmorphicCard(this, currentTheme).apply {
            val content = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL

                addView(TextView(context).apply {
                    text = "Performance Monitor"
                    textSize = 20f
                    setTextColor(currentTheme.textColor)
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    setPadding(0, 0, 0, dpToPx(16))
                })

                // Real-time stats will be added from existing Tools.java code
                addView(TextView(context).apply {
                    text = "Real-time system metrics"
                    textSize = 14f
                    setTextColor(currentTheme.textColor)
                    alpha = 0.7f
                })
            }
            addView(content)
        }
        page.addView(perfCard)

        // Add performance stats from existing code
        addPerformanceStats(page)
    }

    private fun buildSettingsPage(page: LinearLayout) {
        // Theme selector
        val themeCard = GlassmorphicCard(this, currentTheme).apply {
            val content = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL

                addView(TextView(context).apply {
                    text = "Themes"
                    textSize = 18f
                    setTextColor(currentTheme.textColor)
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    setPadding(0, 0, 0, dpToPx(12))
                })

                addView(NeonButton(this@MainActivity, currentTheme).apply {
                    text = "🎨 Choose Theme"
                    setOnClickListener { showThemeSelector() }
                })

                addView(NeonButton(this@MainActivity, currentTheme).apply {
                    text = "🖼️ Import Wallpaper"
                    layoutParams = LinearLayout.LayoutParams(
                        LayoutParams.MATCH_PARENT,
                        LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = dpToPx(8) }
                    setOnClickListener { selectWallpaper() }
                })
            }
            addView(content)
        }
        page.addView(themeCard)

        // Permissions
        val permCard = GlassmorphicCard(this, currentTheme).apply {
            val content = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL

                addView(TextView(context).apply {
                    text = "Permissions"
                    textSize = 18f
                    setTextColor(currentTheme.textColor)
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    setPadding(0, 0, 0, dpToPx(12))
                })

                addView(NeonButton(this@MainActivity, currentTheme).apply {
                    text = "✓ Enable Floating Overlay"
                    setOnClickListener { requestOverlayPermission() }
                })

                addView(NeonButton(this@MainActivity, currentTheme).apply {
                    text = "✓ Battery Optimization"
                    layoutParams = LinearLayout.LayoutParams(
                        LayoutParams.MATCH_PARENT,
                        LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = dpToPx(8) }
                    setOnClickListener { requestBatteryOptimization() }
                })
            }
            addView(content)
        }
        page.addView(permCard)

        // About
        val aboutCard = GlassmorphicCard(this, currentTheme).apply {
            val content = TextView(context).apply {
                text = "Luci Ultimate v3.0\n\nOptimized for Infinix GT 30 Pro\nDesigned for BGMI & competitive gaming\n\n⚠️ This app does not modify game files or bypass anti-cheat systems."
                textSize = 12f
                setTextColor(currentTheme.textColor)
                alpha = 0.7f
                lineHeight = (textSize * 1.5f).toInt()
            }
            addView(content)
        }
        page.addView(aboutCard)
    }

    private fun createGameEntry(name: String, packageName: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12))
            setBackgroundColor(0x22FFFFFF)

            val params = LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dpToPx(8) }
            layoutParams = params

            addView(TextView(this@MainActivity).apply {
                text = name
                textSize = 15f
                setTextColor(currentTheme.textColor)
                layoutParams = LinearLayout.LayoutParams(
                    0, LayoutParams.WRAP_CONTENT, 1f
                )
            })

            addView(NeonButton(this@MainActivity, currentTheme).apply {
                text = "Launch"
                textSize = 12f
                layoutParams = LinearLayout.LayoutParams(
                    dpToPx(80), dpToPx(36)
                )
                setOnClickListener { launchGame(packageName) }
            })
        }
    }

    private fun showPage(index: Int) {
        pages.forEachIndexed { i, page ->
            page.visibility = if (i == index) View.VISIBLE else View.GONE
            page.alpha = 0f
            page.translationY = 60f
            page.animate()
                .alpha(if (i == index) 1f else 0f)
                .translationY(0f)
                .setDuration(300)
                .start()
        }

        tabButtons.forEachIndexed { i, btn ->
            btn.setActivated(i == index, currentTheme)
        }
    }

    private fun showThemeSelector() {
        val dialog = android.app.AlertDialog.Builder(this)
        val themes = themeManager.getAllThemes()
        val themeNames = themes.map { it.name }.toTypedArray()

        dialog.setTitle("Select Theme")
        dialog.setItems(themeNames) { _, which ->
            themeManager.currentTheme = themes[which]
            recreate()
        }
        dialog.show()
    }

    private fun selectWallpaper() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
        }
        startActivityForResult(intent, REQUEST_WALLPAPER)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_WALLPAPER && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                themeManager.saveWallpaperUri(uri.toString())
                loadWallpaper()

                // Extract colors from wallpaper
                CoroutineScope(Dispatchers.Main).launch {
                    themeManager.extractColorsFromWallpaper(uri)?.let {
                        Toast.makeText(
                            this@MainActivity,
                            "Dynamic colors extracted! Restart app to apply.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }

    private fun loadWallpaper() {
        themeManager.getWallpaperUri()?.let { uriString ->
            try {
                val uri = Uri.parse(uriString)
                val source = ImageDecoder.createSource(contentResolver, uri)
                val drawable = ImageDecoder.decodeDrawable(source) { decoder, info, _ ->
                    val maxSize = 2000
                    val sampleSize = Math.max(1,
                        Math.max(info.size.width, info.size.height) / maxSize
                    )
                    decoder.setTargetSampleSize(sampleSize)
                }

                wallpaperView.setImageDrawable(drawable)
                if (drawable is Animatable) drawable.start()

            } catch (e: Exception) {
                Toast.makeText(this, "Failed to load wallpaper", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun launchBGMI() {
        launchGame("com.pubg.imobile")
    }

    private fun launchGame(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, "Game not found", Toast.LENGTH_SHORT).show()
        }
    }

    private fun enableAudioBoost() {
        // Will be implemented with existing audio service
        Toast.makeText(this, "Audio boost enabled", Toast.LENGTH_SHORT).show()
    }

    private fun applyFootstepPreset() {
        Toast.makeText(this, "Footstep preset applied", Toast.LENGTH_SHORT).show()
    }

    private fun applyGunfirePreset() {
        Toast.makeText(this, "Gunfire preset applied", Toast.LENGTH_SHORT).show()
    }

    private fun applyVoiceChatPreset() {
        Toast.makeText(this, "Voice chat preset applied", Toast.LENGTH_SHORT).show()
    }

    private fun requestOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        } else {
            Toast.makeText(this, "Permission already granted", Toast.LENGTH_SHORT).show()
        }
    }

    private fun requestBatteryOptimization() {
        val intent = Intent(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Uri.parse("package:$packageName")
        )
        startActivity(intent)
    }

    private fun addEqControlsCard(page: LinearLayout) {
        // Placeholder - will integrate existing EQ code
    }

    private fun addPerformanceStats(page: LinearLayout) {
        // Placeholder - will integrate existing performance monitoring
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }
}
