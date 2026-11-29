package com.example.learnapplication.ui.home.watch_later
import android.content.Context
import android.graphics.Canvas
import android.graphics.Path
import android.util.AttributeSet
import androidx.coordinatorlayout.widget.CoordinatorLayout

// Наследуемся от CoordinatorLayout, чтобы сохранить работу Behavior и ScrollFlags
class CircularLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : CoordinatorLayout(context, attrs, defStyleAttr) {

    private var circleRadius = 0f
    private val circlePath = Path()
    private var centerX = 0f
    private var centerY = 0f
    private var isRevealing = true // Изначально скрыто до старта анимации

    fun setReveal(radius: Float) {
        isRevealing = true
        circleRadius = radius
        updatePath()
        invalidate()
    }

    fun disableReveal() {
        isRevealing = false
        invalidate()
    }

    private fun updatePath() {
        circlePath.reset()
        circlePath.addCircle(centerX, centerY, circleRadius, Path.Direction.CW)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        // onSizeChanged надежнее onLayout для отслеживания размеров самой View
        centerX = w / 2f
        centerY = h / 2f
        updatePath()
    }

    override fun dispatchDraw(canvas: Canvas) {
        if (!isRevealing) {
            super.dispatchDraw(canvas)
            return
        }

        val saveCount = canvas.save()
        canvas.clipPath(circlePath)
        super.dispatchDraw(canvas)
        canvas.restoreToCount(saveCount)
    }
}
