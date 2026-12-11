package ir.hokmdooni.app

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import kotlin.math.cos
import kotlin.math.sin

/**
 * Native Android View motion primitives for the glossy, playful UI.
 * This file deliberately uses Android Views/Animator only.
 */
object CandyMotion {
    private val overshoot = OvershootInterpolator(2.1f)

    /** Adds tactile squash-and-release feedback without consuming the click event. */
    fun bindPressFeedback(view: View) {
        view.setOnTouchListener { target, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    target.animate().cancel()
                    target.animate().scaleX(0.94f).scaleY(0.92f)
                        .setDuration(85L).start()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    target.animate().cancel()
                    target.animate().scaleX(1f).scaleY(1f).setDuration(310L)
                        .setInterpolator(overshoot).start()
                }
            }
            false
        }
    }

    /** Short spring-like pop for newly selected controls and score changes. */
    fun pop(view: View) {
        view.animate().cancel()
        view.scaleX = 0.82f
        view.scaleY = 0.82f
        view.animate().scaleX(1.08f).scaleY(1.08f).setDuration(145L)
            .setInterpolator(overshoot).withEndAction {
                view.animate().scaleX(1f).scaleY(1f).setDuration(115L).start()
            }.start()
    }

    fun nudge(view: View) {
        view.animate().cancel()
        view.translationX = 0f
        view.animate().translationX(7f).setDuration(45L).withEndAction {
            view.animate().translationX(-6f).setDuration(55L).withEndAction {
                view.animate().translationX(0f).setDuration(55L).start()
            }.start()
        }.start()
    }

    /**
     * Adds a temporary burst above a target inside a FrameLayout. The burst is an
     * effect layer only; the UI artwork itself must come from the selected asset pack.
     */
    fun sparkleBurst(host: FrameLayout, target: View, colorSet: IntArray) {
        if (colorSet.isEmpty()) return
        val location = IntArray(2)
        val hostLocation = IntArray(2)
        target.getLocationOnScreen(location)
        host.getLocationOnScreen(hostLocation)
        val cx = location[0] - hostLocation[0] + target.width / 2f
        val cy = location[1] - hostLocation[1] + target.height / 2f
        val burst = ParticleBurstView(host.context, cx, cy, colorSet)
        host.addView(burst, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ))
        burst.start {
            host.removeView(burst)
        }
    }
}

private class ParticleBurstView(
    context: android.content.Context,
    private val centerX: Float,
    private val centerY: Float,
    private val colors: IntArray
) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var progress = 0f
    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 760L
        addUpdateListener {
            progress = it.animatedValue as Float
            invalidate()
        }
    }
    private var onFinished: (() -> Unit)? = null

    fun start(onFinished: () -> Unit) {
        this.onFinished = onFinished
        animator.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                this@ParticleBurstView.onFinished?.invoke()
            }
        })
        animator.start()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val eased = 1f - (1f - progress) * (1f - progress)
        for (i in 0 until 30) {
            val angle = i * 2.3999632f
            val distance = (24f + (i % 5) * 9f) * eased
            val x = centerX + cos(angle) * distance
            val y = centerY + sin(angle) * distance + progress * (i % 4) * 12f
            val alpha = ((1f - progress) * 255f).toInt().coerceIn(0, 255)
            paint.color = colors[i % colors.size]
            paint.alpha = alpha
            if (i % 3 == 0) {
                canvas.drawCircle(x, y, (3.5f + (i % 3)) * (1f - progress * .25f), paint)
            } else {
                val half = 3f + (i % 4)
                val rect = RectF(x - half, y - half * 1.45f, x + half, y + half * 1.45f)
                canvas.save()
                canvas.rotate((i * 23f) + progress * 260f, x, y)
                canvas.drawRoundRect(rect, half, half, paint)
                canvas.restore()
            }
        }
    }

    override fun onDetachedFromWindow() {
        animator.cancel()
        super.onDetachedFromWindow()
    }
}
