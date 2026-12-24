# MUHITCine Phone & Android TV UI implementation plan

Branch: `muhitcine-branding`

## Verified baseline

- The repository is a CloudStream-derived Android application with modules `:app`, `:shared`, `:library`, `:docs`, and `:desktopApp`.
- Android application UI is a mixture of Android Views/Fragments and Jetpack Compose screens. The current home implementation is in `app/src/main/java/com/lagradost/cloudstream3/ui/home/`.
- Existing phone/TV layout selection is already present through `Globals.PHONE`, `Globals.TV`, and layout-specific resources/adapters.
- Existing provider, repository, result-details, watch-progress, download, and player systems are part of the current app and must be preserved.
- The reference prototypes are available at repository root: `MUHITCine Phone.html` and `MUHITCine TV.html`.
- The HTML prototypes explicitly describe themselves as design previews and use simulated playback. Their visual behavior is a reference, not a production video implementation.
- `catalog/demo-catalog.json` contains fictional sample titles/provider labels and must never be presented as real playable catalog data.
- A GitHub Actions workflow exists at `.github/workflows/muhitcine-android-build.yml` and runs `:app:assembleStableDebug` on pushes to this branch.

## Design requirements extracted from the prototypes

### Phone
- Dark cinematic surface, red accent, Sora-style typography.
- Home hero/featured area and horizontally browsable content rows.
- Continue watching, trending/provider groupings, anime, recently added, and all-title browsing.
- Bottom navigation for Home, Search, Library, and Extensions.
- Search experience and keyboard interaction.
- Library/My List behavior.
- Series details with season selection and episode list.
- Full-screen player controls, episode drawer, skip intro/next episode, subtitle/audio/quality/speed/aspect controls, and resume/start-over affordances.

### Android TV
- Separate wide-screen composition with large hero and poster rows.
- D-pad/remote-first focus and navigation behavior.
- Home, Search, Library, Extensions, and My List surfaces.
- Series details, season/episode selection, and a TV-appropriate player/settings overlay.
- Distinct focus states and larger readable typography/controls.

## Implementation constraints

1. Keep CloudStream's provider API, repository/plugin loading, result models, watch-state persistence, download manager, and player/link-generator pipeline intact.
2. Do not wire fictional demo-catalog entries as real providers or stream URLs.
3. Do not replace the real player with an HTML/WebView mock player.
4. Treat untrusted extension/repository data as untrusted; do not introduce arbitrary downloaded code execution.
5. Implement native Android screens and interactions, using the existing phone/TV layout split where possible.
6. Make small, reviewable commits and build after each coherent phase. A successful build is not the same as a verified runtime UI; test on both a phone and Android TV/emulator before release.

## Work phases

- Phase A: map the current navigation, home layouts, result details, library, extensions, and player entry points; identify which existing components can be restyled versus replaced.
- Phase B: implement Phone home/navigation and card/hero styling while keeping live provider data and existing click callbacks.
- Phase C: implement the separate TV home/navigation and remote focus behavior.
- Phase D: align details/season/episode interactions and player overlays with the prototypes while retaining the existing playback pipeline.
- Phase E: branding/assets, accessibility, screen-size testing, regression tests, and separate APK validation.

## Current status

- Reference HTML files are committed and verified.
- This document records the implementation contract and verified architecture.
- Native UI redesign and runtime verification have not yet been completed.
