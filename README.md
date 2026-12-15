# 📸 Universal Watermark

![App Icon](app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp) <!-- You can replace this with your actual badge/logo link -->

**Universal Watermark** is a professional-grade Android camera application designed specifically for field workers, inspectors, and professionals who need to document their work with precise metadata. The application seamlessly imprints critical information—such as GPS coordinates, timestamps, altitude, and custom notes—directly onto photographs in real-time.

---

## 🏆 Why Universal Watermark? (Better than Standard Timestamp Cameras)

While there are many "Timestamp Camera" applications available, **Universal Watermark** is engineered to solve critical pain points for professionals:

- **True Anti-Tampering (Hardware-Backed):** Unlike basic apps that just draw text on an image, this app generates an **ECDSA Digital Signature** using the Android Hardware Keystore and embeds it into the EXIF metadata. You can mathematically prove the photo has not been manipulated.
- **No Compromise on Resolution (100MP+ Support):** Most market apps drastically downscale photos to avoid memory crashes. Our custom rendering engine processes massive raw sensor data efficiently in the background (WorkManager), keeping original flagship-level clarity.
- **Zero EXIF Loss:** Standard watermark apps wipe original camera EXIF data (Make, Model, ISO, Shutter Speed). Universal Watermark meticulously clones all original metadata and securely injects standard GPS tags alongside the visual watermark.
- **AssistiveTouch Floating Widget:** Field workers can instantly switch "Notes" or "Tags" via a floating button hovering directly over the viewfinder, eliminating the need to dig through settings between shots.
- **Fully Customizable Aesthetic:** Modern "Dark Tech" UI, support for custom typography (including Thai fonts like *Noto Sans Thai Looped*), Drop Shadows, and free-form arrangement, unlike the rigid, outdated layouts of older timestamp apps.
- **Privacy First:** 100% offline. No ads, no cloud tracking, no subscriptions.

---

## 🌟 Key Features

### 1. 💧 Advanced Real-Time Watermarking

- **Customizable Layouts:** Users can toggle and reorder exactly what information appears on the photo.
- **Rich Metadata Extraction:** Automatically pulls EXIF data, GPS location (Latitude/Longitude), Altitude, Speed, and Compass Azimuth.
- **Project & Inspector Details:** Add specific workflow info like "Project Name," "Inspector Name," "Tags," and custom "Notes."
- **Typography & Styling:** Change text colors, fonts (Roboto, Oswald, etc.), sizes, background opacity, and text stroke (outlines) for maximum readability in any lighting condition.

### 2. 🗂️ Smart File Organization & Batch Mode

- **Dynamic Folders & Output Formats:** Photos are automatically saved into intelligently named subfolders (`Pictures/UniversalWatermark`) with configurable `ImageFormat` (JPEG, PNG, WEBP), compression quality, and 10+ `FileNameFormat` templates.
- **Burst-Safe Auto Monitor & Folder Filter:** Thread-safe `MediaStore` observer handles burst shots without drops, respects `IS_PENDING` writes, and filters by monitored folders (default `DCIM/Camera`).
- **Batch Watermarking:** Select up to 50 existing photos from the gallery and watermark them in the background with live progress tracking.
- **Auto-Cleanup:** Optional setting to automatically delete the original un-watermarked photo from the device to save storage space.

### 3. 🎯 AssistiveTouch (Floating Widget)

- **Always-on-Top Widget:** A floating `Service`-based widget that hovers over the camera viewfinder.
- **Quick Settings:** Allows users to change the "Note" or "Tags" on the fly without diving deep into the settings menu.
- **Saved Notes History:** Includes a quick-picker (Chips) for recently used notes.

### 4. 🎨 Premium "Dark Tech" UI (Monogram Stamp Concept)

- **Sleek Aesthetics:** Entirely built on a custom Jetpack Compose `UniversalWatermarkTheme`.
- **Deep Dark Mode:** Utilizes `#121212` backgrounds with striking **Vibrant Orange** and **Teal** accents for a highly professional and modern feel.

### 5. 🛡️ Tamper-Proof & Digital Signature Verification (v2)

