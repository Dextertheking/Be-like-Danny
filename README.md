# Be Like Danny! — Android MVP

A tiny Android hydration reminder app using your Danny photo.

## Build the APK in GitHub (no Android Studio needed)

1. Create a GitHub account if you don't already have one.
2. Create a new repository, for example `be-like-danny`.
3. Upload the contents of this project ZIP to the repository (including the hidden `.github` folder).
4. Open the repository's **Actions** tab.
5. Select **Build Be Like Danny APK** and click **Run workflow**. You can also push to the `main` branch to trigger a build.
6. Wait for the workflow to finish successfully.
7. Open the completed workflow run, scroll to **Artifacts**, and download `BeLikeDanny-debug-apk`.
8. Extract the artifact ZIP on your phone or computer. Install `app-debug.apk` on your Android phone. Android may ask you to allow installation from that source.

## Open and build locally

1. Install Android Studio.
2. Open this folder as an existing Gradle project.
3. Let Android Studio sync Gradle and install any requested Android SDK components.
4. Connect your Android phone with USB debugging enabled, or use an emulator.
5. Press Run.

## Use

- Pick a reminder interval (30 min, 1 hour, 90 min, 2, 3 or 4 hours).
- Set daily reminder hours (default 08:00–22:00). Reminders outside that window are suppressed. Start and end times are adjustable with time pickers.
- Turn hydration reminders on.
- Tap **LET DANNY HANDLE IT**.
- Allow notifications when Android asks.

## Notes

- Android may delay reminders during Doze/battery optimization. The app uses inexact repeating alarms to avoid requesting exact-alarm access.
- Reminder notifications display Danny as an expanded image; tapping opens the app.
- The GitHub workflow builds a debug APK, not a Play Store release-signed APK.
