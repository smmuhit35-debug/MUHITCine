package com.lagradost.cloudstream3.ui.search

import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.isVisible
import com.lagradost.cloudstream3.R
import com.lagradost.cloudstream3.databinding.FragmentSearchBinding

/** The TV layout keeps the physical keyboard and voice actions available. */
internal fun FragmentSearchBinding.bindCineKeyboard() {
    val field = mainSearch.findViewById<android.widget.EditText>(androidx.appcompat.R.id.search_src_text)
    field?.showSoftInputOnFocus = false
    val context = root.context
    fun dp(n: Int) = (n * root.resources.displayMetrics.density + 0.5f).toInt()
    val keys = ('a'..'z').map { it.toString() } + ('0'..'9').map { it.toString() } +
        listOf("␣", "⌫", "×", "⌕")
    cineKeyboard.removeAllViews()
    val buttons = mutableListOf<TextView>()
    keys.chunked(8).forEachIndexed { row, letters ->
        val line = LinearLayout(context)
        cineKeyboard.addView(line, -1, -2)
        letters.forEachIndexed { col, label ->
            val key = TextView(context).apply {
                id = if (row == 0 && col == 0) R.id.cine_first_key else View.generateViewId()
                gravity = Gravity.CENTER
                isFocusable = true
                text = label
                textSize = if (label == "⌕") 22f else 16f
                setTextColor(0xfffcf7ff.toInt())
                setBackgroundResource(R.drawable.cine_key)
                contentDescription = when (label) {
                    "␣" -> context.getString(R.string.cine_space)
                    "⌫" -> context.getString(R.string.cine_delete)
                    "×" -> context.getString(R.string.cine_clear)
                    "⌕" -> context.getString(R.string.title_search)
                    else -> label
                }
                setOnClickListener {
                    val q = mainSearch.query.toString()
                    when (label) {
                        "⌕" -> mainSearch.setQuery(q.trim(), true)
                        "×" -> mainSearch.setQuery("", false)
                        "⌫" -> mainSearch.setQuery(if (q.isEmpty()) q else q.substring(0, q.offsetByCodePoints(q.length,-1)), false)
                        else -> mainSearch.setQuery(q + if (label == "␣") " " else label, false)
                    }
                    requestFocus()
                }
                setOnKeyListener { _, code, event ->
                    if (code == KeyEvent.KEYCODE_DPAD_RIGHT && col == 7 && event.action == KeyEvent.ACTION_DOWN) {
                        val list = listOf(searchSuggestionsRecycler, searchHistoryRecycler, searchAutofitResults, searchMasterRecycler)
                            .firstOrNull { it.isVisible && it.childCount > 0 }
                        list?.getChildAt(0)?.requestFocus() == true || cineHistory.requestFocus()
                    } else false
                }
            }
            buttons.add(key)
            line.addView(key, LinearLayout.LayoutParams(0, dp(42), 1f).apply { setMargins(dp(2),dp(3),dp(2),dp(3)) })
        }
    }
    buttons.forEachIndexed { i, b ->
        b.nextFocusLeftId = buttons[if (i % 8 == 0) i else i - 1].id
        if (i % 8 < 7) b.nextFocusRightId = buttons[i+1].id
        b.nextFocusDownId = buttons.getOrNull(i+8)?.id ?: b.id
        b.nextFocusUpId = buttons.getOrNull(i-8)?.id ?: mainSearch.id
    }
    cineHistory.nextFocusLeftId = buttons[7].id
    mainSearch.nextFocusDownId = buttons.first().id
    field?.nextFocusDownId = buttons.first().id
    field?.nextFocusRightId = voiceSearch.id
    searchFilter.nextFocusDownId = buttons[7].id
    voiceSearch.nextFocusDownId = buttons[6].id
}
