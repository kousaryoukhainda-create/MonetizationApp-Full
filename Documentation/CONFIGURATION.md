# ⚙️ Configuration Guide - Android Monetization App

## 1. Backend API Configuration

### Location
`app/build.gradle.kts` (lines 30-35)

### Configuration
```kotlin
buildConfigField("String", "API_BASE_URL", "\"https://api.youkhainda.com/\"")
buildConfigField("String", "AD_MOB_APP_ID", "\"ca-app-pub-xxxxxxxxxxxxxxxx~yyyyyyyyyy\"")
```

### Environment Variables
```bash
# Development
API_BASE_URL=https://dev-api.youkhainda.com/

# Staging
API_BASE_URL=https://staging-api.youkhainda.com/

# Production
API_BASE_URL=https://api.youkhainda.com/
```

## 2. Google Mobile Ads (AdMob)

### Step-by-Step Setup

1. **Create Google AdMob Account**
   - Visit: https://admob.google.com
   - Sign in with Google account
   - Click "Create app" or select existing

2. **Get App ID**
   - Go to App settings
   - Copy "App ID" (format: `ca-app-pub-xxxxxxxxxxxxxxxx~yyyyyyyyyy`)

3. **Create Ad Units**
   - Navigate to "Ad units"
   - Create Banner, Interstitial, and Rewarded Video units
   - Note the Ad Unit IDs

### Android Manifest Configuration
```xml
<!-- AndroidManifest.xml -->
<meta-data
    android:name="com.google.android.gms.ads.APPLICATION_ID"
    android:value="ca-app-pub-xxxxxxxxxxxxxxxx~yyyyyyyyyy" />
```

### Programmatic Configuration (Optional)
In your activity, initialize with ad unit IDs:
```kotlin
// Initialize Mobile Ads SDK
MobileAds.initialize(context) {
    // Ad unit IDs for different ad formats
}

// Banner Ad
com.google.android.gms.ads.AdRequest.Builder().build()

// Rewarded Video
RewardedVideoAd.loadAd(adUnitId, adRequest)
```

### Important Ad Unit IDs to Note
```
Rewarded Video: ca-app-pub-3940256099942544/5224354917
Interstitial: ca-app-pub-3940256099942544/1033173712
Banner: ca-app-pub-3940256099942544/6300978111
```

## 3. AppLovin MAX Integration

### Step-by-Step Setup

1. **Create AppLovin Account**
   - Visit: https://www.applovin.com
   - Sign up and login to dashboard

2. **Get SDK Key**
   - Go to Settings → API Keys
   - Copy "SDK Key"

3. **Create App in Dashboard**
   - Add your app package name
   - Note the App ID

### Android Manifest Configuration
```xml
<!-- AndroidManifest.xml -->
<meta-data
    android:name="applovin.sdk.key"
    android:value="YOUR_SDK_KEY_HERE" />
```

### Network Configuration
AppLovin MAX automatically includes:
- Google (AdMob)
- Meta (Facebook)
- Unity Ads
- ironSource
- Pangle
- Amazon
- And 20+ more networks

## 4. Firebase Setup

### Prerequisites
- Google account
- Google Cloud project (or create new)

### Configuration Steps

1. **Create Firebase Project**
   - Visit: https://console.firebase.google.com
   - Click "Create project" or select existing

2. **Add Android App**
   - Click "Android" platform icon
   - Enter package name: `com.youkhainda.monetization`
   - Enter SHA-1 certificate fingerprint
   - Click "Register app"

3. **Download Configuration File**
   - Click "Download google-services.json"
   - Place in `app/` directory (root of app module)

### File Location
```
AndroidMonetizationApp/
└── app/
    ├── google-services.json  ← Place downloaded file here
    ├── build.gradle.kts
    └── src/
```

### Enable Firebase Services

#### Authentication
1. Go to Firebase Console
2. Authentication → Sign-in method
3. Enable "Email/Password"
4. Enable "Anonymous" (optional)

#### Firestore Database
1. Go to Firestore Database
2. Click "Create database"
3. Start in test mode (development)
4. Choose region (us-central1 recommended)

#### Cloud Storage
1. Go to Storage
2. Click "Create bucket"
3. Use default settings

#### Analytics
- Automatically enabled
- Dashboard shows events automatically

#### Crashlytics
1. Go to Crashlytics
2. Click "Set up Crashlytics"
3. Automatically detects crashes

### Gradle Configuration
Already configured in `app/build.gradle.kts`:
```kotlin
id("com.google.gms.google-services") version "4.4.0" apply false

// In dependencies section:
implementation(platform("com.google.firebase:firebase-bom:32.5.0"))
implementation("com.google.firebase:firebase-auth-ktx")
implementation("com.google.firebase:firebase-firestore-ktx")
implementation("com.google.firebase:firebase-analytics-ktx")
implementation("com.google.firebase:firebase-crashlytics-ktx")
```

## 5. Database Configuration

### Room Database
- **Database Name:** `monetization_database`
- **Version:** 1
- **Tables:** 9

### Location
`data/local/MonetizationDatabase.kt`

### Initialize
Already initialized in Hilt module:
```kotlin
@Singleton
@Provides
fun provideMonetizationDatabase(@ApplicationContext context: Context): MonetizationDatabase {
    return MonetizationDatabase.getInstance(context)
}
```

### Access DAOs
```kotlin
@Inject
lateinit var userDao: UserDao

@Inject
lateinit var transactionDao: TransactionDao
// ... etc
```

