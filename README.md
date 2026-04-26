# CalcPro — Production-Ready Android Calculator

A fully featured, Play Store-ready calculator app built with **Kotlin + Jetpack Compose + MVVM**.

---

## 📁 Project Structure

```
CalcPro/
├── app/
│   ├── build.gradle                          # App dependencies & build config
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/calcpro/calculator/
│           ├── model/
│           │   ├── CalculatorModels.kt        # Sealed classes: Actions, State, Operations
│           │   └── CalculatorDatabase.kt      # Room DB, Entity, DAO
│           ├── viewmodel/
│           │   └── CalculatorViewModel.kt     # MVVM ViewModel — all business logic
│           ├── utils/
│           │   ├── CalculatorEngine.kt        # Pure math engine (testable)
│           │   ├── FeedbackUtils.kt           # Haptics, clipboard, DataStore prefs
│           │   └── CalculatorRepository.kt    # Data layer abstraction
│           └── ui/
│               ├── MainActivity.kt            # Single activity entry point
│               ├── theme/
│               │   ├── Color.kt               # All color tokens
│               │   └── Theme.kt               # Material3 light/dark themes
│               ├── components/
│               │   ├── CalculatorButton.kt    # Reusable animated button
│               │   ├── CalculatorDisplay.kt   # Top display with copy button
│               │   ├── HistoryPanel.kt        # Bottom sheet history list
│               │   ├── SettingsDialog.kt      # Sound/vibration toggles
│               │   └── BannerAd.kt            # AdMob banner component
│               └── screens/
│                   └── CalculatorScreen.kt    # Root screen + button grid
└── build.gradle                               # Root build config
```

---

## 🚀 Step-by-Step Setup

### Prerequisites
- **Android Studio Hedgehog** (2023.1.1) or newer
- **JDK 17** (bundled with Android Studio)
- **Android SDK 34** (install via SDK Manager)
- **Gradle 8.2+** (auto-downloaded)

### Step 1 — Open the Project
1. Launch Android Studio
2. Click **File → Open**
3. Navigate to the `CalculatorApp/` folder and click **OK**
4. Wait for Gradle sync to complete (first sync downloads ~200MB of dependencies)

### Step 2 — Verify SDK Setup
1. Go to **File → Project Structure → SDK Location**
2. Make sure Android SDK path is set (usually `~/Library/Android/sdk` on macOS)
3. In **SDK Manager**, ensure these are installed:
   - Android 14 (API 34) — SDK Platform
   - Android Build Tools 34.0.0

### Step 3 — Run on Emulator or Device
```bash
# From terminal (or use the green ▶ button in Android Studio)
./gradlew installDebug
```
Or press **Shift+F10** / click the green ▶ Run button.

---

## 🔧 AdMob Setup (Monetization)

> Skip this section if you don't want ads.

### Step 1 — Create AdMob Account
1. Go to https://admob.google.com
2. Sign in with your Google account
3. Click **Add App** → Android → Enter app name "CalcPro"

### Step 2 — Get Your IDs
From the AdMob dashboard, copy:
- **App ID**: looks like `ca-app-pub-XXXXXXXXXXXXXXXX~XXXXXXXXXX`
- **Ad Unit ID**: looks like `ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX`

### Step 3 — Replace Test IDs
Open `AndroidManifest.xml` and replace:
```xml
android:value="ca-app-pub-3940256099942544~3347511713"
```
With your real **App ID**.

Open `BannerAd.kt` and replace:
```kotlin
adUnitId = "ca-app-pub-3940256099942544/6300978111"
```
With your real **Ad Unit ID**.

> ⚠️ **Never publish with test IDs** — your AdMob account may be suspended.

---

## 📦 Building the APK / AAB

### Debug APK (for testing)
```bash
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

### Release AAB (for Play Store — recommended)
#### Step 1 — Create a Keystore
```bash
keytool -genkey -v \
  -keystore calcpro-release-key.jks \
  -alias calcpro \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```
Store this `.jks` file **safely** — you need it for every future update.

#### Step 2 — Configure Signing in build.gradle
In `app/build.gradle`, add inside `android {}`:
```groovy
signingConfigs {
    release {
        storeFile file("../calcpro-release-key.jks")
        storePassword "YOUR_STORE_PASSWORD"
        keyAlias "calcpro"
        keyPassword "YOUR_KEY_PASSWORD"
    }
}
buildTypes {
    release {
        signingConfig signingConfigs.release
        // ... existing config
    }
}
```

> 💡 For security, use environment variables or `local.properties` instead of hardcoding passwords.

#### Step 3 — Build Release AAB
```bash
./gradlew bundleRelease
# Output: app/build/outputs/bundle/release/app-release.aab
```

#### Step 4 — Verify the AAB
```bash
# Install bundletool from https://github.com/google/bundletool/releases
java -jar bundletool.jar validate --bundle=app-release.aab
```

---

## 🏪 Play Store Listing

### App Details
| Field | Value |
|-------|-------|
| **App name** | CalcPro - Smart Calculator |
| **Short description** | Fast, clean calculator with history & dark mode |
| **Category** | Tools |
| **Content rating** | Everyone |
| **Price** | Free (with optional ads) |

### Full Description
```
CalcPro is the last calculator you'll ever need.

