# GTS2 AutoPilot

Android application for Lenovo TB321FU / Grand Truck Simulator 2.

## Current version
- Accessibility service can be enabled manually in Android Settings.
- A one-tap test sends a single tap at an X/Y percentage of the current display.
- Emergency stop control is present.
- **Autonomous driving, game-state recognition, steering and throttle logic are not implemented.**

## Safe first test
1. Install the debug APK and enable GTS2 AutoPilot in Accessibility settings.
2. Open the app in landscape orientation.
3. Keep the game closed for the first test.
4. Use the default 50/50 coordinate and press the single-tap test; it should tap the center of the current screen. Do not test while a purchase, delete, or other consequential game dialog is open.
5. Next, determine the exact on-screen locations of the game's steering and throttle controls before implementing game input.

The tap uses Android AccessibilityService.dispatchGesture and requires android:canPerformGestures=true in the service configuration.

## Build
GitHub Actions uses JDK 17 and Gradle 8.7. APK output: app/build/outputs/apk/debug/app-debug.apk
