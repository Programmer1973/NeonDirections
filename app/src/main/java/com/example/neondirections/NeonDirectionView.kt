package com.example.neondirections

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.BlurMaskFilter
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.min

class NeonDirectionView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    enum class Direction(val label: String) {
        UP("Вверх"), DOWN("Вниз"), LEFT("Влево"), RIGHT("Вправо")
    }

    fun interface DirectionListener {
        fun onDirectionPressed(direction: Direction)
    }

    var listener: DirectionListener? = null

    private val backgroundColor = Color.rgb(7, 16, 23)
    private var neonColor = Color.rgb(124, 232, 230)

    private var selectedDirection: Direction? = null
    private var pressedDirection: Direction? = null
    private var activePointerId = MotionEvent.INVALID_POINTER_ID

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    init {
        // View сам рисует фон; аппаратный слой отключён для корректного BlurMaskFilter.
        setLayerType(LAYER_TYPE_SOFTWARE, null)
        isClickable = true
        isFocusable = true
    }

    fun setNeonColor(color: Int) {
        neonColor = color
        invalidate()
    }

    fun selectDirection(direction: Direction?) {
        selectedDirection = direction
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(backgroundColor)

        val side = min(width.toFloat(), height.toFloat()) * 0.78f
        val left = (width - side) / 2f
        val top = (height - side) / 2f
        val right = left + side
        val bottom = top + side
        val cx = (left + right) / 2f
        val cy = (top + bottom) / 2f

        drawSector(canvas, Direction.UP, left, top, right, bottom, cx, cy)
        drawSector(canvas, Direction.DOWN, left, top, right, bottom, cx, cy)
        drawSector(canvas, Direction.LEFT, left, top, right, bottom, cx, cy)
        drawSector(canvas, Direction.RIGHT, left, top, right, bottom, cx, cy)
    }

    private fun drawSector(
        canvas: Canvas,
        direction: Direction,
        left: Float, top: Float, right: Float, bottom: Float,
        cx: Float, cy: Float
    ) {
        val active = direction == pressedDirection || direction == selectedDirection
        val triangle = Path().apply {
            when (direction) {
                Direction.UP -> {
                    moveTo(left, top); lineTo(right, top); lineTo(cx, cy)
                }
                Direction.DOWN -> {
                    moveTo(left, bottom); lineTo(right, bottom); lineTo(cx, cy)
                }
                Direction.LEFT -> {
                    moveTo(left, top); lineTo(left, bottom); lineTo(cx, cy)
                }
                Direction.RIGHT -> {
                    moveTo(right, top); lineTo(right, bottom); lineTo(cx, cy)
                }
            }
            close()
        }

        if (active) {
            // Несколько размытых слоёв создают мягкое неоновое свечение.
            drawGlowPath(canvas, triangle, 22f, 0.30f)
            drawGlowPath(canvas, triangle, 10f, 0.55f)
            linePaint.color = neonColor
            linePaint.strokeWidth = 2.2f
            linePaint.maskFilter = null
            canvas.drawPath(triangle, linePaint)
        }

        drawChevron(canvas, direction, cx, cy, right - left, active)
    }

    private fun drawGlowPath(canvas: Canvas, path: Path, blur: Float, alpha: Float) {
        linePaint.color = withAlpha(neonColor, alpha)
        linePaint.strokeWidth = 3.2f
        linePaint.maskFilter = BlurMaskFilter(blur, BlurMaskFilter.Blur.OUTER)
        canvas.drawPath(path, linePaint)
        linePaint.maskFilter = null
    }

    private fun drawChevron(
        canvas: Canvas,
        direction: Direction,
        cx: Float,
        cy: Float,
        side: Float,
        active: Boolean
    ) {
        val centerX: Float
        val centerY: Float
        val offset = side / 3f
        when (direction) {
            Direction.UP -> { centerX = cx; centerY = cy - offset }
            Direction.DOWN -> { centerX = cx; centerY = cy + offset }
            Direction.LEFT -> { centerX = cx - offset; centerY = cy }
            Direction.RIGHT -> { centerX = cx + offset; centerY = cy }
        }

        val halfWidth = side * 0.075f
        val halfHeight = side * 0.045f
        val path = Path()
        when (direction) {
            Direction.UP -> {
                path.moveTo(centerX - halfWidth, centerY + halfHeight)
                path.lineTo(centerX, centerY - halfHeight)
                path.lineTo(centerX + halfWidth, centerY + halfHeight)
            }
            Direction.DOWN -> {
                path.moveTo(centerX - halfWidth, centerY - halfHeight)
                path.lineTo(centerX, centerY + halfHeight)
                path.lineTo(centerX + halfWidth, centerY - halfHeight)
            }
            Direction.LEFT -> {
                path.moveTo(centerX + halfHeight, centerY - halfWidth)
                path.lineTo(centerX - halfHeight, centerY)
                path.lineTo(centerX + halfHeight, centerY + halfWidth)
            }
            Direction.RIGHT -> {
                path.moveTo(centerX - halfHeight, centerY - halfWidth)
                path.lineTo(centerX + halfHeight, centerY)
                path.lineTo(centerX - halfHeight, centerY + halfWidth)
            }
        }

        if (active) {
            linePaint.color = withAlpha(neonColor, 0.75f)
            linePaint.strokeWidth = side * 0.025f
            linePaint.maskFilter = BlurMaskFilter(side * 0.045f, BlurMaskFilter.Blur.NORMAL)
            canvas.drawPath(path, linePaint)
        }

        linePaint.color = neonColor
        linePaint.strokeWidth = side * 0.012f
        linePaint.maskFilter = null
        canvas.drawPath(path, linePaint)
    }

    private fun withAlpha(color: Int, alpha: Float): Int =
        Color.argb((Color.alpha(color) * alpha).toInt(), Color.red(color),
            Color.green(color), Color.blue(color))

    private fun hitTest(x: Float, y: Float): Direction? {
        val side = min(width.toFloat(), height.toFloat()) * 0.78f
        val left = (width - side) / 2f
        val top = (height - side) / 2f
        val right = left + side
        val bottom = top + side

        if (x < left || x > right || y < top || y > bottom) return null

        val dx = x - (left + right) / 2f
        val dy = y - (top + bottom) / 2f

        // Точки на диагоналях относятся к ближайшей оси.
        return if (kotlin.math.abs(dy) >= kotlin.math.abs(dx)) {
            if (dy < 0f) Direction.UP else Direction.DOWN
        } else {
            if (dx < 0f) Direction.LEFT else Direction.RIGHT
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                activePointerId = event.getPointerId(0)
                pressedDirection = hitTest(event.x, event.y)
                invalidate()
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val index = event.findPointerIndex(activePointerId)
                if (index >= 0) {
                    pressedDirection = hitTest(event.getX(index), event.getY(index))
                    invalidate()
                }
                return true
            }

            MotionEvent.ACTION_UP -> {
                val index = event.findPointerIndex(activePointerId)
                val released = if (index >= 0) hitTest(event.getX(index), event.getY(index)) else null
                val initial = pressedDirection
                pressedDirection = null
                activePointerId = MotionEvent.INVALID_POINTER_ID

                if (released != null && released == initial) {
                    selectedDirection = released
                    listener?.onDirectionPressed(released)
                    performClick()
                }
                invalidate()
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                pressedDirection = null
                activePointerId = MotionEvent.INVALID_POINTER_ID
                invalidate()
                return true
            }

            MotionEvent.ACTION_POINTER_UP -> {
                val pointerId = event.getPointerId(event.actionIndex)
                if (pointerId == activePointerId) {
                    pressedDirection = null
                    activePointerId = MotionEvent.INVALID_POINTER_ID
                    invalidate()
                }
                return true
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
