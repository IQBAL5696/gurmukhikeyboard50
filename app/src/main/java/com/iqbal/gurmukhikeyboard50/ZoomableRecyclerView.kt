package com.iqbal.gurmukhikeyboard50

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.VelocityTracker
import android.widget.OverScroller
import androidx.recyclerview.widget.RecyclerView

class ZoomableRecyclerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : RecyclerView(context, attrs, defStyleAttr) {

    private var scaleFactor = 1f
    private val maxScaleFactor = 100f
    private val minScaleFactor = 1f

    private val scaleDetector = ScaleGestureDetector(context, ScaleListener())
    private val gestureDetector = GestureDetector(context, GestureListener())

    private var translateX = 0f
    private var translateY = 0f
    private var lastTouchX = 0f
    private var lastTouchY = 0f
    private var activePointerId = -1

    private val scroller = OverScroller(context)
    private var velocityTracker: VelocityTracker? = null

    private val flingRunnable = object : Runnable {
        override fun run() {
            if (scroller.computeScrollOffset()) {
                translateX = scroller.currX.toFloat()
                translateY = scroller.currY.toFloat()
                limitTranslation()
                postInvalidateOnAnimation()
                postOnAnimation(this)
            }
        }
    }

    var onSingleTapListener: (() -> Unit)? = null

    fun resetZoom() {
        scroller.forceFinished(true)
        scaleFactor = 1f
        translateX = 0f
        translateY = 0f
        postInvalidateOnAnimation()
    }

    fun isZoomedIn(): Boolean = scaleFactor > 1.05f

    fun getScaleFactor(): Float = scaleFactor

    fun setInitialZoom(targetScale: Float) {
        val viewWidth = width.toFloat()
        val viewHeight = height.toFloat()
        if (viewWidth <= 0f || viewHeight <= 0f) return

        scroller.forceFinished(true)
        scaleFactor = targetScale.coerceIn(minScaleFactor, maxScaleFactor)
        val fx = viewWidth / 2f
        val fy = viewHeight / 2f

        translateX = fx - scaleFactor * fx
        translateY = fy - scaleFactor * fy

        limitTranslation()
        postInvalidateOnAnimation()
    }

    fun focusOnPoint(targetX: Float, targetY: Float, targetScale: Float = 2.5f) {
        val viewWidth = width.toFloat()
        val viewHeight = height.toFloat()
        if (viewWidth <= 0f || viewHeight <= 0f) return

        scroller.forceFinished(true)
        scaleFactor = targetScale.coerceIn(minScaleFactor, maxScaleFactor)
        translateX = (viewWidth / 2f) - (targetX * scaleFactor)
        translateY = (viewHeight / 2f) - (targetY * scaleFactor)

        limitTranslation()
        postInvalidateOnAnimation()
    }

    override fun onInterceptTouchEvent(e: MotionEvent): Boolean {
        if (e.pointerCount > 1 || scaleFactor > 1.05f) {
            parent?.requestDisallowInterceptTouchEvent(true)
            if (e.actionMasked == MotionEvent.ACTION_DOWN) {
                scroller.forceFinished(true)
                lastTouchX = e.x
                lastTouchY = e.y
                activePointerId = e.getPointerId(0)
            }
            return true
        }
        return super.onInterceptTouchEvent(e)
    }

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        if (ev.pointerCount > 1) {
            parent?.requestDisallowInterceptTouchEvent(true)
        }

        if (velocityTracker == null) {
            velocityTracker = VelocityTracker.obtain()
        }
        velocityTracker?.addMovement(ev)

