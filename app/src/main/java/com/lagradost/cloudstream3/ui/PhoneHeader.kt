package com.lagradost.cloudstream3.ui

import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.navigation.findNavController
import com.lagradost.cloudstream3.R

/** Shortcuts for the destinations moved off the phone tab bar. */
class PhoneHeader(context: Context, attrs: AttributeSet?) : LinearLayout(context, attrs) {
    private fun dp(n: Int) = (n * resources.displayMetrics.density + 0.5f).toInt()

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPaddingRelative(dp(18), 0, dp(8), 0)
        addView(android.widget.TextView(context).apply {
            text = android.text.SpannableString("MUHITCińe").apply {
                setSpan(android.text.style.ForegroundColorSpan(0xff8BE9FF.toInt()), 5, length, 0)
            }
            typeface = android.graphics.Typeface.SERIF
            maxLines = 1
            setTextColor(0xfff4f4f6.toInt())
            textSize = 19f
            includeFontPadding = false
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }, LinearLayout.LayoutParams(0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val source = android.widget.TextView(context).apply {
            id = R.id.cine_header_source
            visibility = android.view.View.GONE
            gravity = Gravity.CENTER
            setPadding(dp(12), 0, dp(12), 0)
            setBackgroundResource(R.drawable.cine_disc)
            maxWidth = dp(116)
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            setTextColor(android.graphics.Color.WHITE)
            textSize = 12f
        }
        addView(source, LinearLayout.LayoutParams(-2, dp(42)))
        shortcut(R.drawable.netflix_download, R.string.title_downloads, R.id.navigation_downloads)
        shortcut(R.drawable.settings_icon_selector, R.string.title_settings, R.id.navigation_settings)
    }

    private fun shortcut(icon: Int, label: Int, destination: Int) {
        addView(ImageButton(context).apply {
            contentDescription = context.getString(label)
            setImageResource(icon)
            setColorFilter(0xfff4f4f6.toInt())
            setBackgroundResource(R.drawable.cine_action)
            setOnClickListener { it.findNavController().navigate(destination) }
        }, LinearLayout.LayoutParams(dp(43), dp(43)).apply { marginStart = dp(7) })
    }
}

/** Keep the accent aligned to the actual item bounds, including RTL and rotation. */
internal fun attachPhoneIndicator(
    bar: com.google.android.material.bottomnavigation.BottomNavigationView,
    controller: androidx.navigation.NavController
) {
    bar.isItemHorizontalTranslationEnabled = false
    bar.isItemActiveIndicatorEnabled = false
    val density = bar.resources.displayMetrics.density
    fun highlight(id: Int) {
        for (index in 0 until bar.menu.size()) {
            val item = bar.menu.getItem(index)
            bar.findViewById<android.view.View>(item.itemId)?.apply {
                if (item.itemId == id) setBackgroundResource(R.drawable.cine_active)
                else background = null
            }
        }
    }
    bar.setPadding((6*density).toInt(), (4*density).toInt(), (6*density).toInt(), (4*density).toInt())
    controller.addOnDestinationChangedListener { _, _, _ -> bar.post { highlight(bar.selectedItemId) } }
    bar.post { highlight(bar.selectedItemId) }
}

internal fun android.view.View.enterPhoneScreen() {
    val scale = 0.97f
    scaleX = scale
    scaleY = scale
    alpha = 0f
    translationY = 18f * resources.displayMetrics.density
    animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
        .setInterpolator(android.view.animation.OvershootInterpolator(1.35f))
        .setDuration(240L).start()
}
