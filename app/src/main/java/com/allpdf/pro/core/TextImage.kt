package com.allpdf.pro.core

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.tom_roush.pdfbox.pdmodel.font.PDFont

/**
 * Complex scripts (Bangla, Devanagari, Arabic, Thai…) need glyph shaping that PDFBox can't do.
 * Such text is laid out by Android's own text engine and embedded as a high-resolution image.
 */
object TextImage {
    fun needsShaping(text: String, font: PDFont?): Boolean {
        if (text.any { val c = it.code; c in 0x0590..0x0FFF || c in 0x1000..0x109F || c in 0x1780..0x17FF || c in 0xA8E0..0xA8FF }) return true
        return font != null && Pdf.encodable(font, text) != text
    }

    /** Renders [text] at [sizePt] with [pxPerPt] supersampling. Returns bitmap; its size in points = px / pxPerPt. */
    fun render(text: String, sizePt: Float, color: Int, bold: Boolean, pxPerPt: Float = 5f): Bitmap {
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            this.color = color; textSize = sizePt * pxPerPt
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }
        val width = text.split('\n').maxOf { p.measureText(it) }.toInt().coerceIn(1, 12000) + 4
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, p, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL).setLineSpacing(0f, 1.2f).setIncludePad(true).build()
        val h = layout.height.coerceIn(1, 12000)
        val bmp = Bitmap.createBitmap(width, h, Bitmap.Config.ARGB_8888)
        layout.draw(Canvas(bmp))
        return bmp
    }
}
