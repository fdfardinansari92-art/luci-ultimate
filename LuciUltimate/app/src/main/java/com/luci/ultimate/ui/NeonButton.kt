package com.luci.ultimate.ui

import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.widget.Button
import com.luci.ultimate.models.Theme

class NeonButton(context: Context, private val theme: Theme) : androidx.appcompat.widget.AppCompatButton(context) {

    private var isActivated = false

    init {
        setupButton()
    }

    private fun setupButton() {
        setTextColor(theme.textColor)
        textSize = 14f
        isAllCaps = false
        typeface = Typeface.DEFAULT_BOLD

        val params = android.view.ViewGroup.MarginLayoutParams(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            dpToPx(50)
        )
        layoutParams = params

        updateBackground()
    }

    fun setActivated(activated: Boolean, currentTheme: Theme) {
        isActivated = activated
        updateBackground()
    }

    private fun updateBackground() {
        background = NeonButtonDrawable(theme, isActivated)
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    private class NeonButtonDrawable(
        private val theme: Theme,
        private val isActive: Boolean
    ) : Drawable() {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }

        private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }

        override fun draw(canvas: Canvas) {
            val bounds = bounds
            val cornerRadius = 25f

            if (isActive) {
                // Active state - solid with glow
                paint.color = theme.primaryColor
                paint.alpha = 220
                paint.setShadowLayer(20f, 0f, 0f, theme.glowColor)
            } else {
                // Inactive state - semi-transparent
                paint.color = theme.cardBackgroundColor
                paint.alpha = 150
            }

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
                0f,
                theme.gradientStart,
                theme.gradientEnd,
                Shader.TileMode.CLAMP
            )
            paint.shader = gradient
            paint.alpha = if (isActive) 100 else 40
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
            borderPaint.color = if (isActive) theme.accentColor else theme.primaryColor
            borderPaint.alpha = if (isActive) 255 else 100
            if (isActive) {
                borderPaint.setShadowLayer(15f, 0f, 0f, theme.glowColor)
            }
            canvas.drawRoundRect(
                bounds.left.toFloat() + 1.5f,
                bounds.top.toFloat() + 1.5f,
                bounds.right.toFloat() - 1.5f,
                bounds.bottom.toFloat() - 1.5f,
                cornerRadius,
                cornerRadius,
                borderPaint
            )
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
