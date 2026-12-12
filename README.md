<div align="center">

# ClearLens 3.0

### Real System-Wide Font Scaling, GPU Optical Zoom & Scroll-Rx Overlay for Android

*Read comfortably in Chrome, Messages, Gmail, and every app without reaching for your reading glasses — redesigned in a crisp **Light Blue & White** palette with **Light / Dark theme switching**, a new **Sky Blue Eyeglasses** icon, real cross-app font resizing, and native GPU full-screen magnification.*

[![Android](https://img.shields.io/badge/Android-10%20%E2%80%93%2015%20(API%2029%E2%80%9335)-0EA5E9?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-0B1F3A?style=for-the-badge&logo=kotlin&logoColor=38BDF8)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Light%20%26%20Dark%20M3-0284C7?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Download APK](https://img.shields.io/badge/Download-ClearLens%20v3.0.0%20APK-38BDF8?style=for-the-badge&logo=github)](https://github.com/teakfool/ClearLens/raw/main/releases/ClearLens-v3.0.0.apk)
[![License: MIT](https://img.shields.io/badge/License-MIT-0EA5E9?style=for-the-badge)](LICENSE)

<br/>

![ClearLens 3.0 Overview Banner](docs/screenshots/banner-overview.png)

</div>

---

## Download APK (v3.0.0)

> **Ready to install on any Android 10+ device (Pixel, Samsung One UI, OnePlus, etc.) — compact R8-optimized signed APK:**

- **Direct APK Download:** [**`ClearLens-v3.0.0.apk` (1.8 MB)**](https://github.com/teakfool/ClearLens/raw/main/releases/ClearLens-v3.0.0.apk)
- **GitHub Release Page:** [ClearLens v3.0.0 Release](https://github.com/teakfool/ClearLens/releases/tag/v3.0.0)
- **SHA-256:** `2fe12397e58f807727664660f979277b957b567e29df48d6ec24ff43e62205d7`

---

## How ClearLens 3.0 Actually Changes Fonts & Views Outside the App

A plain transparent overlay view drawn over other apps can only tint or darken the screen—it cannot resize web pages or text in Chrome by itself. **ClearLens 3.0 solves this by driving two native Android system engines directly from your eyeglass prescription**, paired with an optional clarity veil:

| Engine | Android API Used | What It Actually Does Outside ClearLens |
| :--- | :--- | :--- |
| **1. System-Wide Font Scaling** | `Settings.System.FONT_SCALE` (`WRITE_SETTINGS`) | **Resizes real fonts (`1.00x – 2.00x`) across Chrome, browsers, Gmail, Messages, and every Android app** to match your reading diopter (`+D`). Automatically snapshots and restores your phone's exact original font size the instant you pause or stop ClearLens. |
| **2. Hardware GPU Full-Screen Zoom** | `AccessibilityService.MagnificationController` | **Smoothly zooms the entire real screen (`1.00x – 3.00x`) at native 60–120 fps** using Android's SurfaceFlinger GPU compositor—enlarging websites, PDFs, fine print, and images with zero screen-recording prompts. Resets cleanly to `1.0x` on stop. |
| **3. Optional Clarity & Glare Veil** | Touch-through `TYPE_APPLICATION_OVERLAY` | Defaults to **Crystal Clear** (near-zero tint) and has its own **ON / OFF** switch so you can run pure font scaling + GPU zoom with **zero colored tint**—or add subtle daylight/warm anti-glare comfort when reading at night. |

---

## What's New in ClearLens 3.0

- **Crisp Light Blue & White Palette + Live Light/Dark Theme Switch**: Clean Ice White (`#F4F9FF`), Pure White cards (`#FFFFFF`), Optical Sky Blue (`#0EA5E9`), and a 1-tap Sun/Moon switch (plus `Light | Dark | Auto` selector) that themes the app, Edge Capsule, Bottom Drawer, and HUD together.
- **Brand-New Sky Blue & White Eyeglasses Icon**: Replaced the green icon with a clean optical sky-blue and pure-white twin-lens icon.
- **Scroll-Linked Prescription (`Scroll-Rx`)**: Scroll naturally inside browsers & apps while ClearLens adapts GPU zoom and font scaling in `0.25D` increments—or slide up/down directly on the translucent Sky Blue vertical **Edge Capsule** or launch 1-tap **Scroll-to-Tune**.
- **Independent Font / Zoom / Tint Controls**: Toggle **System Font Size**, **Full-Screen GPU Zoom**, and **Clarity Veil** independently from either the **Font & Zoom** tab or the bottom-anchored **Floating Drawer**.

---

## UI & Overlay Screenshots

<table>
  <tr>
    <td align="center" width="50%">
      <img src="docs/screenshots/01-main-settings.png" alt="ClearLens 3.0 Light Blue and White Studio UI" width="340" /><br/>
      <b>1. Light Blue &amp; White Studio UI</b><br/>
      <sub>Live browser font/zoom preview, horizontal precision diopter dial (<code>-6.0D</code> to <code>+4.5D</code>), 1-tap Light/Dark toggle, 3 readiness pills, and 2×2 Optometry Rx grid.</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/screenshots/02-dark-mode-font-zoom.png" alt="ClearLens 3.0 Dark Mode and Font & Zoom Controls" width="340" /><br/>
      <b>2. Dark Mode • Font &amp; Zoom Engine</b><br/>
      <sub>Deep Sapphire &amp; Luminous Sky Blue dark theme with dedicated controls for System-Wide Font Scaling (<code>1.0x–2.0x</code>), GPU Full-Screen Zoom (<code>1.0x–3.0x</code>), and optional Crystal Clear veil.</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="docs/screenshots/03-floating-menu.png" alt="Enlarged Chrome Browser Text with Light Blue Bottom Floating Drawer" width="340" /><br/>
      <b>3. Enlarged Chrome View + Floating Drawer</b><br/>
      <sub>Real enlarged browser typography with zero muddy tint wash, Light Blue &amp; White Edge Capsule, and bottom-anchored drawer for on-the-fly Font, Zoom &amp; Rx adjustments.</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/screenshots/04-scroll-to-tune.png" alt="Full-Screen Scroll-to-Tune Calibration Over Chrome" width="340" /><br/>
      <b>4. Live Scroll-to-Tune &amp; Diopter HUD</b><br/>
      <sub>Swipe up or down anywhere over your live webpage to dial prescription, font scale, and GPU zoom smoothly, then tap <b>Lock &amp; Resume Browsing</b>.</sub>
    </td>
  </tr>
</table>

---

## Installation & Setup (Android)

1. Download [**`ClearLens-v3.0.0.apk`**](https://github.com/teakfool/ClearLens/raw/main/releases/ClearLens-v3.0.0.apk) on your Android device (Android 10 / API 29 or newer).
2. Open the `.apk` file and allow **"Install unknown apps"** if prompted.
3. Open **ClearLens** and grant the permissions that power real cross-app reading:
   - **Overlay** (`Display over other apps`) — required for the floating Edge Capsule, Bottom Drawer, and optional clarity veil.
   - **Enable Font** (`Modify system settings`) — **enables real system-wide font scaling inside Chrome, Messages, Gmail & all apps** (auto-restores your original font size on Stop!).
   - **Enable Zoom** (`Accessibility → ClearLens Optical Zoom & Scroll-Rx`) — **enables native 60–120 fps GPU full-screen optical magnification & live Scroll-Rx** (privacy-first: `canRetrieveWindowContent="false"`).
4. Dial in your reading prescription (e.g., `+2.00D`) and tap **Launch ClearLens Overlay**, then open Chrome or any app!

---

## Project Architecture

```text
ClearLens/
├── app/src/main/
│   ├── AndroidManifest.xml                      # SYSTEM_ALERT_WINDOW, WRITE_SETTINGS, specialUse FGS, ClearLensScrollService
│   ├── res/xml/accessibility_scroll_service.xml # canControlMagnification="true", typeViewScrolled, canRetrieveWindowContent="false"
│   └── java/com/clearlens/app/
│       ├── model/
│       │   ├── PrescriptionProfile.kt           # AppThemeMode, EyeglassPrescription, LensSettings (Font+Zoom+Tint), BuiltInPresets
│       │   └── OverlayState.kt                  # Service, drawer, Scroll-Tune, GPU Zoom & applied Font Scale state
│       ├── engine/
│       │   ├── PrescriptionCalculator.kt        # Maps clinical Rx -> real systemFontScale (1.0–2.0x), GPU zoom (1.0–3.0x) & clarity
│       │   ├── SystemFontScaleManager.kt        # Safely modifies & auto-restores Settings.System.FONT_SCALE across all apps
│       │   ├── ScrollPrescriptionEngine.kt      # Translates app scroll & capsule drags into quantized 0.25D shifts
│       │   └── OpticalImageProcessor.kt         # Unsharp-mask & directional optical processing utilities
│       ├── data/
│       │   └── LensSettingsRepository.kt        # SharedPreferences + StateFlow shared across Activity & Services
│       ├── service/
│       │   ├── LensOverlayService.kt            # Foreground service coordinating debounced Font Scale, theme-synced capsule & drawer
│       │   ├── ClearLensScrollService.kt        # AccessibilityService driving native GPU MagnificationController & App-Scroll Rx
│       │   ├── FilterOverlayView.kt             # Optional full-screen touch-through clarity & glare veil
│       │   ├── FloatingWidgetView.kt            # Light Blue & White (or Dark Sapphire) translucent vertical Edge Capsule
│       │   ├── FloatingMenuView.kt              # Theme-synced bottom-anchored drawer with direct Font, GPU Zoom & Rx controls
│       │   ├── DiopterHudView.kt                # Auto-fading Sky Blue HUD showing live Diopter, Font & Zoom values
│       │   └── ScrollTuneOverlayView.kt         # 1-tap full-screen scroll-to-calibrate overlay
│       └── ui/
│           ├── MainActivity.kt                  # Overlay, WRITE_SETTINGS, Notification & Accessibility permission flows
│           ├── MainViewModel.kt                 # Reactive state holder with Light/Dark theme switcher
│           ├── theme/Theme.kt                   # Light Blue & White + Dark Sapphire Material 3 dual palette
│           └── screens/
│               ├── MainDashboardScreen.kt       # 3-tab studio UI (Prescription | Font & Zoom | Scroll & Theme)
│               └── Components.kt                # OpticalStageHeroCard, OptometryStepperCard, StudioSliderRow, Info Dialog
└── docs/screenshots/                            # ClearLens v3.0 Light & Dark UI screenshots
```

---

## Optical Physics & Medical Notice

Physical prescription eyeglasses use curved optical lenses to bend (refract) light rays so an eye with presbyopia, hyperopia, or myopia can focus sharply at close range. Because a standard smartphone display emits light from a single flat glass plane, **pure software alone cannot physically refocus light rays** without attaching external microlens/light-field hardware to the glass.

Instead, **ClearLens 3.0** uses the strongest native software capabilities available on unrooted Android phones—**real system-wide font scaling**, **hardware-accelerated full-screen GPU magnification**, **scroll-linked prescription control**, and **optional anti-glare comfort**—to make browsing and reading dramatically easier without glasses. *ClearLens is an accessibility and visual-aid utility and is not a certified medical device.*

---

## License

Released under the [MIT License](LICENSE).
