# OSA — Offline Smart Attendance

A complete, production-ready Android application for offline employee attendance management with on-device face recognition.

## Features

- **100% Offline Operation** — No internet, no cloud, no Firebase, no external APIs
- **On-Device Face Recognition** — Uses ML Kit Face Detection with custom geometric embedding
- **Admin Authentication** — Secure password hashing with Android Keystore
- **Employee Management** — Add, edit, deactivate, delete employees with photos
- **Automatic Attendance** — Check-in/Check-out via face recognition
- **Manual Attendance** — Fallback for camera failures
- **Working Hours Calculation** — Automatic late detection and overtime tracking
- **Local Notifications** — Check-in, check-out, late arrival, missing checkout, daily/monthly summaries
- **Reports** — Daily, weekly, monthly, employee, and department reports
- **Export** — CSV export of attendance data
- **Encrypted Backup/Restore** — Local encrypted backup files
- **Material 3 UI** — Modern design with dark mode support

## Tech Stack

| Component | Technology |
|-----------|------------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Repository Pattern |
| DI | Hilt |
| Database | Room (SQLite) |
| Camera | CameraX |
| Face Detection | ML Kit (bundled model, fully offline) |
| Security | Android Keystore + EncryptedSharedPreferences |
| Notifications | AlarmManager + NotificationManager |
| Build | Gradle 8.2 |

## GitHub Deployment Guide

Follow these steps to deploy this project to GitHub and build the APK using GitHub Actions.

### Step 1: Create a GitHub Repository

1. Go to [github.com](https://github.com) and sign in
2. Click the **+** icon (top right) → **New repository**
3. Name it: `OSA-Offline-Smart-Attendance`
4. Choose **Public** or **Private**
5. Click **Create repository**

### Step 2: Upload the Project Files

**Option A — Using Git Command Line**

```bash
# 1. Download and extract the OSA-Project.zip file
# 2. Open terminal/command prompt in the extracted OSA folder

# Initialize git
git init

# Add all files
git add .

# Commit
git commit -m "Initial commit: OSA Offline Smart Attendance"

# Connect to your GitHub repo (replace YOUR_USERNAME)
git remote add origin https://github.com/YOUR_USERNAME/OSA-Offline-Smart-Attendance.git

# Push to GitHub
git branch -M main
git push -u origin main
```

**Option B — Using GitHub Web Upload**

1. Download the `OSA-Project.zip` file from this conversation
2. Extract it on your computer
3. On your GitHub repo page, click **"Add file" → "Upload files"**
4. Drag and drop ALL files from the extracted `OSA` folder
5. Click **"Commit changes"**

> **Note:** The `.github/workflows/build.yml` file is already included. This enables automatic APK building.

### Step 3: Build APK Using GitHub Actions (No Local Setup Required)

1. Go to your GitHub repository page
2. Click the **"Actions"** tab at the top
3. You will see a workflow called **"Build OSA APK"**
4. Click **"Run workflow"** → Select branch **"main"** → Click **"Run workflow"**
5. Wait 5–10 minutes for the build to complete
6. Once done, click on the completed workflow run
7. Scroll down to the **"Artifacts"** section
8. Download:
   - `OSA-Debug-APK` — For testing
   - `OSA-Release-APK` — For distribution (unsigned)

### Step 4: Install APK on Your Phone

1. Download the APK artifact from GitHub Actions (it will be a ZIP — extract it to get the `.apk` file)
2. Transfer the APK to your Android phone (USB, email, Google Drive, WhatsApp)
3. On your phone, open the APK file
4. If prompted, allow **"Install unknown apps"** for your file manager/browser
5. Tap **Install**
6. Open **OSA** and complete the initial admin setup

### Step 5: Verify Offline Operation

1. Turn on **Airplane Mode**
2. Disable Wi-Fi and Mobile Data
3. Open the OSA app
4. Verify that login, employee registration, attendance marking, and reports all work without internet

## Project Structure

```
OSA/
├── .github/
│   └── workflows/
│       └── build.yml          # GitHub Actions CI/CD
├── app/
│   ├── src/main/java/com/osa/
│   │   ├── OSAApplication.kt
│   │   ├── MainActivity.kt
│   │   ├── data/
│   │   │   ├── db/            # Room Database, DAOs
│   │   │   ├── entity/        # Data models
│   │   │   └── repository/    # Repository layer
│   │   ├── di/
│   │   │   └── AppModule.kt   # Hilt DI
│   │   ├── face/
│   │   │   └── FaceRecognitionManager.kt
│   │   ├── notification/
│   │   │   ├── NotificationManager.kt
│   │   │   └── NotificationScheduler.kt
│   │   ├── security/
│   │   │   ├── PasswordHasher.kt
│   │   │   └── SecurityManager.kt
│   │   ├── backup/
│   │   │   └── BackupManager.kt
│   │   ├── utils/
│   │   │   ├── DateUtils.kt
│   │   │   ├── ExportUtils.kt
│   │   │   └── Constants.kt
│   │   └── ui/
│   │       ├── theme/         # Material 3 theme
│   │       ├── navigation/    # NavHost & routes
│   │       ├── screens/       # All UI screens
│   │       └── viewmodel/     # ViewModels
│   └── src/main/res/          # Android resources
├── gradle/
│   └── wrapper/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

## Local Build (Alternative)

If you prefer to build locally instead of using GitHub Actions:

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK 34

### Steps
1. Open the `OSA` folder in Android Studio
2. Let Gradle sync complete
3. Click **Build → Build Bundle(s) / APK(s) → Build APK(s)**
4. Find the APK at: `app/build/outputs/apk/debug/app-debug.apk`

## Permissions Required

| Permission | Purpose |
|------------|---------|
| `CAMERA` | Face recognition and employee photo capture |
| `POST_NOTIFICATIONS` | Local attendance notifications |
| `SCHEDULE_EXACT_ALARM` | Daily summary and missing checkout alerts |
| `USE_BIOMETRIC` | Optional biometric authentication |
| `WRITE_EXTERNAL_STORAGE` (API ≤ 28) | Export reports and backups |

**No internet permission is declared. The app cannot access the network.**

## Security Features

- Passwords hashed using AES-256-GCM via Android Keystore
- Recovery key for password reset (stored in EncryptedSharedPreferences)
- Face templates stored as encrypted byte arrays in Room database
- Auto-lock after configurable inactivity period
- Admin authentication required for employee deletion and data restore

## Face Recognition Note

The included face recognition uses geometric facial landmarks from ML Kit Face Detection. It extracts normalized distances between facial features (eyes, nose, mouth, ears) to create a unique embedding vector. This is fully offline and works without any model downloads.

For higher accuracy in production, you may replace the embedding extraction with a TensorFlow Lite model (e.g., MobileFaceNet) loaded from `assets/`.

## License

This project is provided as-is for educational and commercial use. No external dependencies require proprietary licenses for offline use.

## Support

If you encounter build errors:
1. Check that `JAVA_HOME` is set to JDK 17
2. In Android Studio: **File → Invalidate Caches / Restart**
3. Ensure Android SDK 34 is installed via **Tools → SDK Manager**

For issues with the GitHub Actions build, check the **Actions** tab in your repository for detailed error logs.
