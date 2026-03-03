package com.cloudtenlabs.helloblue.libraries.spotlight.shape

import android.animation.TimeInterpolator
import android.content.res.Resources
import android.graphics.*
import android.view.animation.DecelerateInterpolator
import java.util.concurrent.TimeUnit

/**
 * [Shape] of Circle with customizable radius.
 */
class Circle @JvmOverloads constructor(
    private val radius: Float,
    override val duration: Long = DEFAULT_DURATION,
    override val interpolator: TimeInterpolator = DEFAULT_INTERPOLATOR,
    override val text: String
) : Shape {

  override fun draw(canvas: Canvas, point: PointF, value: Float, paint: Paint) {
    canvas.drawCircle(point.x, point.y, value * radius, paint)

      val textPaint = Paint()
      textPaint.color = Color.WHITE
      textPaint.textSize = 20*Resources.getSystem().displayMetrics.density
      val bounds = Rect()
      textPaint.getTextBounds(text, 0, text.length, bounds)
      val height: Int = bounds.height()

      canvas.drawText(text, point.x - value * radius - textPaint.measureText(text) - 20, point.y + height/2,textPaint)
  }

  companion object {

    val DEFAULT_DURATION = TimeUnit.MILLISECONDS.toMillis(500)

    val DEFAULT_INTERPOLATOR = DecelerateInterpolator(2f)
  }
}
