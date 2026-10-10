package com.simulafin

import android.content.Context
import android.graphics.Matrix
import android.graphics.RectF
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatImageView

/** Encuadra el logo sin modificar el archivo original ni deformar la imagen. */
class HeaderLogoView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : AppCompatImageView(context, attrs) {
    init { scaleType = ScaleType.MATRIX }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val image = drawable ?: return
        val iw = image.intrinsicWidth.toFloat()
        val ih = image.intrinsicHeight.toFloat()
        val logoArea = RectF(iw * 0.345f, ih * 0.345f, iw * 0.655f, ih * 0.505f)
        imageMatrix = Matrix().apply {
            setRectToRect(logoArea, RectF(0f, 0f, w.toFloat(), h.toFloat()), Matrix.ScaleToFit.CENTER)
        }
    }
}
