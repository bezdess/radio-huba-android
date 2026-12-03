package audio.glinki.fmradio.playback

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import androidx.core.graphics.createBitmap
import kotlin.math.cos
import kotlin.math.sin

/**
 * Colour artwork for the MediaSession / shade player.
 * Variant 33 Dial on the Neon Ink FAV gradient, mark at 60% of the tile
 * (same proportion as the 1.1.4 launcher visible adaptive mask).
 */
object Artwork {
    // Original Dial on a 108 unit canvas: ring r=32, stroke=7, outer=71, centre 54,54.
    private const val SRC_OUTER = 71f
    private const val SRC_RADIUS = 32f
    private const val SRC_STROKE = 7f
    private const val SRC_CX = 54f
    private const val MARK_FRAC = 0.60f

    fun radioMark(size: Int = 256): Bitmap {
        val bmp = createBitmap(size, size)
        val c = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val sz = size.toFloat()

        paint.shader = neonInkGradient(sz)
        val corner = sz * 0.18f
        c.drawRoundRect(RectF(0f, 0f, sz, sz), corner, corner, paint)
        paint.shader = null

        val scale = sz * MARK_FRAC / SRC_OUTER
        val cx = sz / 2f
        val cy = sz / 2f
        fun X(x: Float) = cx + (x - SRC_CX) * scale
        fun Y(y: Float) = cy + (y - SRC_CX) * scale

        val ringR = SRC_RADIUS * scale
        val stroke = SRC_STROKE * scale
        paint.strokeWidth = stroke
        paint.strokeCap = Paint.Cap.BUTT
        paint.strokeJoin = Paint.Join.MITER
        paint.style = Paint.Style.STROKE

        val oval = RectF(cx - ringR, cy - ringR, cx + ringR, cy + ringR)
        // Open ring: 56° gap at 12 o'clock. Angles: 0° = 3 o'clock, clockwise.
        paint.color = 0xFF7AF4F0.toInt()
        c.drawArc(oval, 298f, 304f, false, paint)
        paint.color = 0xFFFF4EB8.toInt()
        c.drawArc(oval, 258f, 24f, false, paint)

        paint.style = Paint.Style.FILL
        paint.color = 0xFF7AF4F0.toInt()
        fun chevron(yTop: Float, yBot: Float, halfW: Float, thick: Float) {
            val h = yBot - yTop
            val iw = halfW - thick * halfW / h
            val path = Path()
            path.moveTo(X(54f - halfW), Y(yBot))
            path.lineTo(X(54f), Y(yTop))
            path.lineTo(X(54f + halfW), Y(yBot))
            path.lineTo(X(54f + iw), Y(yBot))
            path.lineTo(X(54f), Y(yTop + thick))
            path.lineTo(X(54f - iw), Y(yBot))
            path.close()
            c.drawPath(path, paint)
        }
        chevron(34f, 50f, 14f, 8f)
        chevron(54f, 74f, 22f, 9f)
        return bmp
    }

    /** 115° Neon Ink FAV gradient, same stops as the launcher background. */
    private fun neonInkGradient(size: Float): LinearGradient {
        val angle = Math.toRadians(115.0)
        val dx = sin(angle).toFloat()
        val dy = (-cos(angle)).toFloat()
        val corners = floatArrayOf(0f, 0f, size, 0f, 0f, size, size, size)
        var pmin = Float.POSITIVE_INFINITY
        var pmax = Float.NEGATIVE_INFINITY
        var i = 0
        while (i < corners.size) {
            val p = corners[i] * dx + corners[i + 1] * dy
            if (p < pmin) pmin = p
            if (p > pmax) pmax = p
            i += 2
        }
        return LinearGradient(
            dx * pmin, dy * pmin, dx * pmax, dy * pmax,
            intArrayOf(0xFF181028.toInt(), 0xFF3A1450.toInt(), 0xFF1C1434.toInt()),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP,
        )
    }
}
