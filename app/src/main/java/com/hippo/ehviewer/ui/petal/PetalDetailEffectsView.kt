package com.hippo.ehviewer.ui.petal

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.LinearInterpolator
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class PetalDetailEffectsView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var animator: ValueAnimator? = null
    private var ambientAnimator: ValueAnimator? = null
    private var twinkleAnimator: ValueAnimator? = null
    private var coverView: View? = null
    private var stopping = false
    private var progress = 0f
    private var ambientProgress = 0f
    private var twinkleProgress = 0f
    private var centerX = 0f
    private var centerY = 0f
    private var radius = 0f
    private val density = resources.displayMetrics.density
    private val coverBounds = RectF()
    private val visibleCoverBounds = RectF()
    private val coverPath = Path()
    private val visibleRect = Rect()
    private val rootLocation = IntArray(2)
    private val coverLocation = IntArray(2)
    private val coverCornerRadii = FloatArray(8) {
        if (it == 0 || it == 1 || it == 4 || it == 5) 14f * density else 4f * density
    }

    fun playForCover(cover: View) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O &&
            !ValueAnimator.areAnimatorsEnabled()) {
            stop()
            visibility = GONE
            return
        }
        if (!isAttachedToWindow || !cover.isAttachedToWindow) {
            stop()
            return
        }
        coverView = cover
        if (width <= 0 || height <= 0 || cover.width <= 0 || cover.height <= 0) {
            post { if (isAttachedToWindow && cover.isAttachedToWindow) playForCover(cover) }
            return
        }

        stopping = true
        animator?.cancel()
        ambientAnimator?.cancel()
        twinkleAnimator?.cancel()
        animator = null
        ambientAnimator = null
        twinkleAnimator = null
        stopping = false

        progress = 0f
        ambientProgress = 0f
        twinkleProgress = 0f
        if (!updateCoverGeometry()) {
            visibility = INVISIBLE
            return
        }
        visibility = VISIBLE
        startAmbientEffects()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1150L
            interpolator = LinearInterpolator()
            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    if (!stopping && animator === animation) {
                        animator = null
                        startAmbientEffects()
                    }
                }
            })
            start()
        }
    }

    private fun updateCoverGeometry(): Boolean {
        val cover = coverView ?: return false
        if (!cover.isAttachedToWindow || cover.width <= 0 || cover.height <= 0 ||
            !cover.getGlobalVisibleRect(visibleRect)) {
            return false
        }
        getLocationOnScreen(rootLocation)
        cover.getLocationOnScreen(coverLocation)
        val left = (coverLocation[0] - rootLocation[0]).toFloat()
        val top = (coverLocation[1] - rootLocation[1]).toFloat()
        coverBounds.set(left, top, left + cover.width, top + cover.height)
        visibleCoverBounds.set(
            (visibleRect.left - rootLocation[0]).toFloat(),
            (visibleRect.top - rootLocation[1]).toFloat(),
            (visibleRect.right - rootLocation[0]).toFloat(),
            (visibleRect.bottom - rootLocation[1]).toFloat()
        )
        coverPath.reset()
        coverPath.addRoundRect(coverBounds, coverCornerRadii, Path.Direction.CW)
        centerX = coverBounds.centerX()
        centerY = coverBounds.centerY()
        radius = maxOf(cover.width, cover.height) * 0.72f
        return !visibleCoverBounds.isEmpty
    }

    fun stop() {
        stopping = true
        animator?.cancel()
        ambientAnimator?.cancel()
        twinkleAnimator?.cancel()
        animator = null
        ambientAnimator = null
        twinkleAnimator = null
        stopping = false
        coverView = null
        coverBounds.setEmpty()
        visibleCoverBounds.setEmpty()
        coverPath.reset()
        centerX = 0f
        centerY = 0f
        radius = 0f
        progress = 0f
        ambientProgress = 0f
        twinkleProgress = 0f
        visibility = INVISIBLE
    }

    override fun onDetachedFromWindow() {
        stop()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (radius <= 0f || !updateCoverGeometry()) return
        if (progress > 0f && progress < 1f) {
            drawShimmer(canvas)
            drawRays(canvas)
            drawParticles(canvas)
            drawRing(canvas)
        }
        drawHoloSweep(canvas)
        drawTwinkles(canvas)
    }

    private fun drawShimmer(canvas: Canvas) {
        val phase = segment(progress, 60f / 1150f, 610f / 1150f)
        if (phase <= 0f || phase >= 1f) return

        val sweepWidth = width * 0.8f
        val left = -sweepWidth + phase * (width + sweepWidth)
        val opacity = if (phase < 0.30f) phase / 0.30f else
            (1f - (phase - 0.30f) / 0.70f).coerceIn(0f, 1f)
        canvas.save()
        canvas.skew(-0.3249f, 0f)
        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(
            left, 0f, left + sweepWidth, 0f,
            intArrayOf(
                Color.TRANSPARENT,
                Color.argb((85f * opacity).toInt(), 240, 133, 155),
                Color.argb((204f * opacity).toInt(), 255, 255, 255),
                Color.argb((85f * opacity).toInt(), 166, 80, 120),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.35f, 0.52f, 0.68f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(left, -height * 0.1f, left + sweepWidth, height * 1.1f, paint)
        canvas.restore()
        paint.shader = null
    }

    private fun drawRays(canvas: Canvas) {
        val phase = segment(progress, 220f / 1150f, 920f / 1150f)
        if (phase <= 0f || phase >= 1f) return

        val scale = 0.5f + phase * 0.75f
        val extent = 600f * density
        val inner = extent * 0.12f * scale
        val outer = extent * 0.68f * scale
        val rotation = phase * (Math.PI.toFloat() / 36f)
        val alpha = (102f * sin(PI * phase).toFloat()).toInt().coerceIn(0, 102)
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.BUTT
        paint.strokeWidth = 0.9f * density
        paint.color = Color.argb(alpha, 255, 255, 255)
        for (i in 0 until 52) {
            val angle = 2.0 * PI * i / 52.0 - PI / 2.0 + rotation
            canvas.drawLine(
                centerX + cos(angle).toFloat() * inner,
                centerY + sin(angle).toFloat() * inner,
                centerX + cos(angle).toFloat() * outer,
                centerY + sin(angle).toFloat() * outer,
                paint
            )
        }
        paint.style = Paint.Style.FILL
    }

    private fun drawParticles(canvas: Canvas) {
        val phase = segment(progress, 300f / 1150f, 1f)
        if (phase <= 0f || phase >= 1f) return
        val opacity = if (phase < 0.20f) phase / 0.20f else
            (1f - (phase - 0.20f) / 0.80f).coerceIn(0f, 1f)
        for (i in 0 until 16) {
            val angle = 2.0 * PI * i / 16.0 - PI / 2.0
            val distance = (90f + (i % 4) * 45f) * density * phase
            val x = centerX + cos(angle).toFloat() * distance
            val y = centerY + sin(angle).toFloat() * distance
            val glyphSize = (10f + (i % 3) * 9f) * density * (1f - 0.70f * phase)
            val arm = glyphSize * 0.48f
            val alpha = (235f * opacity).toInt().coerceIn(0, 235)
            paint.style = Paint.Style.STROKE
            paint.strokeCap = Paint.Cap.ROUND
            paint.strokeWidth = maxOf(1f, density * 1.15f)
            paint.color = Color.argb(alpha, 255, 255, 255)
            canvas.save()
            canvas.rotate(phase * 160f, x, y)
            canvas.drawLine(x - arm, y, x + arm, y, paint)
            canvas.drawLine(x, y - arm, x, y + arm, paint)
            canvas.drawLine(x - arm * 0.66f, y - arm * 0.66f,
                x + arm * 0.66f, y + arm * 0.66f, paint)
            canvas.drawLine(x - arm * 0.66f, y + arm * 0.66f,
                x + arm * 0.66f, y - arm * 0.66f, paint)
            canvas.restore()
        }
        paint.style = Paint.Style.FILL
    }

    private fun drawRing(canvas: Canvas) {
        val phase = segment(progress, 320f / 1150f, 970f / 1150f)
        if (phase <= 0f || phase >= 1f) return
        val ringRadius = 100f * density * (0.30f + phase * 2.30f)
        val opacity = (255f * (1f - phase)).toInt().coerceIn(0, 255)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 9f * density
        paint.color = Color.argb((opacity * 0.12f).toInt(), 240, 133, 155)
        canvas.drawCircle(centerX, centerY, ringRadius, paint)
        paint.strokeWidth = 4f * density
        paint.color = Color.argb((opacity * 0.26f).toInt(), 255, 255, 255)
        canvas.drawCircle(centerX, centerY, ringRadius, paint)
        paint.strokeWidth = 2f * density
        paint.color = Color.argb(opacity, 255, 255, 255)
        canvas.drawCircle(centerX, centerY, ringRadius, paint)
        paint.style = Paint.Style.FILL
    }

    private fun startAmbientEffects() {
        if (!isAttachedToWindow || ambientAnimator != null || radius <= 0f) return
        ambientAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 4500L
            startDelay = 750L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                ambientProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
        twinkleAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 3000L
            startDelay = 1000L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                twinkleProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    private fun drawHoloSweep(canvas: Canvas) {
        if (ambientAnimator == null) return
        val width = coverBounds.width()
        val halfBand = width * 0.23f
        val sweepPhase = segment(ambientProgress, 0.35f, 1f)
        val x = coverBounds.left - width * 1.1f + sweepPhase * width * 2.2f
        canvas.save()
        canvas.clipPath(coverPath)
        canvas.clipRect(visibleCoverBounds)
        canvas.rotate(-18f, centerX, centerY)
        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(
            x - halfBand, coverBounds.top, x + halfBand, coverBounds.bottom,
            intArrayOf(
                Color.TRANSPARENT,
                Color.argb(115, 255, 209, 220),
                Color.WHITE,
                Color.argb(115, 201, 228, 255),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.35f, 0.5f, 0.65f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(coverBounds, paint)
        canvas.restore()
        paint.shader = null
    }

    private fun drawTwinkles(canvas: Canvas) {
        if (twinkleAnimator == null) return
        val positions = arrayOf(
            0.08f to 0.30f,
            0.52f to 0.22f,
            0.90f to 0.45f,
            0.40f to 0.88f,
            0.82f to 0.82f
        )
        canvas.save()
        canvas.clipPath(coverPath)
        canvas.clipRect(visibleCoverBounds)
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = 1.2f * density
        positions.forEachIndexed { index, position ->
            val phase = (twinkleProgress + index * 0.2f) % 1f
            val breath = sin(PI * phase).toFloat().coerceAtLeast(0f)
            val x = coverBounds.left + coverBounds.width() * position.first
            val y = coverBounds.top + coverBounds.height() * position.second
            val size = (3.5f + breath * 3.5f) * density
            val alpha = (190f * breath).toInt().coerceIn(0, 190)
            paint.color = Color.argb(alpha, 255, 255, 255)
            canvas.drawLine(x - size, y, x + size, y, paint)
            canvas.drawLine(x, y - size * 1.5f, x, y + size * 1.5f, paint)
            canvas.drawLine(x - size * 0.62f, y - size * 0.62f,
                x + size * 0.62f, y + size * 0.62f, paint)
            canvas.drawLine(x - size * 0.62f, y + size * 0.62f,
                x + size * 0.62f, y - size * 0.62f, paint)
        }
        paint.style = Paint.Style.FILL
        canvas.restore()
    }

    private fun segment(value: Float, start: Float, end: Float): Float =
        ((value - start) / (end - start)).coerceIn(0f, 1f)
}
