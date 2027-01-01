# Gesture Launcher

**Gesture Launcher** is an Android utility app that intercepts touch gestures along customizable screen edge zones and executes system actions, launches apps, opens a floating Quick Note pop-up, triggers Circle to Search, or runs optional privileged shell commands via Shizuku.

- **Version:** 2.5 (`versionCode = 3`)
- **Application ID:** `com.aistudio.gesturelauncher.npinal`
- **Namespace / Source Package:** `com.mahadi.gesturelauncher`
- **Android SDK:** `minSdk = 24` (Android 7.0) · `targetSdk = 36` · `compileSdk = 36.1`
- **Language & UI:** Java (source/target 11), XML Views with Material Design 3, Edge-to-Edge layout

---

## Key Features

### 1. Four Independent Gesture Zones
Configure size, offsets/insets, enable/disable toggles, and gesture timings independently for each screen edge, with a live, density-independent preview overlay that matches runtime hit-zones:
- **Bottom Bar** (enabled by default) — single tap, double tap, long press, swipe left, swipe right
- **Top Bar** (enabled by default) — single tap, double tap, long press, swipe left, swipe right *(downward swipe expands notifications)*
- **Left Edge** (disabled by default) — single tap, double tap, long press, swipe left, swipe right, swipe up, swipe down
- **Right Edge** (disabled by default) — single tap, double tap, long press, swipe left, swipe right, swipe up, swipe down

### 2. Per-Zone Recognition Timings
Each zone has its own isolated timing sliders (with clamped values and debounced saving):
- **Single Tap Delay** (default: `250 ms`, range: `50–400 ms`)
- **Double Tap Window** (default: `300 ms`, range: `150–500 ms`)
- **Long Press Delay** (default: `500 ms`, range: `200–1500 ms`)

### 3. Available Actions
Assign any of the 13 built-in actions to a gesture slot:
1. **None (Disabled)**
2. **Launch App** (searchable installed-app picker)
3. **Take Screenshot** *(Android 9 / API 28+)*
4. **Expand Notifications**
5. **Lock Screen** *(Android 9 / API 28+)*
6. **Increase Volume**
7. **Decrease Volume**
8. **Increase Brightness** *(requires Write Settings permission)*
9. **Decrease Brightness** *(requires Write Settings permission)*
10. **Toggle Auto-Rotation** *(requires Write Settings permission)*
11. **Quick Note Pop-up** *(requires Overlay permission)*
12. **Circle to Search** *(requires Google app set as Default Digital Assistant)*
13. **Additional Runner** *(runs custom `sh -c` commands via Shizuku)*

### 4. Floating Quick Note Pop-up
- Draggable, auto-saving floating note card powered by `TYPE_APPLICATION_OVERLAY` (API 26+) with `TYPE_PHONE` fallback on API 24–25.
- Toggles window focus automatically so typing and selection work when expanded, while staying non-focusable when minimized into a floating bubble.
- Drag, minimize, and orientation-change coordinates are clamped to keep the popup inside visible screen bounds.
- Built-in clipboard ribbon: **Select All**, **Copy**, **Cut**, **Paste**, and **Clear All**.

### 5. Shizuku Additional Runner (Optional)
- Executes user-configured shell commands via Shizuku in the background with a 15-second timeout and bounded executor.
- Parallel stdout/stderr draining and leak-safe `UserService` binding/unbinding.
- Warning banner inside the command editor with **Save**, **Test**, **Clear**, and **Cancel** actions.
- Shell commands are stored separately in `ShizukuRunnerPrefs.xml` and excluded from cloud backup and device transfer.

### 6. Appearance & Stability
- **Material 3 Theme:** Follow System Theme, Light Mode, or Dark Mode applied at startup in `GestureLauncherApp`.
- **Background Keep-Alive:** Optional battery optimization settings shortcut (prompted at most once) and `ELAPSED_REALTIME` keep-alive receiver that pauses rescheduling whenever the master trigger or Accessibility Service is disabled.
- **Accessibility & TalkBack:** Labeled form inputs, explicit content descriptions, and minimum `48dp` interactive touch targets.

---

## Permissions & Privacy

| Permission / API | Purpose | Required? |
| --- | --- | --- |
| **Accessibility Service** (`BIND_ACCESSIBILITY_SERVICE`) | Detects edge touch gestures, executes global actions (screenshot, notifications, lock screen), and keeps hit-zones aligned across window changes. | Yes (core engine) |
| **Draw Over Other Apps** (`SYSTEM_ALERT_WINDOW`) | Displays the floating Quick Note pop-up overlay. | Only for Quick Notes |
| **Modify System Settings** (`WRITE_SETTINGS`) | Adjusts screen brightness and toggles auto-rotation. | Only for brightness / rotation |
| **Shizuku** (`INTERACT_ACROSS_USERS_FULL` provider) | Executes optional Additional Runner shell commands. | Only for Additional Runner |
| **Package Visibility** (`<queries>`) | Lists launchable apps in the app picker and checks for the Google app (Circle to Search). | Automatic (Android 11+) |

