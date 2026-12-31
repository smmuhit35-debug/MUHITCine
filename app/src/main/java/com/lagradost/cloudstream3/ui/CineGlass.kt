package com.lagradost.cloudstream3.ui

import android.os.Build
import android.view.WindowManager
import com.google.android.material.bottomsheet.BottomSheetDialog

/** Keep the panel itself opaque enough for devices with window blur disabled. */
internal fun BottomSheetDialog.cineGlass() {
    val panel = findViewById<android.view.View>(com.google.android.material.R.id.design_bottom_sheet)
    panel?.setBackgroundColor(android.graphics.Color.TRANSPARENT)
    if (Build.VERSION.SDK_INT >= 31) {
        val win = window ?: return
        if (win.windowManager.isCrossWindowBlurEnabled) {
            win.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            win.attributes = win.attributes.apply { setBlurBehindRadius(24) }
        }
    }
}
