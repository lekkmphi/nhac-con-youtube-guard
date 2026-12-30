package com.ytguard.mobile

import android.content.Context
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.content.res.ColorStateList
import android.os.Build
import android.view.*
import android.widget.*
import kotlin.math.*

const val TAG = "YTGuardMobile"
const val mint = 0xff76ecd0.toInt()
const val gold = 0xffffd67c.toInt()
const val soft = 0xffb1cbd9.toInt()
const val ink = 0xff092338.toInt()
const val tile = 0xff16364a.toInt()
const val edge = 0xff295063.toInt()
const val warning = 0xffffae97.toInt()

fun Context.dp(n: Int) = (n * resources.displayMetrics.density).roundToInt()
fun Context.shape(fill: Int, r: Int = 18, stroke: Int = 0) = GradientDrawable().apply {
    cornerRadius = dp(r).toFloat()
    setColor(fill)
    if (stroke != 0) setStroke(dp(1), stroke)
}
fun View.pad(x: Int, y: Int = x) = setPadding(context.dp(x), context.dp(y), context.dp(x), context.dp(y))
fun View.touch(action: () -> Unit) {
    isFocusable = true
    val mask = context.shape(-1)
    foreground = RippleDrawable(ColorStateList.valueOf(0x33ffffff), null, mask)
    setOnClickListener { action() }
}
fun LinearLayout.put(v: View, top: Int = 0, w: Int = -1, h: Int = -2, weight: Float = 0f) {
    addView(v, LinearLayout.LayoutParams(w, h, weight).apply { topMargin = context.dp(top) })
}
fun LinearLayout.box(top: Int = 0, row: Boolean = false, weight: Float = 0f) =
    LinearLayout(context).also {
        it.orientation = if (row) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
        it.gravity = Gravity.CENTER_VERTICAL
        put(it, top, if (weight > 0) 0 else -1, weight = weight)
    }

fun LinearLayout.text(s: String, size: Int = 16, color: Int = -1, top: Int = 0,
                      bold: Boolean = false, center: Boolean = false, weight: Float = 0f) =
    TextView(context).also {
        it.text = s
        it.textSize = size.toFloat()
        it.setTextColor(color)
        it.includeFontPadding = false
        if (bold) it.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        if (center) it.gravity = Gravity.CENTER
        put(it, top, if (weight != 0f) 0 else if (orientation == LinearLayout.HORIZONTAL) -2 else -1, weight = weight)
    }
fun LinearLayout.button(label: String, fill: Int = tile, top: Int = 10, action: () -> Unit): TextView {
    val b = text(label, 16, if (fill == tile) -1 else ink, top, true, true,
        if (orientation == LinearLayout.HORIZONTAL) 1f else 0f)
    b.background = context.shape(fill, 16, if (fill == tile) edge else 0)
    b.minHeight = context.dp(52)
    b.pad(9, 9)
    b.touch(action)
    return b
}
fun LinearLayout.gap(width: Int = 10) = put(Space(context), w = context.dp(width), h = 1)

fun LinearLayout.item(title: String, value: String, icon: Int = 0, selected: Boolean = false,
                      click: (() -> Unit)? = null) {
    box(9, row = true).apply {
        isSelected = selected
        background = if (selected) context.shape(0xff164a50.toInt(), 16, mint) else context.shape(tile, 16, edge)
        minimumHeight = context.dp(64)
        pad(15, 13)
        if (icon != 0) {
            put(ImageView(context).apply { setImageResource(icon); setColorFilter(mint) },
                w = context.dp(23), h = context.dp(23))
            gap(13)
        }
        box(weight = 1f).apply {
            text(title, 16, -1, bold = true)
            if (value.isNotEmpty()) text(value, 14, soft, 4)
        }
        if (click != null) {
            gap()
            text("›", 24, mint)
            contentDescription = "$title, $value"
            touch(click)
        }
    }
}

