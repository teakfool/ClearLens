<div align="center">

# ClearLens 2.0

### Full-Screen Android Prescription Filter & Scroll-Linked Rx Overlay

*Read comfortably across every app on your phone without reaching for your glasses — redesigned in a Warm Ivory & Deep Optical Emerald studio UI with an edge-to-edge full-screen optical filter that adapts its prescription as you scroll.*

[![Android](https://img.shields.io/badge/Android-10%20%E2%80%93%2015%20(API%2029%E2%80%9335)-0F6E5C?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-1A2120?style=for-the-badge&logo=kotlin&logoColor=F5B942)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-0F6E5C?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Download APK](https://img.shields.io/badge/Download-ClearLens%20v2.0.0%20APK-D97706?style=for-the-badge&logo=github)](https://github.com/teakfool/ClearLens/raw/main/releases/ClearLens-v2.0.0.apk)
[![License: MIT](https://img.shields.io/badge/License-MIT-0A4B3E?style=for-the-badge)](LICENSE)

<br/>

![ClearLens 2.0 Overview Banner](docs/screenshots/banner-overview.png)

</div>

---

## Download APK (v2.0.0)

> **Ready to install on any Android 10+ device (Pixel, Samsung One UI, OnePlus, etc.) — compact R8-optimized signed APK:**

- **Direct APK Download:** [**`ClearLens-v2.0.0.apk` (1.8 MB)**](https://github.com/teakfool/ClearLens/raw/main/releases/ClearLens-v2.0.0.apk)
- **GitHub Release Page:** [ClearLens v2.0.0 Release](https://github.com/teakfool/ClearLens/releases/tag/v2.0.0)
- **SHA-256:** `be4c88ae6b693dd78824b97cd0fe8a4e38f4760ae6b0bd0657b0f1665df4f326`

---

## What's New in ClearLens 2.0

1. **100% Full-Screen Edge-to-Edge Optical Prescription Filter**
   - Covers the entire smartphone display continuously without boxing off a partial window — 100% touch-through so you tap, swipe, and scroll normally in every app.
   - Couples your eyeglass prescription (`Sphere`, `Reading ADD`, `Cylinder`, `Axis`, `Reading Distance`) directly to full-screen spectral warmth/crispness, anti-glare luminance attenuation, radial peripheral focus vignetting, and directional astigmatism meridian balance.
   - No `MediaProjection` screen-recording prompts required — launches instantly and uses minimal battery.

2. **Scroll-Linked Prescription Engine (`Scroll-Rx`)**
   - **App-Scroll Live Rx (`ClearLensScrollService`)**: Enable the optional privacy-first scroll listener (`TYPE_VIEW_SCROLLED` only, `canRetrieveWindowContent="false"`) so scrolling naturally inside *any* app on your phone dynamically adapts the full-screen filter's prescription in `0.25D` increments within your chosen comfort span (`±0.50D` to `±3.00D`).
   - **Scroll Focus Boost**: Boosts optical clarity and glare control dynamically while text is in motion, then settles cleanly when you pause on a paragraph.
   - **Vertical Slide-to-Dial Edge Capsule**: Swipe up (`+0.25D`) or down (`−0.25D`) directly on the translucent edge capsule at any time—works immediately even without Accessibility enabled!
   - **1-Tap Full-Screen Scroll-to-Tune**: Tap **Scroll Tune** in the floating drawer to swipe up/down anywhere on your screen over live text until it feels right, then tap **Lock & Resume App**.

3. **Redesigned Warm Ivory & Deep Optical Emerald UI + Widget**
   - **App Studio**: Warm Linen Ivory surfaces (`#F6F3EC`), Deep Optical Emerald accents (`#0F6E5C`), Amber Gold prescription highlights (`#D97706`), a Dark Espresso Optical Stage hero with an interactive horizontal Diopter Ruler (`-6.00D` to `+4.50D`), and a clean 3-tab workspace (`Prescription` | `Optical Filter` | `Scroll & Widget`).
   - **Translucent Vertical Edge Capsule**: Sleek frosted ivory-and-emerald edge tab showing active diopter strength (`+2.0` / `DIOPTER`) with gold scroll chevrons (`▲` / `▼`), tap-to-open drawer, slide-to-dial prescription, and long-press repositioning on the left or right edge.
   - **Bottom-Anchored Floating Drawer**: Opens cleanly over the lower third of the screen so the upper ~60% of your article stays completely unobstructed while you fine-tune prescription, scroll mode, filter tint swatches, and anti-glare vignette live.

---

## UI & Overlay Screenshots

<table>
  <tr>
    <td align="center" width="50%">
      <img src="docs/screenshots/01-main-settings.png" alt="ClearLens 2.0 Warm Ivory and Deep Emerald Studio UI" width="340" /><br/>
      <b>1. Warm Ivory &amp; Emerald Studio + Rx Dial</b><br/>
      <sub>Espresso Optical Stage live simulation, horizontal precision diopter dial (<code>-6.0D</code> to <code>+4.5D</code>), 3-tab workspace, and 2×2 Optometry Rx grid.</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/screenshots/02-floating-widget.png" alt="Full-Screen Optical Filter with Top Diopter HUD and Vertical Edge Capsule" width="340" /><br/>
      <b>2. Full-Screen Filter + Live Scroll-Rx HUD</b><br/>
      <sub>100% edge-to-edge touch-through filter adapts as you scroll any app, with top Emerald &amp; Gold HUD pill and translucent slide-to-dial edge capsule.</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="docs/screenshots/03-floating-menu.png" alt="Bottom-Anchored Warm Ivory and Emerald Floating Drawer" width="340" /><br/>
      <b>3. Bottom-Anchored Floating Drawer</b><br/>
      <sub>Tap the edge capsule to adjust diopters, switch scroll-Rx modes, pick from 6 optical lens swatches, or tune filter depth without blocking your reading area.</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/screenshots/04-scroll-to-tune.png" alt="Full-Screen Scroll-to-Tune Calibration Mode" width="340" /><br/>
      <b>4. One-Tap Full-Screen Scroll-to-Tune</b><br/>
      <sub>Swipe up or down anywhere over your live page to sweep prescription strength smoothly, then tap <b>Lock &amp; Resume App</b>.</sub>
    </td>
  </tr>
</table>

---

## Installation & Setup (Android)

1. Download [**`ClearLens-v2.0.0.apk`**](https://github.com/teakfool/ClearLens/raw/main/releases/ClearLens-v2.0.0.apk) on your Android device (Android 10 / API 29 or newer).
2. Open the downloaded `.apk` and allow **"Install unknown apps"** for your browser or file manager if prompted.
3. Open **ClearLens**:
   - Use the top **Optical Stage Diopter Dial** or the **Prescription** tab to dial in your eyeglass prescription (or choose a quick preset).
   - Tap **Grant Overlay Permission** once to allow `Display over other apps`.
   - *(Optional, recommended)* Tap **Enable Scroll-Rx** → turn on **ClearLens Scroll-Rx Sync** in Android Accessibility Settings so scrolling inside any app dynamically modulates your full-screen prescription filter.
   - Tap **Launch Full-Screen Filter**!
4. Open any reading app, browser, or messaging app:
   - Scroll normally while ClearLens adapts the full-screen filter in real time.
   - Slide up/down directly on the translucent **Edge Capsule** to step `±0.25D` anytime, or tap it to open the **Bottom Floating Drawer**.

---

## Project Architecture

```text
ClearLens/
├── app/src/main/
│   ├── AndroidManifest.xml                    # SYSTEM_ALERT_WINDOW, specialUse FGS, ClearLensScrollService
│   ├── res/xml/accessibility_scroll_service.xml # Scroll-only Accessibility config (canRetrieveWindowContent="false")
│   └── java/com/clearlens/app/
│       ├── ClearLensApplication.kt            # Repository bootstrap
│       ├── model/
│       │   ├── PrescriptionProfile.kt         # EyeglassPrescription, LensSettings, OpticalFilterProfile, ScrollRxMode, BuiltInPresets
│       │   └── OverlayState.kt                # Live service, drawer, Scroll-Tune, Accessibility & HUD state
│       ├── engine/
│       │   ├── PrescriptionCalculator.kt      # Maps clinical Rx -> full-screen tint, glare, radial vignette & astigmatism axis
│       │   ├── ScrollPrescriptionEngine.kt    # Translates app scroll events & direct drags into quantized 0.25D shifts
│       │   └── OpticalImageProcessor.kt       # Unsharp-mask & directional optical processing utilities
│       ├── data/
│       │   └── LensSettingsRepository.kt      # SharedPreferences + StateFlow shared across Activity & Services
│       ├── service/
│       │   ├── LensOverlayService.kt          # Foreground service managing all full-screen & floating WindowManager layers
│       │   ├── ClearLensScrollService.kt      # Privacy-first TYPE_VIEW_SCROLLED AccessibilityService for live App-Scroll Rx
│       │   ├── FilterOverlayView.kt           # 100% full-screen touch-through optical tint, glare & radial vignette overlay
│       │   ├── FloatingWidgetView.kt          # Translucent vertical Warm Ivory & Emerald Edge Capsule (tap / slide / long-press)
│       │   ├── FloatingMenuView.kt            # Bottom-anchored Warm Ivory & Emerald floating drawer
│       │   ├── DiopterHudView.kt              # Auto-fading Emerald & Gold top HUD pill showing live scroll Rx shifts
│       │   └── ScrollTuneOverlayView.kt       # Optional 1-tap full-screen scroll-to-calibrate overlay
│       └── ui/
│           ├── MainActivity.kt                # Overlay, notification & Accessibility Scroll-Rx setup
│           ├── MainViewModel.kt               # Reactive dashboard state holder
│           ├── theme/Theme.kt                 # Warm Ivory, Deep Optical Emerald & Amber Gold Material 3 theme
│           └── screens/
│               ├── MainDashboardScreen.kt     # 3-tab studio dashboard + Espresso Optical Stage hero
│               └── Components.kt              # OpticalStageHeroCard, OptometryStepperCard, StudioSliderRow, Info Dialog
├── app/src/test/java/com/clearlens/app/
│   ├── PrescriptionCalculatorTest.kt          # Full-screen calibration & render-state unit tests
│   ├── ScrollPrescriptionEngineTest.kt        # App-scroll Rx adaptation, boost & direct capsule dial unit tests
│   └── OpticalImageProcessorTest.kt           # Edge sharpening & tint unit tests
└── docs/screenshots/                          # ClearLens v2.0 UI & overlay screenshots
```

---

## Building from Source

```bash
git clone https://github.com/teakfool/ClearLens.git
cd ClearLens

# Run unit tests
./gradlew testDebugUnitTest

# Build R8-optimized release APK
./gradlew assembleRelease
```

---

## Optical Science & Medical Notice

A standard smartphone display emits light from a fixed glass surface, so a software screen overlay cannot physically refract light rays like prescription glass lenses. ClearLens combines full-screen spectral tinting, diopter-coupled warmth/crispness, anti-glare luminance attenuation, peripheral focus vignetting, and scroll-responsive optical adaptation to reduce visual fatigue and make screen reading more comfortable without glasses.

*ClearLens is a visual-comfort accessibility utility and is not a certified medical device. It does not replace professional eye examinations or prescribed corrective lenses.*

---

## License

Released under the [MIT License](LICENSE).
