package com.lagradost.cloudstream3.ui.player

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.children
import androidx.core.view.updateLayoutParams
import com.google.android.material.button.MaterialButton
import com.lagradost.cloudstream3.R
import com.lagradost.cloudstream3.databinding.PlayerCustomLayoutBinding

/** Style the existing controls without replacing Media3 listeners or the seek preview. */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
internal fun PlayerCustomLayoutBinding.applyMuhitControls(tv: Boolean) {
    val density = root.resources.displayMetrics.density
    fun dp(value: Int) = (value * density + 0.5f).toInt()
    fun ImageView.circle(size: Int, inset: Int, fill: Int, ink: Int) {
        updateLayoutParams<ViewGroup.LayoutParams> {
            width = dp(size)
            height = width
        }
        background = RippleDrawable(
            ColorStateList.valueOf(0x4487E7FF),
            GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(fill)
            }, null
        )
        if (tv) {
            val normal = background
            background = android.graphics.drawable.StateListDrawable().apply {
                addState(intArrayOf(android.R.attr.state_focused), GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(fill)
                    setStroke(dp(4), 0xff87E7FF.toInt())
                })
                addState(intArrayOf(), normal)
            }
        }
        setPadding(dp(inset), dp(inset), dp(inset), dp(inset))
        imageTintList = ColorStateList.valueOf(ink)
        setColorFilter(ink)
    }

    cinePlayerSettings.circle(46, 11, 0x24FFFFFF, Color.WHITE)
    cinePlayerSettings.setOnClickListener { anchor ->
        val options = listOf(
            playerSourcesBtt, playerTracksBtt, playerSpeedBtt, playerResizeBtt,
            playerSubtitleOffsetBtt, playerRotateBtt, playerCompressorBtt
        ).filter { it.visibility == View.VISIBLE && it.isEnabled && it.hasOnClickListeners() && it.text.isNotBlank() }
        if (options.isEmpty()) return@setOnClickListener
        val context = anchor.context
        val panel = android.widget.LinearLayout(context).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundResource(R.drawable.cine_popup)
        }
        val scroll = android.widget.ScrollView(context).apply {
            addView(panel)
            isFillViewport = true
        }
        val popup = android.widget.PopupWindow(scroll,
            minOf(dp(320), (root.width * 0.62f).toInt()), root.height, true).apply {
            setBackgroundDrawable(android.graphics.drawable.ColorDrawable(Color.TRANSPARENT))
            isOutsideTouchable = true
            elevation = dp(12).toFloat()
        }
        fun row(label: CharSequence, action: () -> Unit) {
            panel.addView(android.widget.TextView(context).apply {
                text = label
                textSize = 16f
                gravity = Gravity.START or Gravity.CENTER_VERTICAL
                setPadding(dp(16), 0, dp(16), 0)
                setTextColor(Color.WHITE)
                isFocusable = true
                background = android.graphics.drawable.StateListDrawable().apply {
                    for (state in listOf(android.R.attr.state_focused, android.R.attr.state_pressed)) {
                        addState(intArrayOf(state), GradientDrawable().apply {
                            cornerRadius = dp(12).toFloat()
                            setColor(0xff196782.toInt())
                        })
                    }
                }
                setOnClickListener { popup.dismiss(); action() }
            }, ViewGroup.LayoutParams.MATCH_PARENT, dp(52))
        }
        row("×    " + context.getString(R.string.title_settings)) {}
        options.forEach { target -> row(target.text) { target.performClick() } }
        val listener = object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) = Unit
            override fun onViewDetachedFromWindow(v: View) = popup.dismiss()
        }
        anchor.addOnAttachStateChangeListener(listener)
        popup.setOnDismissListener { anchor.removeOnAttachStateChangeListener(listener) }
        popup.showAtLocation(root, Gravity.END or Gravity.TOP, 0, 0)
        if (tv) panel.getChildAt(1).requestFocus()
    }

    playerPausePlay.circle(if (tv) 50 else 76, if (tv) 12 else 19, Color.WHITE, 0xff111111.toInt())
    playerRew.circle(if (tv) 42 else 58, if (tv) 6 else 9, 0x24FFFFFF, Color.WHITE)
    playerFfwd.circle(if (tv) 42 else 58, if (tv) 6 else 9, 0x24FFFFFF, Color.WHITE)
    if (!tv) playerGoBack.circle(44, 11, 0x24FFFFFF, Color.WHITE)
    playerGoBack.setImageResource(R.drawable.ic_baseline_close_24)
    playerGoBackHolder.updateLayoutParams<ViewGroup.MarginLayoutParams> {
        marginStart = dp(12)
        topMargin = dp(12)
    }
    // The two equal-width seek regions place their icons a quarter-width from center.
    playerCenterMenu.updateLayoutParams<ConstraintLayout.LayoutParams> {
        width = 0
        matchConstraintMaxWidth = dp(444)
    }
    if (tv) {
        playerVideoTitle.setTextColor(Color.WHITE)
        playerVideoTitleRez.setTextColor(0xffBFEEFF.toInt())
    }
    cineQualityBadge.background = GradientDrawable().apply {
        setColor(0x33ffffff)
        setStroke(dp(1), 0x55ffffff)
        cornerRadius = dp(16).toFloat()
    }
    if (tv) {
        playerPausePlay.nextFocusUpId = cinePlayerSettings.id
        playerPausePlayHolderHolder.isFocusable = false
    } else {
        playerCenterMenu.translationY = -dp(6).toFloat()
    }
    playerVideoTitle.apply {
        textSize = 17f
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
        gravity = Gravity.START
    }
    playerVideoTitleRez.textSize = 12f
    playerVideoInfo.textSize = 11f
    playerEpisodeOverlay.setBackgroundResource(R.drawable.cine_popup)
    playerEpisodeOverlay.updateLayoutParams<ViewGroup.LayoutParams> {
        width = minOf(dp(if (tv) 412 else 350), (root.resources.displayMetrics.widthPixels * 0.62f).toInt())
    }
    playerEpisodeOverlay.setPadding(dp(14), dp(8), dp(14), 0)
    playerEpisodeOverlay.isClickable = true
    playerEpisodeOverlayTitle.setTextColor(0xffBFEEFF.toInt())
    playerEpisodeOverlayTitle.textSize = 13f
    skipChapterButton.apply {
        backgroundTintList = ColorStateList.valueOf(Color.WHITE)
        setTextColor(0xff111111.toInt())
        cornerRadius = dp(10)
    }

    fun chips(group: ViewGroup) {
        for (child in group.children) {
            when (child) {
                is MaterialButton -> child.apply {
                    backgroundTintList = ColorStateList(
                        arrayOf(intArrayOf(android.R.attr.state_focused), intArrayOf()),
                        intArrayOf(0xff196782.toInt(), 0x22FFFFFF)
                    )
                    strokeWidth = dp(1)
                    strokeColor = ColorStateList.valueOf(0x48BFEEFF)
                    cornerRadius = dp(24)
                    iconTint = ColorStateList.valueOf(Color.WHITE)
                    setTextColor(Color.WHITE)
                    if (textSize > 0f) textSize = 12f
                    setAllCaps(false)
                    updateLayoutParams<ViewGroup.MarginLayoutParams> {
                        marginEnd = dp(8)
                    }
                }
                is ViewGroup -> chips(child)
            }
        }
    }
    // Move the original actions so the native player retains all listeners and visibility rules.
    val controls = listOf(cineEpisodes, playerSpeedBtt, playerTracksBtt, playerSourcesBtt,
        playerResizeBtt, playerSkipEpisode, playerSubtitleOffsetBtt, playerRotateBtt,
        playerCompressorBtt, playerSkipOp)
    controls.forEachIndexed { index, button ->
        if (button.parent === playerLockHolder) {
            playerLockHolder.removeView(button)
            playerLockHolder.addView(button, index.coerceAtMost(playerLockHolder.childCount))
        }
        button.nextFocusLeftId = View.NO_ID
        button.nextFocusRightId = View.NO_ID
    }
    chips(playerControlsScroll)
    playerControlsScroll.isHorizontalScrollBarEnabled = false
    playerControlsScroll.setPadding(dp(16), 0, dp(16), dp(6))
    playerControlsScroll.clipToPadding = false
    // The preview thumbnail remains anchored above the actual seek target.
    exoProgress.updateLayoutParams<ConstraintLayout.LayoutParams> {
        startToEnd = -1
        endToStart = -1
        startToStart = 0
        endToEnd = 0
        marginStart = dp(16)
        marginEnd = dp(16)
        bottomToBottom = -1
        bottomToTop = if (tv) playerPausePlay.id else exoPosition.id
        height = dp(26)
    }
    exoPosition.textSize = 12f
    exoDuration.textSize = 12f
    exoProgress.apply {
        setPlayedColor(0xff87E7FF.toInt())
        setBufferedColor(0x45FFFFFF)
        setUnplayedColor(0x30FFFFFF)
        setScrubberColor(Color.WHITE)
    }
}
