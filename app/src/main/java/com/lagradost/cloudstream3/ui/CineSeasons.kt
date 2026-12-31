package com.lagradost.cloudstream3.ui

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

/** Values are provider season keys, never offsets in the visible strip. */
internal fun LinearLayout.showCineSeasons(
    seasons: List<Pair<String, Int>>, selected: Int?, onPick: (Int) -> Unit
) {
    removeAllViews()
    fun dp(v: Int) = (v * resources.displayMetrics.density + .5f).toInt()
    for ((title, key) in seasons) {
        val chip = TextView(context).apply applyChip@ {
            text = title
            tag = key
            gravity = Gravity.CENTER
            textSize = 13f
            isFocusable = true
            isSelected = key == selected
            setPadding(dp(16), 0, dp(16), 0)
            fun paint() {
                setTextColor(if (isFocused) Color.BLACK else Color.WHITE)
                background = GradientDrawable().apply {
                    cornerRadius = dp(22).toFloat()
                    setColor(when {
                        this@applyChip.isFocused -> Color.WHITE
                        this@applyChip.isSelected -> 0xff14604a.toInt()
                        else -> 0xff262b39.toInt()
                    })
                }
            }
            setOnFocusChangeListener { _, _ -> paint() }
            setOnClickListener { onPick(key) }
            paint()
            if (isSelected) post { requestRectangleOnScreen(android.graphics.Rect(0,0,width,height)) }
        }
        addView(chip, LinearLayout.LayoutParams(-2, dp(42)).apply {
            marginEnd = dp(7)
            topMargin = dp(4)
            bottomMargin = dp(4)
        })
    }
}

/** Preserve original generator indices across filtering, missing metadata and specials. */
internal fun <T : Any> seasonRows(items: List<T?>, season: (T) -> Int?): Map<Int?, List<IndexedValue<T>>> =
    items.mapIndexedNotNull { index, item -> item?.let { IndexedValue(index, it) } }
        .groupBy { season(it.value) }
