package com.lagradost.cloudstream3

import android.app.Application
import android.content.Context
import android.util.AttributeSet
import android.view.ContextThemeWrapper
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import androidx.core.view.children
import androidx.fragment.app.FragmentContainerView
import androidx.navigation.testing.TestNavHostController
import com.lagradost.cloudstream3.databinding.ActivityMainBinding
import com.lagradost.cloudstream3.databinding.ActivityMainTvBinding
import com.lagradost.cloudstream3.databinding.FragmentHomeBinding
import com.lagradost.cloudstream3.databinding.FragmentSearchBinding
import org.junit.Assert.*
import com.lagradost.cloudstream3.ui.player.applyMuhitControls
import com.lagradost.cloudstream3.ui.showCineSeasons
import com.lagradost.cloudstream3.ui.search.bindCineKeyboard
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "sw720dp-w1280dp-h720dp-land-television-night")
class TvLayoutTest {
    private fun size(view: View, width: Int, height: Int) {
        val density = view.resources.displayMetrics.density
        val w = (width * density).toInt()
        val h = (height * density).toInt()
        view.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
        view.layout(0, 0, w, h)
    }

    @Test fun tvKeyboardAndResultsAreSeparateAndQueryIsEditable() {
        val context = ContextThemeWrapper(RuntimeEnvironment.getApplication(), R.style.AppTheme)
        val ui = FragmentSearchBinding.bind(LayoutInflater.from(context).inflate(R.layout.fragment_search_tv, null))
        ui.bindCineKeyboard()
        size(ui.root, 960, 480)
        assertEquals(5, ui.cineKeyboard.childCount)
        val first = ui.root.findViewById<View>(R.id.cine_first_key)
        assertTrue(first.width > 0)
        val results = android.graphics.Rect()
        ui.searchAutofitResults.getDrawingRect(results)
        ui.root.offsetDescendantRectToMyCoords(ui.searchAutofitResults, results)
        val bounds = android.graphics.Rect()
        ui.cineKeyboard.getDrawingRect(bounds)
        ui.root.offsetDescendantRectToMyCoords(ui.cineKeyboard, bounds)
        assertTrue(results.left > bounds.right)
        assertTrue(results.width() > bounds.width())
        first.performClick()
        ui.root.findViewById<View>(first.nextFocusRightId).performClick()
        assertEquals("ab", ui.mainSearch.query.toString())
        val last = ui.cineKeyboard.getChildAt(4) as android.view.ViewGroup
        last.getChildAt(5).performClick()
        assertEquals("a", ui.mainSearch.query.toString())
        last.getChildAt(6).performClick()
        assertEquals("", ui.mainSearch.query.toString())
    }

    @Test @Config(qualifiers = "w390dp-h820dp-port-night")
    fun phoneSearchAndProviderSheetHaveUsableSpace() {
        val context = ContextThemeWrapper(RuntimeEnvironment.getApplication(), R.style.AppTheme)
        val inflater = LayoutInflater.from(context)
        val ui = FragmentSearchBinding.inflate(inflater)
        size(ui.root, 390, 740)
        assertTrue(ui.mainSearch.width > ui.voiceSearch.width * 3)
        assertTrue(ui.searchAutofitResults.height > ui.root.height / 2)
        assertEquals(0, ui.cineKeyboard.childCount)
        val sheet = com.lagradost.cloudstream3.databinding.HomeSelectMainpageBinding.inflate(inflater)
        size(sheet.root, 390, 570)
        assertTrue(sheet.root.findViewById<View>(R.id.listview1).height > sheet.root.height / 2)
        assertTrue(sheet.root.findViewById<View>(R.id.listview1).top >= sheet.cineSourceHint.bottom)
    }

    @Test fun episodePickerKeepsSeasonButtonsAndDispatchesProviderKeys() {
        val context = ContextThemeWrapper(RuntimeEnvironment.getApplication(), R.style.AppTheme)
        val strip = android.widget.LinearLayout(context)
        var selected = -1
        strip.showCineSeasons(listOf("Specials" to 0, "Season 4" to 4), 0) { selected = it }
        val first = strip.getChildAt(0)
        val second = strip.getChildAt(1)
        assertTrue(first.isSelected)
        second.performClick()
        assertEquals(4, selected)
        assertTrue(second.isSelected)
        assertFalse(first.isSelected)
        assertSame(first, strip.getChildAt(0))
        val row = com.lagradost.cloudstream3.databinding.CineEpisodeRowBinding.inflate(LayoutInflater.from(context))
        assertTrue(row.root.isFocusable)
    }

    @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    @Test fun bothPlayerLayoutsExposeSeasonControls() {
        val context = ContextThemeWrapper(RuntimeEnvironment.getApplication(), R.style.AppTheme)
        for (layout in listOf(R.layout.player_custom_layout, R.layout.player_custom_layout_tv)) {
            val root = LayoutInflater.from(context).inflate(layout, null)
            val ui = com.lagradost.cloudstream3.databinding.PlayerCustomLayoutBinding.bind(root)
            ui.applyMuhitControls(layout == R.layout.player_custom_layout_tv)
            assertSame(ui.cineSeasons, ui.cineSeasonsScroll.getChildAt(0))
            assertSame(ui.playerLockHolder, ui.cineEpisodes.parent)
            assertTrue(ui.cinePlayerSettings.isFocusable)
        }
    }

    @Test fun seasonPickerUsesOriginalGeneratorIndices() {
        val seasons = com.lagradost.cloudstream3.ui.seasonRows(
            listOf(0, 1, null, 1, 2, 2, 7)
        ) { it }
        assertEquals(listOf(0, 1, 2, 7), seasons.keys.toList())
        assertEquals(4, seasons.getValue(2).first().index)
        assertEquals(3, seasons.getValue(1).last().index)
        assertEquals(6, seasons.getValue(7).single().index)
    }

