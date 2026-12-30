# GTS2 AutoPilot

Android application scaffold for Lenovo TB321FU / Grand Truck Simulator 2.

## Current status
- Android project structure and Gradle build configured.
- Accessibility service declaration included; user must enable it manually in Android Settings.
- Emergency-stop placeholder included.
- **No autonomous driving logic exists yet.** This initial version is a buildable foundation only.

## Build
The GitHub Actions workflow builds with JDK 17 and Gradle 8.7.

APK output: app/build/outputs/apk/debug/app-debug.apk

## Next development stage
Implement user-controlled touch calibration and screen-state detection. Keep a reliable emergency stop and validate driving logic before unattended control.
