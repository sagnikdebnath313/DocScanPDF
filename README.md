# DocScan PDF (Android Document Scanner App)

An Adobe Scan–style Android app built with **Kotlin**, **Jetpack Compose**, and **Google ML Kit Document Scanner** (`play-services-mlkit-document-scanner:16.0.0`).

## Features
- Automatic document edge detection & perspective correction
- Multi-page scanning (up to 50 pages per PDF) and gallery import
- Built-in ML Kit filters (auto-enhance, grayscale, black & white, shadow/stain/finger cleanup)
- Local PDF library with open, share, rename, delete, and export to `Downloads/DocScanPDF`

## Requirements
- Android 7.0+ (API 24+) with Google Play services and at least 1.7 GB device RAM

---

## Option 1: Build the APK with Android Studio (Recommended)
1. Unzip `DocScanPDF-AndroidProject.zip`.
2. Open **Android Studio** -> **Open** -> select the `DocScanPDF` folder.
3. Wait for Gradle Sync to finish (uses JDK 17).
4. In the top menu, click **Build** -> **Build Bundle(s) / APK(s)** -> **Build APK(s)**.
5. Copy `app/build/outputs/apk/debug/app-debug.apk` to your phone and install it.

## Option 2: Build the APK in the Cloud (No Android Studio Needed)
1. Create a new repository on [GitHub](https://github.com) and upload all unzipped files from `DocScanPDF` (including the `.github/workflows/build-apk.yml` file).
2. Open the **Actions** tab in your repository and wait for **Build Android APK** to finish (or click **Run workflow**).
3. Download **DocScanPDF-debug-apk** from the Artifacts section, unzip it, and install `app-debug.apk` on your Android phone.