    @Test fun tvLayoutBindsAndRemoteOpensDestinations() {
        val context = ContextThemeWrapper(RuntimeEnvironment.getApplication(), R.style.AppTheme)
        val inflater = LayoutInflater.from(context).cloneInContext(context)
        // Isolate Cast and NavHost fragment lifecycles. Inflate the actual TV views and menus.
        inflater.factory2 = object : LayoutInflater.Factory2 {
            override fun onCreateView(name: String, context: Context, attrs: AttributeSet): View? =
                when (name) {
                    "fragment" -> FrameLayout(context, attrs)
                    FragmentContainerView::class.java.name -> FragmentContainerView(context).apply { id = R.id.nav_host_fragment }
                    else -> null
                }
            override fun onCreateView(parent: View?, name: String, context: Context, attrs: AttributeSet) =
                onCreateView(name, context, attrs)
        }
        val tv = ActivityMainTvBinding.inflate(inflater)
        val shared = ActivityMainBinding.bind(tv.root)
        assertSame(tv.cineTvBar, shared.cineTvBar)
        val nav = TestNavHostController(context)
        nav.setGraph(R.navigation.mobile_navigation)
        val bar = shared.cineTvBar
        var sourceOpened = false
        bar.connect(nav, {}, { sourceOpened = true })
        bar.setSourceLabel("Example Provider")
        nav.addOnDestinationChangedListener { _, dest, _ -> bar.selectDestination(dest.id) }
        bar.visibility = View.VISIBLE
        // The overlay has no composition in this detached layout fixture.
        shared.composeView.visibility = View.GONE
        tv.root.measure(
            View.MeasureSpec.makeMeasureSpec(1280, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(720, View.MeasureSpec.EXACTLY)
        )
        tv.root.layout(0, 0, 1280, 720)
        assertEquals(View.GONE, shared.navRailView.visibility)
        assertEquals(0, bar.top)
        assertTrue(bar.height > 0)
        assertTrue(shared.navHostFragment.top >= bar.bottom)
        val source = bar.children.first { it.contentDescription == "Source" }
        assertTrue(source.width >= 120)
        source.performClick()
        assertTrue(sourceOpened)
        fun open(label: Int, target: Int, key: Int) {
            val button = bar.children.first { it.contentDescription == context.getString(label) }
            assertTrue("Tab $label size ${button.width}x${button.height}, touch=${button.isInTouchMode}", button.requestFocus())
            bar.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, key))
            bar.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, key))
            assertEquals(target, nav.currentDestination?.id)
        }
        open(R.string.title_search, R.id.navigation_search, KeyEvent.KEYCODE_DPAD_CENTER)
        open(R.string.title_settings, R.id.navigation_settings, KeyEvent.KEYCODE_ENTER)
        open(R.string.title_home, R.id.navigation_home, KeyEvent.KEYCODE_DPAD_CENTER)
        shared.navHostFragment.isFocusableInTouchMode = true
        assertTrue(bar.focusActive())
        bar.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_DOWN))
        assertTrue(shared.navHostFragment.hasFocus())
        assertTrue(bar.focusActive())
        assertEquals(R.id.cine_tv_home, bar.focusedChild?.id)
        println("MUHITCine TV binding and remote navigation verified")
    }

    @Test @Config(qualifiers = "w390dp-h820dp-port-night")
    fun portraitPlayerBindsAudioAndSubtitles() {
        val context = ContextThemeWrapper(RuntimeEnvironment.getApplication(), R.style.AppTheme)
        val ui = com.lagradost.cloudstream3.databinding.PlayerSelectSourceAndSubsBinding.inflate(LayoutInflater.from(context))
        size(ui.root, 390, 740)
        assertTrue(ui.sortSourcesHolder.bottom <= ui.sortSubtitlesHolder.top)
        assertTrue(ui.sortProviders.height > 0 && ui.sortSubtitles.height > 0)
        assertNotNull(ui.cineAudioChoices)
    }

    @Test fun glassPlayerPanelsLeaveRoomForActions() {
        val context = ContextThemeWrapper(RuntimeEnvironment.getApplication(), R.style.AppTheme)
        val inflater = LayoutInflater.from(context)
        for (layout in listOf(R.layout.player_select_source_and_subs, R.layout.player_select_tracks)) {
            val root = inflater.inflate(layout, null)
            size(root, 800, 360)
            val list = root.findViewById<View>(
                if (layout == R.layout.player_select_tracks) R.id.video_tracks_list else R.id.sort_providers
            )
            assertTrue(list.height > 0)
            assertTrue(root.findViewById<View>(R.id.apply_btt).left > root.findViewById<View>(R.id.cancel_btt).left)
        }
        val option = inflater.inflate(R.layout.cine_player_option, null) as android.widget.CheckedTextView
        option.toggle()
        assertTrue(option.isChecked)
    }

    @Test fun sharedContentBindingsResolveOnTv() {
        val context = ContextThemeWrapper(RuntimeEnvironment.getApplication(), R.style.AppTheme)
        val inflater = LayoutInflater.from(context)
        com.lagradost.cloudstream3.databinding.FragmentLibraryBinding.bind(inflater.inflate(R.layout.fragment_library_tv, null))
        FragmentHomeBinding.bind(inflater.inflate(R.layout.fragment_home_tv, null))
        FragmentSearchBinding.bind(inflater.inflate(R.layout.fragment_search_tv, null))
    }
}