- **Non-APP1 Streaming Hash & ECDSA Signature:** Computes a streaming SHA-256 digest over the JPEG payload excluding `APP1` EXIF segments (`JpegPayloadHasher`), then signs canonical metadata + `imageHash` with an Android Hardware Keystore ECDSA key.
- **In-App Photo Verification (`VerifyPhotoScreen`):** Pick any JPEG photo (or verify straight from Gallery History) to check cryptographic integrity (`VERIFIED`, `TAMPERED`, `INVALID_SIGNATURE`, `LEGACY_V1`, or `UNSIGNED`) across devices.
- **EXIF Cloning & GPS Injection:** Meticulously clones original camera EXIF tags and writes standard GPS tags alongside `BuildConfig.VERSION_NAME` software info.

### 7. 📸 High-Resolution Support (100MP+)

- **Large Heap Enabled:** Supports decoding and watermarking of massive camera sensor outputs (50MP - 108MP) natively without memory crashes (`OutOfMemoryError`).
- **Lossless Sizing:** Prevents aggressive downsampling by dynamically setting safe `inSampleSize` limits up to 12,000 pixels, guaranteeing the final watermarked photo retains pristine flagship-level clarity.

---

## 🛠️ Technology Stack

The app is built using modern Android development practices and the latest libraries:

- **Language:** [Kotlin](https://kotlinlang.org/)
- **UI Toolkit:** [Jetpack Compose](https://developer.android.com/jetpack/compose) (100% Declarative UI)
- **Architecture:** MVVM (Model-View-ViewModel) + Clean Architecture principles.
- **Dependency Injection:** [Hilt / Dagger](https://dagger.dev/hilt/)
- **Media Monitoring:** `MediaStore` `ContentObserver` + `PhotoDetectionFilter`
- **Asynchronous Processing:** Kotlin Coroutines & Flow
- **Background Processing:** [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager) (for heavy watermark rendering off the main thread)
- **Local Storage:** [DataStore](https://developer.android.com/topic/libraries/architecture/datastore) (Preferences)
- **Location Services:** FusedLocationProviderClient (Google Play Services)

---

## 📂 Project Structure

```text
com.universalwatermark/
│
├── data/           # Repositories, DataStore logic, and Models (CameraSettings)
├── di/             # Hilt Dependency Injection Modules
├── domain/         # Use cases and core business logic
├── engine/         # Watermark rendering engine, Bitmap processing, Exif extraction
├── service/        # Floating Widget Service (WindowManager), ContentObservers
├── ui/             # Jetpack Compose UI (Screens, Components, Theme, Navigation)
├── util/           # Helper functions, Permissions, Location logic
└── worker/         # WorkManager classes (WatermarkWorker) for background image saving
```

---

## 🔐 Required Permissions

For the app to function properly, it requests the following permissions:

- `CAMERA`: To capture photos.
- `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`: To embed GPS data into the watermark and EXIF.
- `SYSTEM_ALERT_WINDOW`: To draw the AssistiveTouch floating widget over the screen.
- `READ/WRITE_EXTERNAL_STORAGE` or `READ_MEDIA_IMAGES`: To save and manage photos in the Gallery.
- `MANAGE_EXTERNAL_STORAGE`: (Android 11+) Required if the user enables the feature to automatically delete original photos.
- `FOREGROUND_SERVICE`: To keep the floating widget alive in the background.

---

## 🚀 Setup & Installation (For Developers)

1. **Clone the repository**

   ```bash
   git clone https://github.com/yourusername/universal-watermark.git
   ```

2. **Open in Android Studio**
   - Ensure you are using Android Studio Iguana (or newer).
   - Sync the Gradle project.
3. **Build & Run**
   - Connect a physical Android device or start an Emulator (API 26+ recommended).
   - Press **Run** (`Shift + F10`).

---

## 📜 License

Copyright (c) 2026 WATCHARA MANADEE. All Rights Reserved.

### PERSONAL / PROPRIETARY LICENSE

This software and its associated documentation files are the proprietary property of the author. You may NOT use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software without explicit written permission.