✦ CLEAN & FAST
Lightning-fast calculations with a beautifully minimal interface. No clutter, no confusion — just pure calculation power.

✦ SMART DISPLAY
Large, readable display with real-time expression preview. Always know what you're calculating.

✦ CALCULATION HISTORY
Never lose a result again. CalcPro automatically saves your last 50 calculations so you can reference them anytime.

✦ FULL OPERATION SET
• Basic: +, −, ×, ÷
• Advanced: %, x², √
• Toggle positive/negative
• Decimal precision

✦ DARK MODE
Automatically matches your system theme. Easy on the eyes, day or night.

✦ COPY RESULTS
Tap the copy icon to instantly copy any result to your clipboard.

✦ HAPTIC FEEDBACK
Satisfying vibration feedback on every button press (toggle in Settings).

✦ NO PERMISSIONS REQUIRED
CalcPro only needs vibration access for haptic feedback. No camera, no contacts, no location — ever.

Built with Jetpack Compose for buttery-smooth 60fps animations.
```

### Keywords / Tags
```
calculator, math, arithmetic, scientific calculator, dark mode calculator,
calculation history, free calculator, simple calculator, percentage calculator,
square root, basic math, android calculator
```

### Screenshots Needed (for Play Store)
1. Main calculator screen (light mode)
2. Main calculator screen (dark mode)
3. History panel open
4. Settings dialog
5. Wide/tablet layout

---

## 🎨 App Icon Guidelines

Your icon is a vector drawable (`ic_launcher_foreground.xml`).

For best Play Store results, export a **512×512 PNG** version:
1. Open the vector in Android Studio's Design view
2. Use **Image Asset Studio**: Right-click `res` → New → Image Asset
3. Choose **Launcher Icons (Adaptive and Legacy)**
4. Set foreground to your vector, background to `#007AFF` (blue)
5. This auto-generates all density PNGs

**Icon Design Suggestion:**
- **Shape**: Circle or rounded square
- **Colors**: Blue (`#007AFF`) background + white calculator symbol
- **Style**: Flat, Material You compatible
- **Tools**: Use [Figma](https://figma.com) or [Canva](https://canva.com) for custom icon design

---

## ✅ Pre-Launch Checklist

Before submitting to Play Store:

- [ ] Replace test AdMob IDs with real ones
- [ ] Generate and store release keystore securely
- [ ] Build signed AAB (`bundleRelease`)
- [ ] Test on multiple screen sizes (4", 6", tablet)
- [ ] Test dark mode and light mode
- [ ] Test divide by zero and other edge cases
- [ ] Verify history saves and clears correctly
- [ ] Run lint: `./gradlew lint`
- [ ] Run tests: `./gradlew test`
- [ ] Set `versionCode` and `versionName` in `build.gradle`
- [ ] Prepare 2-8 screenshots in required dimensions
- [ ] Write your Play Store listing (use description above as base)
- [ ] Set up a Privacy Policy URL (required by Google even for no-data apps)

---

## 💡 Bonus: Unique Feature Suggestions

Here's how to make CalcPro stand out from the 10,000 other calculators:

| Feature | Implementation Idea |
|---------|---------------------|
| **Gesture calculator** | Swipe up/down to undo/redo; swipe left to delete |
| **Unit converter** | Add a tab to convert currency, distance, temperature |
| **Formula memory** | Let users save frequently-used formulas (e.g., tax rate %) |
| **Tip calculator** | Dedicated tip + split bill mode — very popular feature |
| **Voice input** | Use SpeechRecognizer API to speak calculations |
| **Widget** | Home screen widget showing last result + basic input |
| **Themes** | Offer 5+ color themes (Midnight, Ocean, Forest, etc.) |
| **Expression history** | Show full expression tree instead of just result |
| **Scientific mode** | Add sin, cos, tan, log — toggle between basic/scientific |
| **Currency rates** | Live exchange rates using a free API (e.g., exchangerate-api.com) |

---

## 🐛 Running Tests

```bash
# Unit tests (no device needed)
./gradlew test

# Instrumented tests (requires emulator or device)
./gradlew connectedAndroidTest

# Lint checks
./gradlew lint

# Full check
./gradlew check
```

---

## 📱 Minimum Requirements

| | |
|--|--|
| **Min SDK** | Android 7.0 (API 24) |
| **Target SDK** | Android 14 (API 34) |
| **APK Size** | ~8–12 MB (release, minified) |
| **RAM** | ~50MB at runtime |
| **Architecture** | arm64-v8a, armeabi-v7a, x86_64 |

---

## 📄 License

```
MIT License — free to use, modify, and publish.
```

---

*Built with ❤️ using Kotlin, Jetpack Compose, Material3, Room, and AdMob.*
