# 🚀 Quick Start Guide - Android Monetization App

## Step 1: Extract & Open Project (2 minutes)

```bash
unzip AndroidMonetizationApp.zip
cd AndroidMonetizationApp
```

Open in Android Studio:
- **File** → **Open** → Select the project folder
- Wait for Gradle sync to complete

## Step 2: Configure API Endpoints (5 minutes)

Edit: `app/build.gradle.kts` (around line 30)

```kotlin
buildConfigField("String", "API_BASE_URL", "\"https://your-backend-api.com/\"")
buildConfigField("String", "AD_MOB_APP_ID", "\"ca-app-pub-xxxxxxxxxxxxxxxx~yyyyyyyyyy\"")
```

## Step 3: Configure Ad Networks (10 minutes)

### Google AdMob
1. Go to [AdMob Console](https://admob.google.com)
2. Create or select your app
3. Copy your App ID
4. Paste in `AndroidManifest.xml`:

```xml
<meta-data
    android:name="com.google.android.gms.ads.APPLICATION_ID"
    android:value="ca-app-pub-xxxxxxxxxxxxxxxx~yyyyyyyyyy" />
```

### AppLovin MAX (Optional)
1. Go to [AppLovin Dashboard](https://dash.applovin.com)
2. Get your SDK Key
3. Paste in `AndroidManifest.xml`:

```xml
<meta-data
    android:name="applovin.sdk.key"
    android:value="YOUR_SDK_KEY_HERE" />
```

## Step 4: Firebase Configuration (5 minutes)

1. Go to [Firebase Console](https://console.firebase.google.com)
2. Create new project or select existing
3. Add Android app
4. Download `google-services.json`
5. Place in `app/` directory:

```
AndroidMonetizationApp/
└── app/
    ├── google-services.json  ← Place here
    ├── build.gradle.kts
    └── src/
```

## Step 5: Build & Run (5 minutes)

### Option A: Using Android Studio
1. Click **Run** button (green play icon)
2. Select emulator or connected device
3. App launches in ~30 seconds

### Option B: Using Command Line
```bash
# Build debug APK
./gradlew assembleDebug

# Install on emulator/device
./gradlew installDebug

# Run tests
./gradlew test
```

## Step 6: Test Login

**Default Test Credentials:**
- Email: `test@example.com`
- Password: `TestPass123` (requires at least 8 chars, uppercase, lowercase, digit)

### Create New Account
1. Click "Sign Up" on login screen
2. Enter full name, email, password
3. Optionally enter referral code
4. Accept Terms & Conditions
5. Click "Create Account"

## 📱 Key Screens Overview

### Login Screen
- Email input with validation
- Password with visibility toggle
- Error messages displayed
- Link to signup screen

### Signup Screen
- Full name input
- Email validation
- Password strength check
- Confirm password
- Referral code (optional)
- Terms acceptance checkbox

### Dashboard
- Current balance display
- Today's earnings
- Current level
- Login streak counter
- Quick action cards:
  - Watch Ads
  - Complete Tasks
  - View Earnings
  - Make Payout

## 🔧 Troubleshooting

### Gradle Sync Failed
```bash
# Clean and reset Gradle
./gradlew clean
./gradlew --stop
```

### Build Errors
```bash
# Check for missing API keys
# Review AndroidManifest.xml and build.gradle.kts

# Force rebuild
./gradlew clean build
```

### App Crashes on Launch
1. Check **Logcat** (Android Studio)
2. Look for errors with "MonetizationApp"
3. Verify API_BASE_URL is correct
4. Ensure internet permission in manifest

### Database Issues
1. Uninstall app: `adb uninstall com.youkhainda.monetization`
2. Rebuild and reinstall
3. Check Room migrations in `MonetizationDatabase.kt`

## 📊 Project Statistics

- **Total Files:** 18 Kotlin source files
- **Total Lines of Code:** 3,500+
- **Packages:** 10 main packages
- **Database Tables:** 9
- **API Endpoints:** 40+
- **Compose Screens:** 6+
- **Dependencies:** 50+

## 🎯 Development Tasks

### Before First Run ✅
- [x] Extract project
- [x] Open in Android Studio
- [ ] Configure API endpoints
- [ ] Setup AdMob credentials
- [ ] Add google-services.json
- [ ] Build debug APK

### Before Production Release
- [ ] Change minSdk if needed
- [ ] Configure real backend URL
- [ ] Setup Firebase
- [ ] Test on multiple devices
- [ ] Enable ProGuard obfuscation
- [ ] Add privacy policy
- [ ] Setup analytics
- [ ] Generate signed APK/Bundle

## 📚 File Structure Overview

```
app/src/main/kotlin/com/youkhainda/monetization/
├── data/                    # Data layer (database, API)
│   ├── local/              # Room database
│   ├── model/              # Data classes
│   └── remote/             # API & networking
├── di/                     # Dependency injection
├── domain/                 # Business logic
│   └── repository/         # Repositories
├── presentation/           # UI layer
│   ├── ui/                # Compose screens
│   └── viewmodel/         # ViewModels
├── receiver/              # Broadcast receivers
├── service/               # Background services
└── util/                  # Utilities & helpers
```

## 🔑 Important File Locations

| Feature | File |
|---------|------|
| Login/Signup | `presentation/ui/auth/AuthScreens.kt` |
| Dashboard | `presentation/ui/home/HomeScreens.kt` |
| Database | `data/local/MonetizationDatabase.kt` |
| API Calls | `data/remote/ApiService.kt` |
| Auth Logic | `domain/repository/AuthRepository.kt` |
| Manifest | `app/src/main/AndroidManifest.xml` |
| Build Config | `app/build.gradle.kts` |
| DI Setup | `di/Modules.kt` |

## 💡 Common Customizations

### Change App Name
Edit `strings.xml`:
```xml
<string name="app_name">Your App Name</string>
```

### Change Primary Color
Edit `ui/theme/Theme.kt`:
```kotlin
primary = Color(0xFF6366F1)  // Change this hex color
```

### Add Custom Font
1. Place font files in `res/font/`
2. Use in Compose:
```kotlin
Text(text = "Hello", fontFamily = FontFamily(Font(R.font.custom_font)))
```

### Disable Dark Theme
Edit `MonetizationTheme()` in `ui/theme/Theme.kt`:
```kotlin
MonetizationTheme(darkTheme = false)
```

## 📞 Support Resources

- **Android Documentation:** https://developer.android.com
- **Jetpack Compose:** https://developer.android.com/jetpack/compose
- **Hilt Documentation:** https://dagger.dev/hilt
- **Firebase Setup:** https://firebase.google.com/docs/android/setup
- **AdMob Integration:** https://developers.google.com/admob/android/quick-start

## ✨ Next Steps

1. ✅ Run the app successfully
2. ✅ Test login/signup screens
3. ✅ Implement backend API
4. ✅ Setup Firebase authentication
5. ✅ Integrate ad networks
6. ✅ Configure payment processors
7. ✅ Test payout system
8. ✅ Submit to Play Store

---

**Status:** Ready to develop
**Last Updated:** March 2026
**Support:** Check Android Studio Logcat for debugging
