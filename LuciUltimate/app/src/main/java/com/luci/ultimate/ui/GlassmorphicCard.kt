package com.luci.ultimate.ui

import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.view.ViewGroup
import android.widget.FrameLayout
import com.luci.ultimate.models.Theme

class GlassmorphicCard(context: Context, private val theme: Theme) : FrameLayout(context) {

    init {
        setupCard()
    }

    private fun setupCard() {
        val params = ViewGroup.MarginLayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, dpToPx(8), 0, dpToPx(8))
        layoutParams = params

        setPadding(dpToPx(20), dpToPx(20), dpToPx(20), dpToPx(20))

        background = GlassmorphicDrawable(theme)
        elevation = dpToPx(8).toFloat()
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    private class GlassmorphicDrawable(private val theme: Theme) : Drawable() {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }

        private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }

        private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            maskFilter = BlurMaskFilter(30f, BlurMaskFilter.Blur.NORMAL)
        }

        override fun draw(canvas: Canvas) {
            val bounds = bounds
            val cornerRadius = 24f

            // Shadow layer
            shadowPaint.color = theme.glowColor
            shadowPaint.alpha = 40
            canvas.drawRoundRect(
                bounds.left.toFloat(),
                bounds.top.toFloat(),
                bounds.right.toFloat(),
                bounds.bottom.toFloat(),
                cornerRadius,
                cornerRadius,
                shadowPaint
            )

            // Glassmorphic background (semi-transparent)
            paint.color = theme.cardBackgroundColor
            paint.alpha = 180
            canvas.drawRoundRect(
                bounds.left.toFloat(),
                bounds.top.toFloat(),
                bounds.right.toFloat(),
                bounds.bottom.toFloat(),
                cornerRadius,
                cornerRadius,
                paint
            )

            // Gradient overlay
            val gradient = LinearGradient(
                0f,
                0f,
                bounds.width().toFloat(),
                bounds.height().toFloat(),
                intArrayOf(
                    adjustAlpha(theme.primaryColor, 50),
                    adjustAlpha(theme.secondaryColor, 20)
                ),
                null,
                Shader.TileMode.CLAMP
            )
            paint.shader = gradient
            paint.alpha = 60
            canvas.drawRoundRect(
                bounds.left.toFloat(),
                bounds.top.toFloat(),
                bounds.right.toFloat(),
                bounds.bottom.toFloat(),
                cornerRadius,
                cornerRadius,
                paint
            )
            paint.shader = null

            // Neon border
            borderPaint.color = theme.primaryColor
            borderPaint.alpha = 120
            borderPaint.setShadowLayer(10f, 0f, 0f, theme.glowColor)
            canvas.drawRoundRect(
                bounds.left.toFloat() + 1,
                bounds.top.toFloat() + 1,
                bounds.right.toFloat() - 1,
                bounds.bottom.toFloat() - 1,
                cornerRadius,
                cornerRadius,
                borderPaint
            )
        }

        private fun adjustAlpha(color: Int, alpha: Int): Int {
            return (color and 0x00FFFFFF) or (alpha shl 24)
        }

        override fun setAlpha(alpha: Int) {
            paint.alpha = alpha
        }

        override fun setColorFilter(colorFilter: ColorFilter?) {
            paint.colorFilter = colorFilter
        }

        override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
    }
}
