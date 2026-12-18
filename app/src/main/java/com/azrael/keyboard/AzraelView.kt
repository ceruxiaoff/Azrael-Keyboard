package com.azrael.keyboard

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.*
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.view.HapticFeedbackConstants

private data class K(val label: String, val code: String, val w: Float, val hint: String? = null,
                     var r: RectF = RectF(), val icon: Int = 0)

@SuppressLint("ViewConstructor")
class AzraelView(ctx: Context, private val send: (String) -> Unit) : View(ctx) {
    private val red = Color.rgb(255, 59, 59)
    private val spaceBmp = BitmapFactory.decodeResource(resources, R.drawable.space_logo)
    private val bgBmp = BitmapFactory.decodeResource(resources, R.drawable.bg_logo)
    private val bgP = Paint(Paint.FILTER_BITMAP_FLAG).apply { alpha = 235 }
    private val enterBmp = BitmapFactory.decodeResource(resources, R.drawable.enter_logo)

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(14, 10, 10) }
    private val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3f; color = Color.rgb(120, 20, 20) }
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 4f; color = red; setShadowLayer(14f, 0f, 0f, red) }
    private val txt = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Typeface.create("sans-serif", Typeface.NORMAL); color = red; textAlign = Paint.Align.CENTER; setShadowLayer(8f, 0f, 0f, red) }
    private val hintP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 150, 150); textAlign = Paint.Align.RIGHT }
    private val bmpP = Paint(Paint.FILTER_BITMAP_FLAG)

    private var caps = false
    private var symbols = false
    private val tools = listOf("▦" to "", "👕" to "", "☺" to "😊", "GIF" to "", "📋" to "", "文A" to "", "⚙" to "SETTINGS", "🎤" to "")
    private var rows: List<List<K>> = emptyList()
    private var pressed: K? = null
    private val handler = Handler(Looper.getMainLooper())
    private var longDone = false

    init { setLayerType(LAYER_TYPE_SOFTWARE, null); build() }

    private fun build() {
        val l = "AZERTYUIOP".map { K(it.toString(), it.toString(), 1f, "1234567890"["AZERTYUIOP".indexOf(it)].toString()) }
        val r2 = "QSDFGHJKLM".map { K(it.toString(), it.toString(), 1f) }
        val r3 = listOf(K("⇧", "SHIFT", 1.5f)) + "WXCVBN'".map { K(it.toString(), it.toString(), 1f) } + K("⌫", "DEL", 1.5f)
        val b = listOf(K("?123", "SYM", 1.4f), K("☺", "😊", 1f), K(",", ",", 1f), K("", "SPACE", 5.2f), K(".", ".", 1f), K("", "ENTER", 1.8f))
        val s1 = "1234567890".map { K(it.toString(), it.toString(), 1f) }
        val s2 = listOf("@", "#", "€", "_", "&", "-", "+", "(", ")", "/").map { K(it, it, 1f) }
        val s3 = listOf(K("⇧", "SHIFT", 1.5f)) + listOf("*", "\"", "'", ":", ";", "!", "?").map { K(it, it, 1f) } + K("⌫", "DEL", 1.5f)
        val sb = listOf(K("ABC", "SYM", 1.4f), K("☺", "😊", 1f), K(",", ",", 1f), K("", "SPACE", 5.2f), K(".", ".", 1f), K("", "ENTER", 1.8f))
        rows = if (symbols) listOf(s1, s2, s3, sb) else listOf(l, r2, r3, b)
    }

    override fun onMeasure(w: Int, h: Int) {
        val width = MeasureSpec.getSize(w)
        setMeasuredDimension(width, (width * 0.85f).toInt())
    }

    private fun layoutKeys() {
        val gap = width * 0.012f
        val toolH = height * 0.12f
        val rowH = (height - toolH - gap * 5) / 4f
        rows.forEachIndexed { i, row ->
            val total = row.sumOf { it.w.toDouble() }.toFloat()
            val unit = (width - gap * (row.size + 1)) / total
            var x = gap
            val y = toolH + gap + i * (rowH + gap)
            row.forEach { k -> k.r = RectF(x, y, x + unit * k.w, y + rowH); x += unit * k.w + gap }
        }
    }

    private fun keyPath(r: RectF): Path {
        val c = r.height() * 0.14f
        return Path().apply {
            moveTo(r.left + c, r.top); lineTo(r.right - c, r.top); lineTo(r.right, r.top + c)
            lineTo(r.right, r.bottom - c); lineTo(r.right - c, r.bottom); lineTo(r.left + c, r.bottom)
            lineTo(r.left, r.bottom - c); lineTo(r.left, r.top + c); close()
        }
    }

    override fun onDraw(c: Canvas) {
        c.drawColor(Color.BLACK)
        layoutKeys()
        // logo en fond, centré derrière les touches
        val bw = width * 0.70f
        val bh = bw * bgBmp.height / bgBmp.width
        val cx = width / 2f
        val cy = height * 0.12f + (height * 0.88f) / 2f
        c.drawBitmap(bgBmp, null, RectF(cx - bw / 2, cy - bh / 2, cx + bw / 2, cy + bh / 2), bgP)
        val toolH = height * 0.12f
        txt.textSize = toolH * 0.45f
        val tw = width / tools.size.toFloat()
        tools.forEachIndexed { i, t -> c.drawText(t.first, tw * i + tw / 2, toolH * 0.68f, txt) }
        c.drawLine(0f, toolH, width.toFloat(), toolH, glow)

        rows.forEach { row -> row.forEach { k ->
            val p = keyPath(k.r)
            fill.color = if (k === pressed) Color.argb(230, 90, 10, 10) else Color.argb(150, 10, 6, 6)
            c.drawPath(p, fill); c.drawPath(p, edge)
            // reflet rouge en bas de la touche
            c.drawLine(k.r.left + 6, k.r.bottom, k.r.right - 6, k.r.bottom, glow)
            when (k.code) {
                "SPACE" -> c.drawBitmap(spaceBmp, null, k.r, bmpP)
                "ENTER" -> c.drawBitmap(enterBmp, null, k.r, bmpP)
                else -> {
                    txt.textSize = k.r.height() * (if (k.label.length > 1) 0.30f else 0.42f)
                    val lab = if (caps || k.label.length > 1) k.label else k.label.lowercase()
                    val shown = k.label
                    c.drawText(shown, k.r.centerX(), k.r.centerY() + txt.textSize * 0.35f, txt)
                    k.hint?.let { hintP.textSize = k.r.height() * 0.18f; c.drawText(it, k.r.right - 10, k.r.top + hintP.textSize + 6, hintP) }
                }
            }
        } }
    }

    private fun hit(x: Float, y: Float): K? = rows.flatten().firstOrNull { it.r.contains(x, y) }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.action) {
            MotionEvent.ACTION_DOWN -> {
                if (e.y < height * 0.12f) {
                    val i = (e.x / (width / tools.size)).toInt().coerceIn(0, tools.size - 1)
                    val code = tools[i].second
                    if (code.isNotEmpty()) send(code)
                    performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); return true
                }
                pressed = hit(e.x, e.y); longDone = false
                pressed?.let { k ->
                    performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    if (k.hint != null) handler.postDelayed({ longDone = true; send(k.hint); invalidate() }, 400)
                }
                invalidate()
            }
            MotionEvent.ACTION_UP -> {
                handler.removeCallbacksAndMessages(null)
                val k = pressed; pressed = null
                if (k != null && !longDone && k.r.contains(e.x, e.y)) press(k)
                invalidate()
            }
            MotionEvent.ACTION_CANCEL -> { handler.removeCallbacksAndMessages(null); pressed = null; invalidate() }
        }
        return true
    }

    private fun press(k: K) {
        when (k.code) {
            "SHIFT" -> { caps = !caps }
            "SYM" -> { symbols = !symbols; build() }
            "DEL", "ENTER", "SPACE" -> send(k.code)
            else -> { send(if (caps && !symbols) k.code.uppercase() else if (symbols) k.code else k.code.lowercase())
                      if (caps) caps = false }
        }
    }
}
