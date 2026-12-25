package com.lagradost.cloudstream3

import android.annotation.SuppressLint
import android.app.Dialog
import android.webkit.JavascriptInterface
import android.webkit.WebView
import androidx.fragment.app.FragmentActivity
import com.lagradost.cloudstream3.APIHolder.apis
import com.lagradost.cloudstream3.mvvm.Resource
import com.lagradost.cloudstream3.ui.APIRepository
import com.lagradost.cloudstream3.utils.AppContextUtils.loadResult
import com.lagradost.cloudstream3.utils.Coroutines.ioSafe
import com.lagradost.cloudstream3.utils.DataStoreHelper
import org.json.JSONArray
import org.json.JSONObject

object MuhitHome {
    private var shown = false

    @SuppressLint("SetJavaScriptEnabled")
    fun show(activity: FragmentActivity) {
        if (shown || activity.isFinishing) return
        shown = true
        val dialog = Dialog(activity, android.R.style.Theme_Black_NoTitleBar)
        val web = WebView(activity)
        web.settings.javaScriptEnabled = true
        web.addJavascriptInterface(object {
            @JavascriptInterface
            fun load() {
                ioSafe {
                    val list = apis.filter { it.hasMainPage }
                    val api = list.firstOrNull { it.name == DataStoreHelper.currentHomePage }
                        ?: list.firstOrNull()
                    val rows = JSONArray()
                    if (api != null) {
                        val res = APIRepository(api).getMainPage(1)
                        if (res is Resource.Success) res.value.filterNotNull().forEach { page ->
                            page.items.forEach { row ->
                                val items = JSONArray()
                                row.list.forEach {
                                    items.put(
                                        JSONObject().put("n", it.name).put("u", it.url)
                                            .put("a", it.apiName).put("p", it.posterUrl ?: "")
                                    )
                                }
                                rows.put(JSONObject().put("n", row.name).put("l", items))
                            }
                        }
                    }
                    activity.runOnUiThread { web.evaluateJavascript("render($rows)", null) }
                }
            }

            @JavascriptInterface
            fun open(url: String, api: String, name: String) {
                activity.runOnUiThread {
                    dialog.dismiss()
                    activity.loadResult(url, api, name)
                }
            }

            @JavascriptInterface
            fun close() {
                activity.runOnUiThread { dialog.dismiss() }
            }
        }, "M")
        web.loadUrl("file:///android_asset/muhit_home.html")
        dialog.setContentView(web)
        dialog.show()
    }
}
