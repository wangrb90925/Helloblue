package com.cloudtenlabs.helloblue.libraries.spotlight.shape

import android.animation.TimeInterpolator
import android.content.res.Resources
import android.graphics.*
import android.view.animation.DecelerateInterpolator
import java.util.concurrent.TimeUnit

/**
 * [Shape] of RoundedRectangle with customizable height, width, and radius.
 */
class RoundedRectangle @JvmOverloads constructor(
    private val height: Float,
    private val width: Float,
    private val radius: Float,
    override val duration: Long = DEFAULT_DURATION,
    override val interpolator: TimeInterpolator = DEFAULT_INTERPOLATOR,
    override val text : String
) : Shape {

  override fun draw(canvas: Canvas, point: PointF, value: Float, paint: Paint) {
    val halfWidth = width / 2 * value
    val halfHeight = height / 2 * value
    val left = point.x - halfWidth
    val top = point.y - halfHeight
    val right = point.x + halfWidth
    val bottom = point.y + halfHeight
    val rect = RectF(left, top, right, bottom)
    canvas.drawRoundRect(rect, radius, radius, paint)

      val textPaint = Paint()
      textPaint.color = Color.WHITE
      textPaint.textSize = 20* Resources.getSystem().displayMetrics.density
      val bounds = Rect()
      textPaint.getTextBounds(text, 0, text.length, bounds)

      canvas.drawText(text, left - textPaint.measureText(text) - 20, point.y + bounds.height()/2,textPaint)
  }

  companion object {

    val DEFAULT_DURATION = TimeUnit.MILLISECONDS.toMillis(500)

    val DEFAULT_INTERPOLATOR = DecelerateInterpolator(2f)
  }
}

