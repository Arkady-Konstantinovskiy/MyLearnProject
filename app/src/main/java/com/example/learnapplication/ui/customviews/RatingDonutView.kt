package com.example.learnapplication.ui.customviews

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import com.google.android.material.R
import com.google.android.material.color.MaterialColors

class RatingDonutView @JvmOverloads constructor(context: Context, attributeSet: AttributeSet? = null) : View(context, attributeSet) {
    //Овал для рисования сегментов прогресс бара
    private val oval = RectF()
    //Координаты центра View, а также Radius
    private var radius: Float = 0f
    private var centerX: Float = 0f
    private var centerY: Float = 0f
    //Толщина линии прогресса
    private var stroke = 10f
    //Значение прогресса от 0 - 100
    private var progress = 50
    //Значения размера текста внутри кольца
    private var scaleSize = 55f
    //Краски для наших фигур
    private lateinit var strokePaint: Paint
    private lateinit var digitPaint: Paint
    private lateinit var circlePaint: Paint
    //Переменная, которая будет менятся для анимации кружка у рейтинга
    private var animatedSweepAngle = 0f
    //Аниматор который будет менять animatedSweepAngle
    private var progressAnimator: ValueAnimator? = null
    //Добовляем цвета из themes.xml
    val backgroundColor = MaterialColors.getColor(this, R.attr.backgroundColor)
    val colorPrimary = MaterialColors.getColor(this, R.attr.colorPrimary)

    init {
        //Получаем атрибуты и устанвливаем их в соответствующие поля
        val a =
            context.theme.obtainStyledAttributes(attributeSet, com.example.learnapplication.R.styleable.RatingDonutView, 0, 0)
        try {
            stroke = a.getFloat(
                com.example.learnapplication.R.styleable.RatingDonutView_stroke, stroke)
            progress = a.getInt(com.example.learnapplication.R.styleable.RatingDonutView_progress, progress)
        } finally {
            a.recycle()
        }
        //Инициализируем первоначальные краски
        initPaint()
    }

    private fun initPaint() {
        //Краска для колец
        strokePaint = Paint().apply {
            style = Paint.Style.STROKE
            //Сюда кладем значение из поля класса, потому как у нас краски будут видоизменяться
            strokeWidth = stroke
            //Цвет мы тоже будем получать в специальном метода, потому что в зависимости от рейтинга
            //мы будем менять цвет нашего кольца
            color = getPaintColor(progress)
            isAntiAlias = true
        }
        //Краска для цифр
        digitPaint = Paint().apply {
            style = Paint.Style.FILL_AND_STROKE
            strokeWidth = 2f
            textSize = scaleSize
            typeface = Typeface.SANS_SERIF
            color = colorPrimary
            isAntiAlias = true
        }
        //Краска для заднего фона
        circlePaint = Paint().apply {
            style = Paint.Style.FILL
            color = backgroundColor
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        radius = if (width > height) {
            height.div(2f)
        } else {
            width.div(2f)
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)

        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)

        val chosenWidth = chooseDimension(widthMode, widthSize)
        val chosenHeight = chooseDimension(heightMode, heightSize)

        val minSide = Math.min(chosenWidth, chosenHeight)
        centerX = minSide.div(2f)
        centerY = minSide.div(2f)

        setMeasuredDimension(minSide, minSide)
    }

    private fun chooseDimension(mode: Int, size: Int) =
        when (mode) {
            MeasureSpec.AT_MOST, MeasureSpec.EXACTLY -> size
            else -> 300
        }

    override fun onDraw(canvas: Canvas) {
        //Рисуем кольцо и задний фон
        drawRating(canvas)
        //Рисуем цифры
        drawText(canvas)
    }

    fun setProgress(pr: Int) {
        //Кладем новове значение в нашу поле класса
        progress = pr
        //Создаем краски с новыми цветами
        initPaint()
        //Вызываем перерисовку с анимацией, вместо обыной перерисовки View с invalidate()
        startProgressAnimation()
    }

    private fun drawRating(canvas: Canvas) {
        //Здесь мы можем регулировать размер нашего кольца
        val scale = radius * 0.94f
        //Сохраняем канвас
        canvas.save()
        //Перемещаем нулевые координаты канваса в центр, вы помните, так проще рисовать все круглое
        canvas.translate(centerX, centerY)
        //Устанавливаем размеры под наш овал
        oval.set(0f - scale, 0f - scale, scale , scale)
        //Рисуем задний фон(Желательно его отрисовать один раз в bitmap, так как он статичный)
        canvas.drawCircle(0f, 0f, radius, circlePaint)
        //Рисуем "арки" из них и будет состоять наше кольцо + у нас тут специальный метод
        canvas.drawArc(oval, -90f, animatedSweepAngle, false, strokePaint)
        //Восстанавливаем канвас
        canvas.restore()
    }

    private fun drawText(canvas: Canvas) {
        //Форматируем текст, чтобы мы выводили дробное число с одной цифрой после точки
        val message = String.format("%.1f", progress / 10f)
        //Получаем ширину и высоту текста, чтобы компенсировать их при отрисовке, что бы текст был
        //точно в центре
        val widths = FloatArray(message.length)
        digitPaint.getTextWidths(message, widths)
        var advance = 0f
        for (width in widths) advance += width
        //Рисуем наш текст
        canvas.drawText(message, centerX - advance / 2, centerY  + advance / 4, digitPaint)
    }

    private fun getPaintColor(progress: Int): Int = when(progress) {
        in 0 .. 25 -> Color.parseColor("#e84258")
        in 26 .. 50 -> Color.parseColor("#fd8060")
        in 51 .. 75 -> Color.parseColor("#fee191")
        else -> Color.parseColor("#b0d8a4")
    }

    //Рисуем анимацию
    fun startProgressAnimation() {
        // Отменяем предыдущую анимацию, если она еще идет
        progressAnimator?.cancel()

        val targetAngle = progress * 3.6f
        val calculatedDuration = (progress * 20L).coerceAtLeast(0L)

        progressAnimator = ValueAnimator.ofFloat(0f, targetAngle).apply {
            duration = calculatedDuration
            interpolator = DecelerateInterpolator() // Плавное замедление в конце
            addUpdateListener { animator ->
                animatedSweepAngle = animator.animatedValue as Float
                invalidate() // Перерисовываем View на каждом кадре
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        progressAnimator?.cancel()
        super.onDetachedFromWindow()
    }
}