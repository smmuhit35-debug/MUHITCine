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
        val brandLogo = android.widget.ImageView(context).apply {
            setImageResource(R.drawable.muhit_mark)
            contentDescription = context.getString(R.string.app_name)
            scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
            importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_YES
        }
        addView(brandLogo, LinearLayout.LayoutParams(dp(44), dp(44)).apply {
            marginEnd = dp(8)
        })
        addView(android.widget.TextView(context).apply {
            text = "MUHITCińe"
            setTextColor(0xfff4f4f6.toInt())
            textSize = 17f
            includeFontPadding = false
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }, LinearLayout.LayoutParams(0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        shortcut(R.drawable.netflix_download, R.string.title_downloads, R.id.navigation_downloads)
        shortcut(R.drawable.settings_icon_selector, R.string.title_settings, R.id.navigation_settings)
    }

    private fun shortcut(icon: Int, label: Int, destination: Int) {
        addView(ImageButton(context).apply {
            contentDescription = context.getString(label)
            setImageResource(icon)
            setColorFilter(0xfff4f4f6.toInt())
            val ripple = android.util.TypedValue()
            context.theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true)
            setBackgroundResource(R.drawable.cine_action)
            setOnClickListener { it.findNavController().navigate(destination) }
        }, LinearLayout.LayoutParams(dp(46), dp(46)).apply { marginStart = dp(7) })
    }
}

/** Keep the accent aligned to the actual item bounds, including RTL and rotation. */
internal fun attachPhoneIndicator(
    bar: com.google.android.material.bottomnavigation.BottomNavigationView,
    controller: androidx.navigation.NavController
) {
    bar.isItemHorizontalTranslationEnabled = false
    bar.isItemActiveIndicatorEnabled = false
    val thickness = (3 * bar.resources.displayMetrics.density).toInt()
    val line = android.graphics.drawable.GradientDrawable().apply {
        setColor(0xffDE9FFF.toInt())
        cornerRadius = thickness.toFloat()
    }
    bar.overlay.add(line)
    var anim: android.animation.ValueAnimator? = null
    fun align(id: Int, animate: Boolean) {
        val item = bar.findViewById<android.view.View>(id) ?: return
        val rect = android.graphics.Rect()
        item.getDrawingRect(rect)
        bar.offsetDescendantRectToMyCoords(item, rect)
        if (rect.width() == 0) return
        anim?.cancel()
        val from = line.bounds.left
        if (!animate || line.bounds.isEmpty || from == rect.left) {
            line.setBounds(rect.left, 0, rect.right, thickness)
            return
        }
        anim = android.animation.ValueAnimator.ofInt(from, rect.left).apply {
            duration = 550
            interpolator = android.view.animation.OvershootInterpolator(1.4f)
            addUpdateListener {
                val x = it.animatedValue as Int
                line.setBounds(x, 0, x + rect.width(), thickness)
            }
            start()
        }
    }
    bar.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
        align(bar.selectedItemId, false)
    }
    controller.addOnDestinationChangedListener { _, dest, _ ->
        bar.post { align(dest.id, true) }
    }
}

internal fun android.view.View.enterPhoneScreen() {
    val scale = 0.97f
    scaleX = scale
    scaleY = scale
    alpha = 0f
    translationY = 18f * resources.displayMetrics.density
    animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
        .setInterpolator(android.view.animation.OvershootInterpolator(1.35f))
        .setDuration(550L).start()
}