## 6. Network Security Configuration

### API Endpoints
All configured in `ApiService.kt` interface

### Encryption
- Tokens: EncryptedSharedPreferences
- Network: SSL/TLS
- Storage: Android Keystore

### Interceptors
Located in `data/remote/Interceptors.kt`:

1. **AuthInterceptor** - Adds auth token
2. **NetworkResponseInterceptor** - Logs requests
3. **SecurityHeaderInterceptor** - Adds security headers

## 7. Dependency Injection (Hilt)

### Location
`di/Modules.kt`

### Modules
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule { ... }

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule { ... }

@Module
@InstallIn(SingletonComponent::class)
object PreferencesModule { ... }
```

### Setup
1. Application class annotated with `@HiltAndroidApp`
2. Activities/Fragments annotated with `@AndroidEntryPoint`
3. Inject dependencies using `@Inject`

## 8. ProGuard/R8 Configuration

### Location
`app/proguard-rules.pro`

### Important Rules
```proguard
# Keep Retrofit interfaces
-keep interface retrofit2.** { *; }

# Keep Gson classes
-keep class com.google.gson.** { *; }

# Keep your data models
-keep class com.youkhainda.monetization.data.model.** { *; }

# Keep Firebase
-keep class com.google.firebase.** { *; }

# Keep Hilt
-keep class dagger.** { *; }
```

## 9. Build Variants

### Debug Build
```bash
./gradlew assembleDebug
```
- Debuggable: true
- ProGuard: disabled
- Logging: verbose

### Release Build
```bash
./gradlew assembleRelease
```
- Debuggable: false
- ProGuard: enabled
- Logging: minimal

### Signing Configuration
Create `keystore.properties`:
```properties
storeFile=/path/to/keystore.jks
storePassword=your_store_password
keyAlias=your_key_alias
keyPassword=your_key_password
```

Add to `build.gradle.kts`:
```kotlin
signingConfigs {
    create("release") {
        storeFile = file(keystoreProperties["storeFile"])
        storePassword = keystoreProperties["storePassword"]
        keyAlias = keystoreProperties["keyAlias"]
        keyPassword = keystoreProperties["keyPassword"]
    }
}
```

## 10. Logging Configuration

### Timber Logging
Automatically configured in `MonetizationApp.kt`

### Log Levels
```kotlin
if (BuildConfig.DEBUG) {
    Timber.plant(Timber.DebugTree())  // Verbose logging
} else {
    Timber.plant(ReleaseTree())       // Production logging
}
```

### Viewing Logs
```bash
adb logcat | grep "MonetizationApp"
```

## 11. Permissions Configuration

### Android Manifest
Location: `app/src/main/AndroidManifest.xml`

### Required Permissions
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
```

### Runtime Permissions (Android 6+)
Handled automatically by ad SDKs and Jetpack libraries

## 12. Device Configuration

### Minimum SDK
```kotlin
minSdk = 24  // Android 7.0
targetSdk = 34  // Latest available
compileSdk = 34
```

### Supported Architectures
```kotlin
ndk {
    abiFilters += listOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
}
```

## 13. Testing Configuration

### Unit Tests
```bash
./gradlew test
```

### Instrumented Tests
```bash
./gradlew connectedAndroidTest
```

### Test Files Location
- Unit: `app/src/test/kotlin/`
- Instrumented: `app/src/androidTest/kotlin/`

## 14. Environment-Specific Configuration

### Using BuildFlavors (Optional)

Edit `app/build.gradle.kts`:
```kotlin
flavorDimensions = listOf("environment")

productFlavors {
    create("dev") {
        dimension = "environment"
        buildConfigField("String", "API_BASE_URL", 
            "\"https://dev-api.youkhainda.com/\"")
    }
    create("prod") {
        dimension = "environment"
        buildConfigField("String", "API_BASE_URL",
            "\"https://api.youkhainda.com/\"")
    }
}
```

Build with: `./gradlew assembleDevDebug`

## 15. Play Store Configuration

### Before Publishing
- [x] Update version number (versionCode, versionName)
- [x] Add app icon and screenshots
- [x] Write app description
- [x] Add privacy policy link
- [x] Configure in-app billing (if needed)
- [x] Test on minimum SDK device

### Generate Signed APK
```bash
./gradlew assembleRelease --no-daemon
# Find at: app/build/outputs/apk/release/app-release.apk
```

### Generate Bundle
```bash
./gradlew bundleRelease --no-daemon
# Find at: app/build/outputs/bundle/release/app-release.aab
```

## Troubleshooting Configuration

### Build Fails: "Cannot find google-services.json"
- Download from Firebase Console
- Place in `app/` directory
- Clean and rebuild: `./gradlew clean build`

### Build Fails: "API_BASE_URL not configured"
- Edit `app/build.gradle.kts`
- Ensure API_BASE_URL is in buildConfigField
- Sync Gradle

### App Crashes: "AdMob App ID not found"
- Verify in AndroidManifest.xml
- Check Application ID matches in AdMob Console
- Ensure meta-data tag is spelled correctly

### App Crashes: "No network"
- Check internet permission in manifest
- Verify API_BASE_URL is reachable
- Check logcat for detailed error

### Database Errors
- Delete app data: Settings → Apps → App name → Storage → Clear All
- Uninstall and reinstall
- Check database version in MonetizationDatabase.kt

---

**Configuration Status:** Ready
**Last Updated:** March 2026
**Support:** See README.md for additional help
