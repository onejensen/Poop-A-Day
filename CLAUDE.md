# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Poop-A-Day is a dual-platform native mobile app for tracking bathroom visits. iOS is built with SwiftUI, Android with Jetpack Compose. Monetized via Google AdMob (banner + interstitial). All changes must be applied to both platforms.

**Developer:** Sozo Labs (info@sozo3d.es)
**Privacy Policy:** https://onejensen.github.io/Poop-A-Day/privacy-policy.html
**Repo:** https://github.com/onejensen/Poop-A-Day

## Build & Run

### iOS
```bash
open "iOS/Poop-A-Day/Poop-A-Day.xcodeproj"
# Cmd+R in Xcode to build and run
# Development Team: N8P74R8894
# Bundle ID: com.Sozolabs.Poop-A-Day
# Requires Google Mobile Ads SPM package (v13+)
```

### Android
```bash
cd Android && ./gradlew assembleDebug     # Build debug APK
cd Android && ./gradlew bundleRelease     # Build release AAB
cd Android && ./gradlew clean             # Clean build cache
# Or open Android/ folder in Android Studio and press Run
# Package: com.sozolabs.poop_a_day
```

## Architecture

### Four-tab navigation (Tracker / Log / Stats / Profile)
- **Tracker**: Animated toilet button that logs events with a multi-phase poop-falling animation (fall → shrink into toilet → plop sound → impact shake/splash → interstitial ad)
- **Log**: Reverse-chronological history with multi-select edit and delete all (with confirmation)
- **Stats**: Aggregated counts for today/week/month/year
- **Profile**: Total logs, streak display, dark mode toggle, export/import data, link to 3Dcalc+, app version

### Data Layer
Both platforms persist logs as JSON files (`poop_logs.json`) in local storage. No remote backend.
- **iOS**: `DataStore` (ObservableObject) with `JSONEncoder`/`JSONDecoder` to Documents directory
- **Android**: `PoopRepository` with GSON + coroutines (`Dispatchers.IO`) to app files directory

### Key Features
- **Streak tracking**: Counts consecutive days with at least one log. Shown on Tracker and Profile screens when > 1 day
- **Export/Import**: Users can backup data as JSON file and restore on another device (no account needed)
- **Plop sound**: Custom `plop.wav` plays on toilet impact
- **Splash screen**: "POOP A DAY" title with spring animation + spinning poop emoji (2s duration)
- **Tile background**: Programmatic bathroom tile pattern on all screens, adapts to dark/light mode
- **ATT (iOS)**: App Tracking Transparency prompt required for AdMob personalized ads

### Key Architectural Decisions
- No global state manager — reactive data flows from repository → screen state → UI
- Animation timing is coordinated via delayed dispatches (DispatchQueue on iOS, coroutine delay on Android)
- Theme preference stored locally (`@AppStorage` on iOS, `rememberSaveable` on Android)
- Localized to English and Spanish (iOS: `Localizable.xcstrings`, Android: `values/strings.xml` + `values-es/strings.xml`)
- Icons must be PNG without alpha channel for App Store submission

## Platform Parity

Changes to one platform must be mirrored to the other. Key paired files:

| Concept | iOS | Android |
|---------|-----|---------|
| Tracker animation | `TrackerView.swift` | `ui/TrackerScreen.kt` |
| Data persistence | `DataStore.swift` | `data/PoopRepository.kt` |
| Stats calculation | `StatsView.swift` | `ui/StatsScreen.kt` |
| Log/history | `LogView.swift` | `ui/LogScreen.kt` |
| Profile | `ProfileView.swift` | `ui/ProfileScreen.kt` |
| Splash screen | `SplashView.swift` | `ui/SplashScreen.kt` |
| Tile background | `TileBackground.swift` | `ui/TileBackground.kt` |
| Ad config | `AdConfig.swift` | `ads/AdConfig.kt` |
| Plop sound | `plop.wav` (in app bundle) | `res/raw/plop.wav` |
| Strings (EN) | `Localizable.xcstrings` | `res/values/strings.xml` |
| Strings (ES) | `Localizable.xcstrings` | `res/values-es/strings.xml` |

## AdMob Configuration

Production IDs are configured. iOS has a `useTestAds` flag in `AdConfig.swift` for testing. iOS IDs in `AdConfig.swift` + `Info.plist`. Android IDs in `ads/AdConfig.kt` + `AndroidManifest.xml`.

| | iOS | Android |
|--|-----|---------|
| App ID | `ca-app-pub-5686344303496334~5462412605` | `ca-app-pub-5686344303496334~3083661274` |
| Banner | `ca-app-pub-5686344303496334/9649069624` | `ca-app-pub-5686344303496334/8144416261` |
| Interstitial | `ca-app-pub-5686344303496334/1076311584` | `ca-app-pub-5686344303496334/3501362622` |

**App Store Privacy:** Device IDs collected by AdMob are NOT linked to user identity but ARE used for tracking (ATT required).

## Animation Pipeline (TrackerScreen)

Both platforms implement identical 3-phase animation:
1. **Fall** (0.7s iOS / 0.5s Android): Poop drops from off-screen with random rotation
2. **Shrink** (0.2s): Scale down + fade as poop "enters" toilet
3. **Impact**: Plop sound, toilet squish (spring), horizontal shake (8-step sequence), blue splash droplets (8 random angles via sin/cos), counter pop animation, haptic feedback (iOS only), then interstitial ad

## Localization

iOS uses SwiftUI's `LocalizedStringKey` (automatic for `Text("literal")`). For custom components, use `LocalizedStringKey` type instead of `String` to enable lookup.

Android uses standard `stringResource(R.string.key)` pattern.

When adding new user-facing strings, always add translations in both platforms for EN and ES.
