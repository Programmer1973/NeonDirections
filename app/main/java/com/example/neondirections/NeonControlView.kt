package com.example.neondirections

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.*

class NeonControlView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    enum class Control(val label: String) {
        UP("UP"), DOWN("DOWN"), LEFT("LEFT"), RIGHT("RIGHT"),
        SHIFT("SHIFT"), HOLD("HOLD"), PLAY("PLAY"), OPT("OPT"), EDIT("EDIT")
    }
    fun interface Listener { fun onControlReleased(control: Control) }
    var listener: Listener? = null

    private val bg = Color.rgb(2, 10, 17)
    private var neon = Color.rgb(124, 232, 230)
    private var pressed: Control? = null
    private var activePointer = MotionEvent.INVALID_POINTER_ID
    private var playAnimator: ValueAnimator? = null
    private var playPulse = false
    private var playAlpha = 1f
    private val hitRects = mutableListOf<Pair<Control, RectF>>()
    private val dpad = RectF()
    private var screen: Bitmap? = null

    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("monospace", Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        style = Paint.Style.FILL
        letterSpacingCompat()
    }

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)
        isClickable = true
        isFocusable = true
        try { screen = context.assets.open("screen.jpg").use { BitmapFactory.decodeStream(it) } }
        catch (_: Exception) { screen = null }
    }

    private fun Paint.letterSpacingCompat() {}
    private fun dp(v: Float) = v * resources.displayMetrics.density
    fun setNeonColor(color: Int) { neon = color; invalidate() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(bg)
        val w = width.toFloat(); val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        hitRects.clear()
        val landscape = w > h
        if (landscape) drawLandscape(canvas, w, h) else drawPortrait(canvas, w, h)
    }

    private fun drawScreen(canvas: Canvas, r: RectF) {
        val b = screen
        if (b != null) {
            val srcRatio = b.width.toFloat() / b.height
            val dstRatio = r.width() / r.height()
            val dst = RectF(r)
            if (srcRatio > dstRatio) {
                val hh = r.width() / srcRatio
                dst.top += (r.height() - hh) / 2f
                dst.bottom = dst.top + hh
            } else {
                val ww = r.height() * srcRatio
                dst.left += (r.width() - ww) / 2f
                dst.right = dst.left + ww
            }
            p.color = Color.WHITE; p.alpha = 255; p.style = Paint.Style.FILL
            canvas.drawBitmap(b, null, dst, p)
        } else {
            p.color = neon; p.textSize = dp(14f); p.style = Paint.Style.FILL
            canvas.drawText("SCREEN", r.centerX(), r.centerY(), p)
        }
    }

    private fun drawPortrait(c: Canvas, w: Float, h: Float) {
        // Screen image occupies the upper half, control deck the lower half.
        val imageRect = RectF(w * .035f, h * .025f, w * .965f, h * .485f)
        drawScreen(c, imageRect)

        val cx = w * .225f
        val cy = h * .685f
        val side = min(w * .39f, h * .30f)
        dpad.set(cx - side/2f, cy - side/2f, cx + side/2f, cy + side/2f)
        drawDpad(c, dpad)

        drawTextButton(c, Control.OPT, RectF(w*.57f, h*.625f, w*.76f, h*.745f), 1f)
        drawTextButton(c, Control.EDIT, RectF(w*.80f, h*.625f, w*.99f, h*.745f), 1f)

        drawTextButton(c, Control.HOLD, RectF(w*.035f, h*.855f, w*.27f, h*.965f), 1f)
        drawTextButton(c, Control.SHIFT, RectF(w*.385f, h*.855f, w*.62f, h*.965f), 1f)
        drawTextButton(c, Control.PLAY, RectF(w*.735f, h*.855f, w*.97f, h*.965f), playAlpha)
    }

    private fun drawLandscape(c: Canvas, w: Float, h: Float) {
        val cx = w * .125f
        val cy = h * .53f
        val side = min(w * .205f, h * .58f)
        dpad.set(cx-side/2f, cy-side/2f, cx+side/2f, cy+side/2f)
        drawDpad(c, dpad)

        // Central display, following the wide reference composition.
        drawScreen(c, RectF(w*.285f, h*.075f, w*.735f, h*.925f))

        drawTextButton(c, Control.SHIFT, RectF(w*.025f, h*.82f, w*.225f, h*.97f), 1f)
        drawTextButton(c, Control.OPT, RectF(w*.765f, h*.20f, w*.875f, h*.36f), 1f)
        drawTextButton(c, Control.EDIT, RectF(w*.885f, h*.20f, w*.99f, h*.36f), 1f)
        drawTextButton(c, Control.PLAY, RectF(w*.79f, h*.52f, w*.965f, h*.68f), playAlpha)
        drawTextButton(c, Control.SHIFT, RectF(w*.79f, h*.80f, w*.965f, h*.96f), 1f, slot = 1)
    }

    private fun roundedTriangle(points: List<PointF>, radius: Float): Path {
        val path = Path()
        val n = points.size
        val starts = ArrayList<PointF>()
        val ends = ArrayList<PointF>()
        for (i in 0 until n) {
            val prev = points[(i+n-1)%n]; val cur = points[i]; val next = points[(i+1)%n]
            val l1 = hypot((prev.x-cur.x).toDouble(), (prev.y-cur.y).toDouble()).toFloat()
            val l2 = hypot((next.x-cur.x).toDouble(), (next.y-cur.y).toDouble()).toFloat()
            val r = min(radius, min(l1,l2)*.22f)
            starts.add(PointF(cur.x+(prev.x-cur.x)*r/l1, cur.y+(prev.y-cur.y)*r/l1))
            ends.add(PointF(cur.x+(next.x-cur.x)*r/l2, cur.y+(next.y-cur.y)*r/l2))
        }
        path.moveTo(ends[0].x, ends[0].y)
        for (i in 1 until n) {
            path.lineTo(starts[i].x, starts[i].y)
            path.quadTo(points[i].x, points[i].y, ends[i].x, ends[i].y)
        }
        path.lineTo(starts[0].x, starts[0].y)
        path.quadTo(points[0].x, points[0].y, ends[0].x, ends[0].y)
        path.close()
        return path
    }

    private fun drawDpad(c: Canvas, r: RectF) {
        val cx=r.centerX(); val cy=r.centerY()
        val gap=dp(4f)
        val inset=dp(4f)
        val corners = mapOf(
            Control.UP to listOf(PointF(r.left+inset,r.top+inset),PointF(r.right-inset,r.top+inset),PointF(cx,cy-gap)),
            Control.DOWN to listOf(PointF(r.left+inset,r.bottom-inset),PointF(r.right-inset,r.bottom-inset),PointF(cx,cy+gap)),
            Control.LEFT to listOf(PointF(r.left+inset,r.top+inset),PointF(r.left+inset,r.bottom-inset),PointF(cx-gap,cy)),
            Control.RIGHT to listOf(PointF(r.right-inset,r.top+inset),PointF(r.right-inset,r.bottom-inset),PointF(cx+gap,cy))
        )
        for ((control, pts) in corners) {
            val active = pressed == control
            val outer = roundedTriangle(pts, dp(9f))
            val innerPts = pts.map { point ->
                PointF(cx + (point.x-cx)*.94f, cy + (point.y-cy)*.94f)
            }
            val inner = roundedTriangle(innerPts, dp(8f))
            if (active) {
                drawGlow(c, outer, dp(5f))
                drawGlow(c, inner, dp(5f))
            }
            strokePath(c, outer, dp(2.6f), neon)
            strokePath(c, inner, dp(2.6f), neon)
            drawChevron(c, control, cx, cy, r.width(), active)
            
        }
    }

    private fun drawChevron(c: Canvas, control: Control, cx: Float, cy: Float, side: Float, active: Boolean) {
        val offset=side*.31f
        val x=when(control){Control.LEFT->cx-offset;Control.RIGHT->cx+offset;else->cx}
        val y=when(control){Control.UP->cy-offset;Control.DOWN->cy+offset;else->cy}
        val half=side*.085f
        val path=Path()
        when(control) {
            Control.UP->{path.moveTo(x-half,y+half*.7f);path.lineTo(x,y-half*.7f);path.lineTo(x+half,y+half*.7f)}
            Control.DOWN->{path.moveTo(x-half,y-half*.7f);path.lineTo(x,y+half*.7f);path.lineTo(x+half,y-half*.7f)}
            Control.LEFT->{path.moveTo(x+half*.7f,y-half);path.lineTo(x-half*.7f,y);path.lineTo(x+half*.7f,y+half)}
            Control.RIGHT->{path.moveTo(x-half*.7f,y-half);path.lineTo(x+half*.7f,y);path.lineTo(x-half*.7f,y+half)}
            else -> return
        }
        if(active) drawGlow(c,path,dp(9f))
        strokePath(c,path,dp(2.8f),neon)
    }

    private fun drawTextButton(c: Canvas, control: Control, rect: RectF, alpha: Float, slot: Int = 0) {
        hitRects.add(control to RectF(rect))
        val active = pressed == control
        val outer = RectF(rect).apply { inset(dp(3f), dp(3f)) }
        val inner = RectF(outer).apply { inset(dp(5f), dp(5f)) }
        val radius = dp(10f)
        if (active) {
            drawGlow(c, outer, dp(6f)); drawGlow(c, inner, dp(6f))
        }
        strokeRoundRect(c, outer, radius, dp(2.6f), neon)
        strokeRoundRect(c, inner, radius*.8f, dp(2.6f), neon)
        textPaint.color = neon
        textPaint.alpha = (255f * alpha).toInt().coerceIn(0,255)
        textPaint.textSize = min(dp(17f), rect.height()*.32f)
        c.drawText(control.label, rect.centerX(), rect.centerY()-(textPaint.ascent()+textPaint.descent())/2f, textPaint)
        textPaint.alpha=255
    }

    private fun strokePath(c: Canvas, path: Path, width: Float, color: Int) {
        p.style=Paint.Style.STROKE; p.color=color; p.alpha=255; p.strokeWidth=width; p.maskFilter=null
        c.drawPath(path,p)
    }
    private fun strokeRoundRect(c: Canvas, r: RectF, radius: Float, width: Float, color: Int) {
        p.style=Paint.Style.STROKE; p.color=color; p.alpha=255; p.strokeWidth=width; p.maskFilter=null
        c.drawRoundRect(r,radius,radius,p)
    }
    private fun drawGlow(c: Canvas, path: Path, blur: Float) {
        p.style=Paint.Style.STROKE; p.color=neon; p.alpha=125; p.strokeWidth=dp(3f)
        p.maskFilter=BlurMaskFilter(blur,BlurMaskFilter.Blur.OUTER); c.drawPath(path,p); p.maskFilter=null; p.alpha=255
    }
    private fun drawGlow(c: Canvas, rect: RectF, blur: Float) {
        p.style=Paint.Style.STROKE; p.color=neon; p.alpha=125; p.strokeWidth=dp(3f)
        p.maskFilter=BlurMaskFilter(blur,BlurMaskFilter.Blur.OUTER)
        c.drawRoundRect(rect,dp(10f),dp(10f),p); p.maskFilter=null; p.alpha=255
    }

    private fun hitTest(x: Float, y: Float): Control? {
        // D-pad uses the four triangular sectors of its square.
        if (dpad.contains(x,y)) {
            val dx=x-dpad.centerX(); val dy=y-dpad.centerY()
            return if (abs(dy) >= abs(dx)) if (dy<0) Control.UP else Control.DOWN
                   else if (dx<0) Control.LEFT else Control.RIGHT
        }
        for ((control, rect) in hitRects.asReversed()) {
            if (rect.contains(x,y)) return control
        }
        return null
    }

    private fun togglePlay() {
        if (!playPulse) {
            playPulse = true
            playAnimator?.cancel()
            playAnimator = ValueAnimator.ofFloat(1f, .5f).apply {
                duration = 900L
                repeatCount = ValueAnimator.INFINITE
                repeatMode = ValueAnimator.REVERSE
                interpolator = LinearInterpolator()
                addUpdateListener { playAlpha = it.animatedValue as Float; invalidate() }
                start()
            }
        } else {
            playPulse = false
            playAnimator?.cancel()
            playAnimator = null
            playAlpha = 1f
            invalidate()
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                activePointer=event.getPointerId(0); pressed=hitTest(event.x,event.y); invalidate(); return true
            }
            MotionEvent.ACTION_MOVE -> {
                val i=event.findPointerIndex(activePointer)
                if(i>=0){ pressed=hitTest(event.getX(i),event.getY(i)); invalidate() }
                return true
            }
            MotionEvent.ACTION_UP -> {
                val i=event.findPointerIndex(activePointer)
                val up=if(i>=0) hitTest(event.getX(i),event.getY(i)) else null
                val was=pressed
                pressed=null; activePointer=MotionEvent.INVALID_POINTER_ID
                if(up!=null && up==was) {
                    if(up==Control.PLAY) togglePlay()
                    listener?.onControlReleased(up)
                    performClick()
                }
                invalidate(); return true
            }
            MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_POINTER_UP -> {
                pressed=null; activePointer=MotionEvent.INVALID_POINTER_ID; invalidate(); return true
            }
        }
        return true
    }

    override fun performClick(): Boolean { super.performClick(); return true }
    override fun onDetachedFromWindow() { playAnimator?.cancel(); playAnimator=null; super.onDetachedFromWindow() }
}
