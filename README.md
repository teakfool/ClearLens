<div align="center">

# ClearLens

### Android Prescription Vision & Reading Glasses Overlay

*Read your phone comfortably without reaching for your reading glasses — customizable eyeglass prescription calibration, live optical magnifier & sharpening lens, pinhole glare-reduction reading band, translucent floating widget, and on-the-fly adjustment menu.*

[![Android](https://img.shields.io/badge/Android-10%20%E2%80%93%2015%20(API%2029%E2%80%9335)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Download APK](https://img.shields.io/badge/Download-ClearLens%20v1.0.0%20APK%20(1.8%20MB)-38BDF8?style=for-the-badge&logo=github)](https://github.com/teakfool/ClearLens/raw/main/releases/ClearLens-v1.0.0.apk)
[![License: MIT](https://img.shields.io/badge/License-MIT-2DD4BF?style=for-the-badge)](LICENSE)

<br/>

![ClearLens Overview Banner](docs/screenshots/banner-overview.png)

</div>

---

## Download APK

> **Ready to install on any Android 10+ device (Pixel, Samsung One UI, OnePlus, etc.) — compact R8-optimized 1.8 MB signed APK:**

- **Direct APK Download:** [**`ClearLens-v1.0.0.apk` (1.8 MB)**](https://github.com/teakfool/ClearLens/raw/main/releases/ClearLens-v1.0.0.apk)
- **GitHub Release Page:** [ClearLens v1.0.0 Release](https://github.com/teakfool/ClearLens/releases/tag/v1.0.0)
- **SHA-256:** `4bbee41085da3a408a8c2196d60ae4ea982a9d5a33efbc0e64476852cf9f1cb7`

---

## What Is ClearLens?

**ClearLens** is an Android system-wide overlay app designed to help you read your smartphone screen comfortably when you take your reading glasses off (or leave them in another room).

Rather than forcing you into a separate reader app, ClearLens runs as a lightweight overlay **on top of every app on your phone** — eBooks, web browsers, news articles, text messages, emails, and PDFs. It opens immediately to a full prescription & filter dashboard with a prominent **Launch ClearLens Overlay** button. Once launched, a **transparent, edge-snapping floating widget** stays subtly accessible over your apps; tap it at any time to open a **Floating Quick-Adjust Menu** and dial in diopter strength, zoom, edge sharpening, contrast, or color filters on the fly.

---

## Key Features

### 1. Eyeglass Prescription (`Rx`) Calibration Engine
- Configure your real prescription values in **0.25D** clinical steps:
  - **Sphere (`SPH`)**: `-6.00D` to `+4.00D` (Presbyopia / Hyperopia / Myopia)
  - **Reading `ADD`**: `+0.00D` to `+3.50D` (near-vision boost)
  - **Cylinder (`CYL`) & Axis (`0°–180°`)**: Astigmatism directional sharpening kernel aligned to your blur meridian
  - **Reading Distance**: `20 cm – 50 cm` phone holding distance compensation
- **Auto-Calibration (`PrescriptionCalculator`)** translates your prescription into balanced magnification, radial unsharp-mask sharpening, contrast gain, and glare reduction — while allowing manual override of every single parameter.
- **6 One-Tap Presets**: `+1.25 Light`, `+2.00 Reader`, `+3.00 Strong`, `-1.50 Myopia`, `Astigmatism`, and `Night Read`.
- **Live Jaeger Reading Preview**: Test your settings on real fine print directly inside the launch screen with a 1-tap `Lens ON / Original` comparison toggle before starting the overlay.

### 2. Three Optical Overlay Modes
| Mode | How It Works | Touch Behavior |
| :--- | :--- | :--- |
| **Live Magnifier Lens** | Captures the reading zone underneath via `MediaProjection` + `ImageReader` and renders a draggable optical reading lens above it with **1.0x–4.0x magnification**, **real-time 3×3 unsharp-mask edge sharpening**, **anisotropic astigmatism axis compensation**, contrast expansion, and warm tinting. | Scroll & tap normally right inside the teal **Reading Zone** reticle beneath the lens (zero feedback loop!). |
| **Pinhole Reading Band** | Masks peripheral glare above and below your active reading strip (`FilterOverlayView`), mimicking the **optical pinhole effect** to reduce crowding and narrow pupil aperture for sharper perceived focus. | **100% touch-through** across the entire screen — no screen capture required. |
| **Full-Screen Clarity Filter** | Applies customizable optical color filters (`Crystal Clear`, `Warm Paper`, `Amber Blue-Block`, `Crisp High-Contrast`, `Night Soft`, `Cool Daylight`) and anti-glare dimming over the whole display. | **100% touch-through** across the entire screen. |

### 3. Transparent Floating Widget & On-the-Fly Floating Menu
- **Translucent Floating Bubble (`FloatingWidgetView`)**: Customizable opacity (`20% – 95%`), displays your active diopter badge (e.g., `+2.0D`), drags smoothly anywhere, and snaps gently to the nearest left/right edge so it never blocks your text.
- **Floating Quick-Adjust Menu (`FloatingMenuView`)**: Tap the floating widget from inside *any* app to:
  - Toggle the lens **ON / OFF** instantly
  - Step prescription strength **`− 0.25D` / `+ 0.25D`**
  - Switch between **Filter**, **Aperture**, and **Magnifier** modes
  - Tap quick presets (`+1.25`, `+2.00`, `+3.00`, `Night`)
  - Drag live sliders for **Magnification**, **Edge Sharpening**, **Contrast Boost**, **Warm / Blue-Light Filter**, **Anti-Glare Dimming**, and **Reading Band Position**
  - Jump back to **Full Settings** or **Stop Overlay** cleanly

---

## UI & Overlay Screenshots

<table>
  <tr>
    <td align="center" width="50%">
      <img src="docs/screenshots/01-main-settings.png" alt="Main Launch & Prescription Settings Screen" width="340" /><br/>
      <b>1. Main Launch &amp; Prescription Settings</b><br/>
      <sub>Opens directly to all Rx controls, presets, live Jaeger reading preview, fine-tune sliders, and sticky Launch CTA.</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/screenshots/02-floating-widget.png" alt="Translucent Floating Widget and Pinhole Reading Band" width="340" /><br/>
      <b>2. Translucent Floating Widget &amp; Pinhole Reading Band</b><br/>
      <sub>Touch-through pinhole reading band reduces peripheral glare while the translucent <code>+2.0D</code> widget stays docked on the edge.</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="docs/screenshots/03-floating-menu.png" alt="Floating Quick-Adjust Menu over a Reading App" width="340" /><br/>
      <b>3. On-the-Fly Floating Quick-Adjust Menu</b><br/>
      <sub>Tap the floating widget over any app to step diopters (<code>±0.25D</code>), switch lens modes, or adjust live sliders without leaving your page.</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/screenshots/04-reading-lens-overlay.png" alt="Live Magnifier Reading Lens with Target Reading Zone" width="340" /><br/>
      <b>4. Live Magnifier &amp; Sharpening Lens</b><br/>
      <sub>Draggable optical glass lens magnifies and sharpens the scroll-through reading zone directly underneath it in real time.</sub>
    </td>
  </tr>
</table>

---

## Installation & Setup (Android)

1. Download [**`ClearLens-v1.0.0.apk`**](https://github.com/teakfool/ClearLens/raw/main/releases/ClearLens-v1.0.0.apk) on your Android device (Android 10 / API 29 or newer).
2. Open the downloaded `.apk` file and allow **"Install unknown apps"** for your browser or file manager if prompted.
3. Launch **ClearLens**:
   - Dial in your eyeglass prescription (or choose a quick preset like `+2.00 Reader`) and test clarity in the **Live Reading Preview** card.
   - Tap **Grant Overlay Permission** (one-time Android `Display over other apps` permission).
   - Tap **Launch ClearLens Overlay** — if using **Live Magnifier Lens**, approve Android's screen-capture prompt once (selecting **Entire screen** for full-screen magnification).
4. Switch to any app you want to read and tap the translucent floating **`+2.0D`** bubble anytime to fine-tune settings on the fly!

> **Android 14 / 15 / Samsung One UI Compatibility:** ClearLens declares proper `specialUse` and `mediaProjection` foreground service types and registers `MediaProjection.Callback` before virtual display creation to comply with Android 14–15 security requirements.

---

## Project Organization & Architecture

```text
ClearLens/
├── app/src/main/
│   ├── AndroidManifest.xml                    # Overlay & FGS (specialUse + mediaProjection) declarations
│   └── java/com/clearlens/app/
│       ├── ClearLensApplication.kt            # Repository initialization
│       ├── model/
│       │   ├── PrescriptionProfile.kt         # EyeglassPrescription, LensSettings, LensMode, ColorFilterPreset, BuiltInPresets
│       │   └── OverlayState.kt                # Live service & capture runtime status
│       ├── engine/
│       │   ├── PrescriptionCalculator.kt      # Clinical Rx (SPH, ADD, CYL, Axis, Distance) -> optical calibration
│       │   └── OpticalImageProcessor.kt       # Real-time 3x3 unsharp mask + directional astigmatism kernel + contrast/tint
│       ├── data/
│       │   └── LensSettingsRepository.kt      # SharedPreferences + StateFlow live sync between UI & overlay service
│       ├── service/
│       │   ├── LensOverlayService.kt          # Foreground service orchestrating WindowManager overlay layers
│       │   ├── ScreenCaptureManager.kt        # MediaProjection + VirtualDisplay + ImageReader real-time pipeline
│       │   ├── FilterOverlayView.kt           # Touch-through full-screen filter & Pinhole Reading Band
│       │   ├── MagnifierLoupeView.kt          # Draggable optical reading lens + touch-through TargetReticleView
│       │   ├── FloatingWidgetView.kt          # Translucent edge-snapping eyeglasses widget with diopter badge
│       │   └── FloatingMenuView.kt            # On-the-fly floating quick-adjust menu
│       └── ui/
│           ├── MainActivity.kt                # Permission orchestration (Overlay, Notifications, MediaProjection)
│           ├── MainViewModel.kt               # Reactive dashboard state holder
│           ├── theme/Theme.kt                 # High-legibility dark-optical Material 3 theme
│           └── screens/
│               ├── MainDashboardScreen.kt     # Full-settings launch screen + sticky Launch CTA
│               └── Components.kt              # Live Jaeger preview card, Rx steppers, optical info dialog
├── app/src/test/java/com/clearlens/app/
│   ├── PrescriptionCalculatorTest.kt          # Unit tests for diopter & astigmatism calibration
│   └── OpticalImageProcessorTest.kt           # Unit tests for unsharp mask, contrast, glare, & tint filters
└── docs/screenshots/                          # UI & overlay documentation screenshots
```

---

## Building from Source

### Prerequisites
- **JDK 17** or **JDK 21**
- **Android SDK** with Platform `android-35` and Build Tools `35.0.0` (or Android Studio Ladybug+)

### Commands

```bash
# Clone the repository
git clone https://github.com/teakfool/ClearLens.git
cd ClearLens

# Run unit tests (PrescriptionCalculator & OpticalImageProcessor)
./gradlew testDebugUnitTest

# Build debug & release APKs
./gradlew assembleDebug assembleRelease
```

Compiled APKs are output to:
- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release.apk`

---

## Optical Science & Medical Notice

A standard smartphone display emits light from a fixed physical glass plane, so a software-only screen overlay cannot physically refract light rays the way prescription glass lenses or specialized light-field microlens arrays do.

Instead, **ClearLens** combines proven software visual-assistance techniques mapped to your prescription parameters:
- **Angular magnification** matched to positive reading diopters (`+D`) and holding distance
- **High-frequency edge sharpening (unsharp mask)** & **directional astigmatism axis contrast** to counteract perceived letterform blur
- **Pinhole reading-band peripheral glare masking** to encourage natural pupil constriction (increasing depth of field) and reduce visual crowding
- **Warm/amber spectral filtering and anti-glare luminance control** to minimize eye fatigue

*ClearLens is a visual-aid accessibility utility intended to make everyday phone reading more comfortable without glasses. It is not a certified medical device and does not replace regular eye exams or prescribed corrective eyewear for driving or safety-critical activities.*

---

## License

Released under the [MIT License](LICENSE).