### Privacy & Security Safeguards
- **Prominent Disclosure:** Opening Accessibility settings from the app displays an explicit disclosure dialog requiring user consent (`I Agree / Continue`) before redirecting to system settings.
- **Minimal Accessibility Scope:** Configured with `typeWindowStateChanged|typeWindowsChanged`, `flagDefault|flagRetrieveInteractiveWindows`, `canRetrieveWindowContent="false"`, and `canRequestFilterKeyEvents="false"`. No screen text or key presses are read or stored.
- **Backup Exclusions:** `backup_rules.xml` (API ≤ 30) and `data_extraction_rules.xml` (API 31+) exclude `GestureLauncherPrefs.xml` and `ShizukuRunnerPrefs.xml` from cloud backup, and exclude `ShizukuRunnerPrefs.xml` from device-to-device transfer.
- **Android 14+ Receiver Safety:** Internal config broadcasts use `ContextCompat.registerReceiver(..., ContextCompat.RECEIVER_NOT_EXPORTED)`.

---

## Project Structure

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/mahadi/gesturelauncher/
│   ├── GestureLauncherApp.java          # App startup & theme initialization
│   ├── MainActivity.java                # Zone pager, master toggle & live previews
│   ├── SettingsActivity.java            # Global settings host activity
│   ├── GlobalSettingsFragment.java      # Permissions, disclosure, Shizuku & theme UI
│   ├── HorizontalBarBaseFragment.java   # Shared logic for Bottom/Top bar settings
│   ├── BottomBarFragment.java           # Bottom bar keys & defaults
│   ├── TopBarFragment.java              # Top bar keys & defaults
│   ├── EdgeZoneBaseFragment.java        # Shared logic for Left/Right edge settings
│   ├── LeftEdgeFragment.java            # Left edge keys & defaults
│   ├── RightEdgeFragment.java           # Right edge keys & defaults
│   ├── NavbarAccessibilityService.java  # Overlay hit-zones, gesture engine & Quick Notes
│   ├── KeepAliveReceiver.java           # Keep-alive alarm & accessibility state helper
│   ├── ShizukuRunnerManager.java        # Shizuku execution, dialog & runner prefs
│   ├── ShellUserService.java            # AIDL-backed Shizuku user service
│   ├── CircleToSearchHelper.java        # Circle to Search trigger & assistant checks
│   ├── AppPickerDialogHelper.java       # Searchable Material 3 app picker dialog
│   ├── BatteryOptimizationUtil.java     # Battery exemption prompt & settings shortcut
│   ├── GestureActions.java              # Action IDs & filter-free dropdown adapter
│   ├── PrefsKeys.java                   # SharedPreferences key constants
│   └── SliderUtils.java                 # Slider clamping & delay conversion helpers
└── res/
    ├── layout/                          # Shared zone, settings, dialog & Quick Note layouts
    ├── values/                          # Strings, colors, dimensions & light theme
    ├── values-night/                    # Dark theme & semantic status colors
    └── xml/                             # Accessibility config & backup rules
```

---

## Dependencies

Key libraries (managed via `gradle/libs.versions.toml`):
- AndroidX AppCompat `1.7.0`, Core KTX `1.18.0`, Activity `1.10.1`, Lifecycle Runtime KTX `2.8.7`
- Material Components for Android `1.12.0`
- Shizuku API & Provider `13.1.5`
- LSPosed HiddenApiBypass `6.1`
- Testing: JUnit `4.13.2`, Robolectric `4.16.1`, AndroidX Test Core/JUnit/Runner, Espresso `3.7.0`

---

## Getting Started & Commands

### Prerequisites
- Android Studio / JDK 11+
- Android SDK Platform 36.1
- Physical device or emulator running **Android 7.0 (API 24)** or higher *(Shizuku app required only if using Additional Runner)*

### Build & Run Tests
```bash
# Run local unit & Robolectric tests
./gradlew :app:testDebugUnitTest

# Assemble debug APK
./gradlew :app:assembleDebug
```

### First-Time Setup on Device
1. Open **Gesture Launcher** and navigate to **Engine Settings**.
2. Tap **Enable Accessibility Service**, read and accept the disclosure dialog, and enable **Gesture Launcher** in Android Accessibility settings.
3. *(Optional)* Grant **Draw Over Other Apps** if you plan to use **Quick Note Pop-up**.
4. *(Optional)* Grant **Modify System Settings** if you assign brightness or auto-rotation gestures.
5. *(Optional)* Configure **Battery Optimization** exemption to help prevent the OS from stopping the service in the background.
6. *(Optional)* Tap **Shizuku Family** to grant Shizuku permission for **Additional Runner** shell commands.