class Sheet(val ctx: Context) {
    val root = LayoutInflater.from(ctx).inflate(R.layout.page, FrameLayout(ctx), false) as ScrollView
    val outer = root.findViewById<LinearLayout>(R.id.content)
    val width = ctx.resources.configuration.screenWidthDp
    val height = ctx.resources.configuration.screenHeightDp
    val compact = height < 480
    val wide = width >= 680
    val main = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
        val max = if (wide) 960 else 520
        outer.addView(this, minOf(ctx.dp(max), ctx.dp(width) - ctx.dp(if (wide) 64 else 36)), -2)
    }
    init {
        outer.pad(0, if (compact) 8 else 18)
        if (Build.VERSION.SDK_INT >= 30) root.setOnApplyWindowInsetsListener { v, insets ->
            val p = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
            v.setPadding(p.left, p.top, p.right, p.bottom)
            main.layoutParams.width = minOf(ctx.dp(if (wide) 960 else 520),
                ctx.dp(width) - p.left - p.right - ctx.dp(if (wide) 64 else 36))
            insets
        }
    }
    fun hero(lock: Boolean = false): Pair<LinearLayout, Dial> {
        outer.gravity = Gravity.CENTER
        val side = wide && width > height
        val group = main.box(if (compact) 2 else 10, row = side)
        if (!side && wide) {
            (group.layoutParams as LinearLayout.LayoutParams).apply {
                width = ctx.dp(510)
                gravity = Gravity.CENTER_HORIZONTAL
            }
        }
        val art = Dial(ctx, lock)
        val size = if (side) minOf(width * 40 / 100, 394, max(210, height - 116))
            else minOf(width - 60, (height * 0.33).toInt(), 425)
        group.put(art, w = if (side) ctx.dp(size) else -1, h = ctx.dp(size))
        if (side) group.gap(30)
        return group.box(if (side) 0 else 6, weight = if (side) 1f else 0f) to art
    }
}

class Dial @JvmOverloads constructor(ctx: Context, lock: Boolean = false) : View(ctx) {
    private val image = requireNotNull(ctx.getDrawable(if (lock) R.drawable.officer_clock else R.drawable.officer_board))
    private val pen = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ring = RectF(-132f, -132f, 132f, 132f)
    var fraction = 1f
        set(value) { field = value.coerceIn(0f,1f); invalidate() }
    override fun onDraw(c: Canvas) {
        val unit = min(width, height) / 300f
        c.translate(width / 2f, height / 2f)
        c.scale(unit,unit)
        pen.style = Paint.Style.FILL
        pen.color = 0xff123e52.toInt()
        c.drawCircle(0f,0f,122f,pen)
        pen.style = Paint.Style.STROKE
        pen.strokeCap = Paint.Cap.ROUND
        pen.strokeWidth = 9f
        pen.color = 0xff28576a.toInt()
        c.drawOval(ring,pen)
        pen.color = if (fraction <= .1f) warning else mint
        c.drawArc(ring, -90f, fraction * 360, false, pen)
        pen.strokeWidth = 2f
        repeat(60) { i ->
            pen.color = if (i % 5 == 0) gold else 0x5588eee0
            c.drawLine(0f, -142f, 0f, if (i % 5 == 0) -148f else -143f, pen)
            c.rotate(6f)
        }
        image.setBounds(-116, -116,116,116)
        image.draw(c)
    }
}

fun LinearLayout.padCode(store: Store, accepted: () -> Unit) {
    val status = text(context.getString(R.string.enter_pin), 15, soft, 10, center = true)
    val dots = text("○  ○  ○  ○", 27, mint, 8, true, true)
    var pin = ""
    val tick = object : Runnable {
        override fun run() {
            val left = store.lockedSeconds
            if (left > 0) {
                status.text = resources.getQuantityString(R.plurals.retry, left, left)
                status.postDelayed(this, 1000)
            } else status.setText(R.string.enter_pin)
        }
    }
    if (store.lockedSeconds > 0) tick.run()
    for (line in listOf("123", "456", "789", "⌫0✓")) {
        val row = box(row = true)
        for ((j, ch) in line.withIndex()) {
            if (j > 0) row.gap()
            row.button(if (ch == '✓') "OK" else ch.toString(), if (ch == '✓') gold else tile, 8) {
                if (store.lockedSeconds > 0) return@button
                when (ch) {
                    '⌫' -> pin = pin.dropLast(1)
                    '✓' -> if (pin.length == 4) {
                        val correct = store.verify(pin)
                        pin = ""
                        if (correct) accepted()
                        else if (store.lockedSeconds > 0) tick.run()
                        else status.setText(R.string.wrong_pin)
                    }
                    else -> if (pin.length < 4) pin += ch
                }
                dots.text = (0..3).joinToString("  ") { if (it < pin.length) "●" else "○" }
            }.apply {
                textSize = 21f
                if (ch == '⌫') contentDescription = "Xóa một số"
            }
        }
    }
}