        scaleDetector.onTouchEvent(ev)
        gestureDetector.onTouchEvent(ev)

        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                scroller.forceFinished(true)
                lastTouchX = ev.x
                lastTouchY = ev.y
                activePointerId = ev.getPointerId(0)
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                scroller.forceFinished(true)
                val index = ev.actionIndex
                lastTouchX = ev.getX(index)
                lastTouchY = ev.getY(index)
                activePointerId = ev.getPointerId(index)
            }
            MotionEvent.ACTION_MOVE -> {
                if (scaleDetector.isInProgress) {
                    parent?.requestDisallowInterceptTouchEvent(true)
                    return true
                }

                val pointerIndex = ev.findPointerIndex(activePointerId)
                if (pointerIndex != -1) {
                    val x = ev.getX(pointerIndex)
                    val y = ev.getY(pointerIndex)

                    val dx = x - lastTouchX
                    val dy = y - lastTouchY

                    lastTouchX = x
                    lastTouchY = y

                    if (scaleFactor > 1.05f) {
                        parent?.requestDisallowInterceptTouchEvent(true)

                        translateX += dx

                        val h = height.toFloat()
                        val minY = -(scaleFactor - 1f) * h

                        val proposedY = translateY + dy
                        if (proposedY > 0f) {
                            val overscroll = proposedY
                            translateY = 0f
                            scrollBy(0, -overscroll.toInt())
                        } else if (proposedY < minY) {
                            val overscroll = proposedY - minY
                            translateY = minY
                            scrollBy(0, -overscroll.toInt())
                        } else {
                            translateY = proposedY
                        }

                        limitTranslation()
                        postInvalidateOnAnimation()
                        return true
                    }
                }
            }
            MotionEvent.ACTION_POINTER_UP -> {
                val pointerIndex = ev.actionIndex
                val pointerId = ev.getPointerId(pointerIndex)
                if (pointerId == activePointerId) {
                    val newPointerIndex = if (pointerIndex == 0) 1 else 0
                    lastTouchX = ev.getX(newPointerIndex)
                    lastTouchY = ev.getY(newPointerIndex)
                    activePointerId = ev.getPointerId(newPointerIndex)
                }
            }
            MotionEvent.ACTION_UP -> {
                if (scaleFactor > 1.05f && velocityTracker != null) {
                    velocityTracker?.computeCurrentVelocity(1000)
                    val vx = velocityTracker?.xVelocity ?: 0f
                    val vy = velocityTracker?.yVelocity ?: 0f

                    val w = width.toFloat()
                    val h = height.toFloat()
                    val minX = -(scaleFactor - 1f) * w
                    val minY = -(scaleFactor - 1f) * h

                    scroller.fling(
                        translateX.toInt(), translateY.toInt(),
                        vx.toInt(), vy.toInt(),
                        minX.toInt(), 0,
                        minY.toInt(), 0
                    )
                    postOnAnimation(flingRunnable)
                }

                velocityTracker?.recycle()
                velocityTracker = null
                activePointerId = -1

                if (scaleFactor <= 1.05f) {
                    performClick()
                }
            }
            MotionEvent.ACTION_CANCEL -> {
                velocityTracker?.recycle()
                velocityTracker = null
                activePointerId = -1
            }
        }

        if (scaleFactor > 1.05f || ev.pointerCount > 1) {
            return true
        }

        return super.onTouchEvent(ev)
    }

    override fun performClick(): Boolean {
        return super.performClick()
    }

    private fun limitTranslation() {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val minX = -(scaleFactor - 1f) * w
        val minY = -(scaleFactor - 1f) * h

        translateX = translateX.coerceIn(minX, 0f)
        translateY = translateY.coerceIn(minY, 0f)
    }

    override fun dispatchDraw(canvas: Canvas) {
        canvas.save()
        canvas.translate(translateX, translateY)
        canvas.scale(scaleFactor, scaleFactor)
        super.dispatchDraw(canvas)
        canvas.restore()
    }

    private inner class ScaleListener : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            val factor = detector.scaleFactor
            val oldScale = scaleFactor
            scaleFactor = (scaleFactor * factor).coerceIn(minScaleFactor, maxScaleFactor)

            val actualFactor = scaleFactor / oldScale
            val fx = detector.focusX
            val fy = detector.focusY

            translateX = fx - actualFactor * (fx - translateX)
            translateY = fy - actualFactor * (fy - translateY)

            limitTranslation()
            postInvalidateOnAnimation()
            return true
        }
    }

    private inner class GestureListener : GestureDetector.SimpleOnGestureListener() {
        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            onSingleTapListener?.invoke()
            return true
        }

        override fun onDoubleTap(e: MotionEvent): Boolean {
            scroller.forceFinished(true)
            if (scaleFactor > 1.15f) {
                resetZoom()
            } else {
                val targetScale = 3.0f
                val fx = e.x
                val fy = e.y
                val actualFactor = targetScale / scaleFactor
                scaleFactor = targetScale

                translateX = fx - actualFactor * (fx - translateX)
                translateY = fy - actualFactor * (fy - translateY)

                limitTranslation()
                postInvalidateOnAnimation()
            }
            return true
        }
    }
}