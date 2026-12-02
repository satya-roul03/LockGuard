# LockGuard — Android starter project

Target device: Samsung Galaxy M11, Android 12. This project is a starter implementation of a transparent anti-theft alarm using Android's Device Admin failed-login callback.

## What it does
- Requests Android Device Admin permission with the `watch-login` policy.
- Receives `DeviceAdminReceiver.onPasswordFailed()` when Android reports a failed device-credential attempt.
- Starts an ongoing foreground alarm service with a moderate alarm tone and spoken warning.
- Stores the latest 100 security events locally.
- Provides a test-alarm and stop-alarm button.

## Critical platform limitations
1. Android/OEM versions do not guarantee that every failed unlock gesture or biometric attempt is reported to third-party Device Admin receivers. Test on the exact phone and lock method.
2. Android 10+ background camera restrictions prevent a normal app from silently opening the camera after a lock-screen failure. This project deliberately does NOT secretly capture photos. A user-visible camera flow while the app is in the foreground can be added, but it is not a guaranteed locked-screen intruder-photo feature.
3. Cloud backup is not wired to a provider in this starter. A secure cloud feature needs a backend or Firebase project, authentication, storage rules, and user consent. Never upload photos/events to an arbitrary public endpoint.
4. This app is not a replacement for Samsung Find, Google Find Hub, a strong screen lock, or remote erase.

## Build on a computer
1. Install Android Studio (Giraffe or newer) and Android SDK Platform 34.
2. Open this `LockGuard` folder in Android Studio.
3. Let Gradle sync. Use JDK 17.
4. Connect the Galaxy M11 with USB debugging enabled, or build an APK using **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. Install the APK on your phone. On first launch, tap **Enable failed-unlock monitoring** and approve the Device Admin prompt.
6. Test the siren button. Lock the phone and test with a spare PIN attempt. Confirm whether Samsung reports the failure to the app.
7. Keep notification and alarm volume enabled. Battery optimization or Samsung background restrictions may affect operation.

## Remove LockGuard
Open LockGuard and disable its Device Admin permission in Android Settings > Security > Device admin apps, then uninstall it.

## Security notes
- The project does not store unlock PINs or passwords.
- Do not use this app to photograph people without appropriate notice/consent.
- The alarm uses Android's alarm audio stream and a standard tone; it does not use ultrasound or extreme high-frequency sound.
- For production use, add encrypted local storage, authenticated cloud backup, retention controls, and a clear privacy notice.
