package com.luci.ultimate.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.os.SystemClock
import android.view.View
import com.luci.ultimate.models.Theme
import kotlin.math.sin

class ParticleBackgroundView(context: Context, private val theme: Theme) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val particles = mutableListOf<Particle>()

    init {
        // Create 50 particles with random positions
        for (i in 0 until 50) {
            particles.add(
                Particle(
                    x = (i * 137 % 100) / 100f,
                    y = (i * 211 % 100) / 100f,
                    speed = 25f + (i % 7) * 12f,
                    size = 5f + (i % 5) * 4f,
                    colorIndex = i % 2,
                    phase = i.toFloat()
                )
            )
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val time = SystemClock.uptimeMillis() / 1000f
        val w = width.toFloat()
        val h = height.toFloat()

        particles.forEach { particle ->
            // Calculate position
            val x = particle.x * w + sin(time + particle.phase) * 30f
            val y = h - ((time * particle.speed + particle.phase * 211) % (h + 100))

            // Set color based on theme
            paint.color = if (particle.colorIndex == 0) {
                adjustAlpha(theme.primaryColor, 100)
            } else {
                adjustAlpha(theme.secondaryColor, 85)
            }

            // Draw particle with glow effect
            paint.setShadowLayer(particle.size * 2, 0f, 0f, paint.color)
            canvas.drawCircle(x, y, particle.size, paint)
        }

        postInvalidateOnAnimation()
    }

    private fun adjustAlpha(color: Int, alpha: Int): Int {
        return (color and 0x00FFFFFF) or (alpha shl 24)
    }

    private data class Particle(
        val x: Float,
        val y: Float,
        val speed: Float,
        val size: Float,
        val colorIndex: Int,
        val phase: Float
    )
}
