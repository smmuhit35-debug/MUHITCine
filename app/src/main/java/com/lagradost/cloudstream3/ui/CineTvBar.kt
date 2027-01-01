package com.lagradost.cloudstream3.ui

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.lagradost.cloudstream3.R

/** The physical TV remote drives the same navigation graph as the phone. */
class CineTvBar(context: Context, attrs: AttributeSet?) : LinearLayout(context, attrs) {
    private val tabs = linkedMapOf<Int, TextView>()
    private var active = R.id.navigation_home
    private var sourceAction: (() -> Unit)? = null
    private var sourceLabel: TextView? = null
    private val paintedStates = mutableMapOf<TextView, Pair<Boolean, Boolean>>()
    private fun dp(n: Int) = (n * resources.displayMetrics.density + 0.5f).toInt()

    private fun paintTab(label: TextView, selected: Boolean) {
        val focus = label.isFocused
        val state = selected to focus
        if (paintedStates[label] == state) return
        paintedStates[label] = state
        label.background = GradientDrawable().apply {
            cornerRadius = dp(22).toFloat()
            setColor(when {
                focus -> 0xff2FBF8F.toInt()
                label.tag == "profile" -> 0xff1F8F6C.toInt()
                selected -> 0x332FBF8F
                else -> Color.TRANSPARENT
            })
        }
        label.setTextColor(when {
            focus -> 0xff0E1424.toInt()
            selected -> Color.WHITE
            else -> 0xffA4A4B0.toInt()
        })
        val zoom = if (focus) 1.1f else 1f
        if (label.scaleX != zoom || label.scaleY != zoom) {
            label.animate().cancel()
            label.animate().scaleX(zoom).scaleY(zoom).setDuration(140).start()
        }
    }

