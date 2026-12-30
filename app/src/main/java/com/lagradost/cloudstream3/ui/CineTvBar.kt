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
    private fun dp(n: Int) = (n * resources.displayMetrics.density + 0.5f).toInt()

    private fun paintTab(label: TextView, selected: Boolean) {
        val focus = label.isFocused
        label.background = GradientDrawable().apply {
            cornerRadius = dp(22).toFloat()
            setColor(when {
                focus -> 0xfff4f4f6.toInt()
                selected -> 0x4d2fbf8f
                else -> Color.TRANSPARENT
            })
        }
        label.setTextColor(when {
            focus -> 0xff10121c.toInt()
            selected -> Color.WHITE
            else -> 0xffc1c4d0.toInt()
        })
        val zoom = if (focus) 1.08f else 1f
        label.animate().scaleX(zoom).scaleY(zoom).setDuration(180).start()
    }

    fun selectDestination(id: Int) {
        active = if (id == R.id.navigation_settings_plugins) R.id.navigation_settings_extensions else id
        tabs.forEach { (dest, label) ->
            label.isSelected = active == dest
            paintTab(label, label.isSelected)
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_DPAD_UP) return true
        return super.dispatchKeyEvent(event)
    }

    fun focusHome() = tabs[R.id.navigation_home]?.requestFocus() == true

    fun connect(controller: NavController, account: () -> Unit) {
        removeAllViews()
        tabs.clear()
        gravity = Gravity.CENTER_VERTICAL
        orientation = HORIZONTAL
        setPaddingRelative(dp(20), 0, dp(20), 0)
        setBackgroundColor(0xff0e1424.toInt())
        addView(TextView(context).apply {
            text = "MUHIT\nCINE"
            setTextColor(0xff2fbf8f.toInt())
            textSize = 15f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }, LinearLayout.LayoutParams(dp(76), android.view.ViewGroup.LayoutParams.WRAP_CONTENT))
        fun tab(dest: Int, title: String, icon: Int = 0) {
            val label = TextView(context).apply {
                id = if (dest == R.id.navigation_home) R.id.cine_tv_home else View.generateViewId()
                gravity = Gravity.CENTER
                contentDescription = title
                textSize = 14f
                if (icon == 0) text = title else {
                    val image = androidx.core.content.ContextCompat.getDrawable(context, icon)?.mutate()
                    image?.setTint(Color.WHITE)
                    image?.setBounds(0, 0, dp(20), dp(20))
                    setCompoundDrawables(image, null, null, null)
                    setPaddingRelative(dp(12), 0, 0, 0)
                }
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                isFocusable = true
                setOnFocusChangeListener { _, has ->
                    compoundDrawables[0]?.setTint(if (has) Color.BLACK else Color.WHITE)
                    paintTab(this, active == dest)
                }
                setOnKeyListener { _, code, event ->
                    if (event.action == KeyEvent.ACTION_DOWN && code == KeyEvent.KEYCODE_DPAD_DOWN) {
                        val host = rootView.findViewById<View>(R.id.nav_host_fragment)
                        val target = if (active == R.id.navigation_home)
                            host?.findViewById<View>(R.id.home_change_api) else null
                        target?.takeIf { it.isShown }?.requestFocus() == true ||
                            host?.requestFocus(View.FOCUS_DOWN) == true
                    } else false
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
                    }
                }
            }
            tabs[dest] = label
            addView(label, if (icon == 0) LinearLayout.LayoutParams(0, dp(36), 1f) else LinearLayout.LayoutParams(dp(44), dp(36)))
            paintTab(label, dest == active)
        }
        tab(R.id.navigation_home, resources.getString(R.string.title_home))
        tab(R.id.navigation_search, resources.getString(R.string.title_search))
        tab(R.id.navigation_library, resources.getString(R.string.library))
        tab(R.id.navigation_settings_extensions, resources.getString(R.string.extensions))
        tab(R.id.navigation_downloads, resources.getString(R.string.title_downloads), R.drawable.netflix_download)
        tab(R.id.navigation_settings, resources.getString(R.string.title_settings), R.drawable.settings_icon_selector)
        tab(View.NO_ID, "Profile", android.R.drawable.ic_menu_myplaces)
        tabs.values.toList().zipWithNext { a, b ->
            a.nextFocusRightId = b.id
            b.nextFocusLeftId = a.id
        }
    }
}
