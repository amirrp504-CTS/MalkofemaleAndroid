# Malkofemale Android starter

This is a first native Android prototype source project.

## What this first version does
- Shows a Malkofemale home screen.
- Requests microphone permission only after the user taps the voice button.
- Uses Android speech recognition with Urdu-Pakistan language preference.
- Speaks a response and opens supported installed apps by voice: WhatsApp, YouTube, Facebook, Instagram, TikTok, Chrome.

## Important limitations
- This repository contains source code, not an installed APK yet.
- This first version does not tap buttons inside other apps, read notifications, send messages, or change phone settings.
- Those features require a separate, carefully scoped Android Accessibility Service and explicit user setup. Do not grant Accessibility access to an app you do not trust.
- Speech recognition availability and Urdu recognition depend on the phone's installed speech services and internet connection.

## Build APK using GitHub Actions
1. Open the repository's **Actions** tab.
2. Wait for the **Build Malkofemale APK** workflow to finish after the source upload.
3. Open the completed workflow run and download the **Malkofemale-debug-apk** artifact.
4. Extract the ZIP and install app-debug.apk on your Android phone. Android may ask you to allow installation from that source.

For a release-quality APK, app signing, testing, privacy disclosures and further development are still required.