    fun selectDestination(id: Int) {
        active = if (id == R.id.navigation_settings_plugins) R.id.navigation_settings_extensions else id
        tabs.forEach { (dest, label) ->
            label.isSelected = active == dest
            paintTab(label, label.isSelected)
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_DPAD_DOWN && event.action == KeyEvent.ACTION_DOWN) {
            return focusContent()
        }
        if (event.keyCode == KeyEvent.KEYCODE_DPAD_UP) return true
        if (event.keyCode == KeyEvent.KEYCODE_DPAD_CENTER || event.keyCode == KeyEvent.KEYCODE_ENTER ||
            event.keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER || event.keyCode == KeyEvent.KEYCODE_BUTTON_A) {
            if (event.action == KeyEvent.ACTION_UP && !event.isCanceled) focusedChild?.performClick()
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    fun focusActive(): Boolean = (tabs[active] ?: tabs[R.id.navigation_home])?.requestFocus() == true

    fun focusHome() = tabs[R.id.navigation_home]?.requestFocus() == true

    private fun focusContent(): Boolean {
        val host = rootView.findViewById<View>(R.id.nav_host_fragment) ?: return false
        val ids = when (active) {
            R.id.navigation_home -> listOf(R.id.cine_feature_play, R.id.home_preview_info_btt, R.id.home_change_api)
            R.id.navigation_search -> listOf(R.id.cine_first_key, R.id.main_search)
            else -> emptyList()
        }
        for (id in ids) {
            val target = host.findViewById<View>(id)
            if (target != null && target.isShown && target.requestFocus()) return true
        }
        return host.requestFocus(View.FOCUS_DOWN)
    }

    fun setSourceLabel(name: String) {
        sourceLabel?.text = "Source · $name"
    }

    fun connect(controller: NavController, account: () -> Unit, source: () -> Unit) {
        sourceAction = source
        removeAllViews()
        sourceLabel = null
        tabs.clear()
        paintedStates.clear()
        gravity = Gravity.CENTER_VERTICAL
        orientation = HORIZONTAL
        setPaddingRelative(dp(24), dp(2), dp(24), dp(2))
        setBackgroundResource(R.drawable.muhit_tabs)
        addView(TextView(context).apply {
            text = android.text.SpannableString("MUHIT\nCINE").apply {
                setSpan(android.text.style.ForegroundColorSpan(0xff2FBF8F.toInt()), 6, 10, 0)
            }
            setTextColor(Color.WHITE)
            textSize = 12f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }, LinearLayout.LayoutParams(dp(62), android.view.ViewGroup.LayoutParams.WRAP_CONTENT))
        fun tab(dest: Int, title: String, icon: Int = 0) {
            val label = TextView(context).apply {
                id = if (dest == R.id.navigation_home) R.id.cine_tv_home else View.generateViewId()
                gravity = Gravity.CENTER
                contentDescription = title
                textSize = 12f
                if (dest == View.NO_ID) {
                    tag = "profile"
                    text = "M"
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                } else if (icon == 0) text = title else {
                    val image = androidx.core.content.ContextCompat.getDrawable(context, icon)?.mutate()
                    image?.setTint(Color.WHITE)
                    image?.setBounds(0, 0, dp(16), dp(16))
                    setCompoundDrawables(image, null, null, null)
                    setPaddingRelative(dp(8), 0, 0, 0)
                }
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                isFocusable = true
                isFocusableInTouchMode = true
                setOnFocusChangeListener { _, has ->
                    compoundDrawables[0]?.setTint(if (has) Color.BLACK else Color.WHITE)
                    paintTab(this, active == dest)
                }
                setOnClickListener {
                    if (dest == View.NO_ID) {
                        account()
                    } else if (controller.currentDestination?.id != dest) {
                        val options = NavOptions.Builder()
                            .setLaunchSingleTop(true)
                            .setRestoreState(true)
                            .setPopUpTo(controller.graph.findStartDestination().id, false, true)
                            .build()
                        controller.navigate(dest, null, options)
                        post { if (isShown && controller.currentDestination?.id == dest) focusContent() }
                    } else {
                        focusContent()
                    }
                }
            }
            tabs[dest] = label
            addView(label, when {
                dest == View.NO_ID -> LayoutParams(dp(28), dp(28))
                icon != 0 -> LayoutParams(dp(34), dp(28))
                else -> LayoutParams(0, dp(30), if (dest == R.id.navigation_settings_extensions) 1.35f else 1f)
            })
            paintTab(label, dest == active)
        }
        tab(R.id.navigation_home, resources.getString(R.string.title_home))
        tab(R.id.navigation_search, resources.getString(R.string.title_search))
        tab(R.id.navigation_library, resources.getString(R.string.library))
        tab(R.id.navigation_settings_extensions, resources.getString(R.string.extensions))
        val sourceButton = TextView(context).apply {
            id = View.generateViewId()
            contentDescription = "Source"
            text = "Source · Select"
            textSize = 10f
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            gravity = Gravity.CENTER
            setPadding(dp(10), 0, dp(10), 0)
            isFocusable = true
            isFocusableInTouchMode = true
            setOnFocusChangeListener { _, hasFocus -> paintTab(this, hasFocus) }
            setOnClickListener { sourceAction?.invoke() }
            background = GradientDrawable().apply {
                cornerRadius = dp(18).toFloat()
                setColor(0x1A2FBF8F)
                setStroke(dp(1), 0x662FBF8F)
            }
            setTextColor(0xffF4F4F6.toInt())
        }
        sourceLabel = sourceButton
        addView(sourceButton, LayoutParams(dp(142), dp(30)))
        tabs[R.id.navigation_settings_extensions]?.nextFocusRightId = sourceButton.id
        sourceButton.nextFocusLeftId = tabs[R.id.navigation_settings_extensions]?.id ?: View.NO_ID
        addView(View(context), LayoutParams(0, 1, 0.8f))
        tab(R.id.navigation_downloads, resources.getString(R.string.title_downloads), R.drawable.netflix_download)
        tab(R.id.navigation_settings, resources.getString(R.string.title_settings), R.drawable.settings_icon_selector)
        addView(android.widget.TextClock(context).apply {
            gravity = Gravity.CENTER
            textSize = 11f
            format12Hour = "h:mm"
            format24Hour = "HH:mm"
            setTextColor(0xffA4A4B0.toInt())
        }, LayoutParams(dp(48), dp(30)))
        tab(View.NO_ID, "Profile")
        tabs.values.first().nextFocusLeftId = tabs.values.first().id
        tabs.values.last().nextFocusRightId = tabs.values.last().id
        tabs.values.toList().zipWithNext { a, b ->
            if (a !== tabs[R.id.navigation_settings_extensions]) a.nextFocusRightId = b.id
            if (b !== tabs[R.id.navigation_downloads]) b.nextFocusLeftId = a.id
        }
        sourceButton.nextFocusRightId = tabs[R.id.navigation_downloads]?.id ?: View.NO_ID
        tabs[R.id.navigation_downloads]?.nextFocusLeftId = sourceButton.id
    }
}
