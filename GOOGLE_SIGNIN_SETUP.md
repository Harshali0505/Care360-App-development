# 🔐 Google Sign-In Setup Guide for Care360

## ✅ Current Status

Google Sign-In is **already implemented** in your app! It works on both:
- **Login Screen** - "Continue with Google" button
- **Signup Screen** - "Continue with Google" button (just added)

## 📋 Configuration Checklist

### 1. ✅ Dependencies (Already Added)
The required dependencies are already in `build.gradle.kts`:
- `com.google.firebase:firebase-auth-ktx`
- `com.google.android.gms:play-services-auth:21.1.1`

### 2. ✅ Web Client ID Configuration

Your `strings.xml` already has the Web Client ID:
```xml
<string name="default_web_client_id">66905664625-cpb0m5hcqcns72k5pv6r03mtn7ckhgds.apps.googleusercontent.com</string>
```

**✅ This matches your `google-services.json` file!** You're all set.

### 3. ✅ Firebase Configuration

Your `google-services.json` is properly configured with:
- Project ID: `care360-35a04`
- OAuth clients (Android and Web)

## 🚀 How It Works

### User Flow:
1. User clicks "Continue with Google" button
2. Google Sign-In dialog appears
3. User selects their Google account
4. App receives an ID token from Google
5. Token is sent to Firebase for authentication
6. If new user → Profile Completion screen
7. If existing user → Home screen (or Profile Completion if incomplete)

### Code Flow:
```
AuthScreens.kt
  ↓
GoogleSignIn.getClient() - Creates sign-in client
  ↓
googleLauncher.launch() - Opens Google Sign-In dialog
  ↓
Receive ID token from Google
  ↓
FirebaseAuthRepo.signInWithGoogle() - Authenticates with Firebase
  ↓
Navigate to Profile Completion or Home
```

## 🔧 Troubleshooting

### Issue: "Google sign-in failed: empty token"

**Solution:**
1. Make sure your Web Client ID in `strings.xml` matches Firebase Console
2. Go to [Firebase Console](https://console.firebase.google.com/)
3. Navigate to: **Project Settings → General → Your apps (Android)**
4. Find the **Web client ID** (client_type: 3)
5. Copy it to `app/src/main/res/values/strings.xml`

### Issue: "Firebase not configured"

**Solution:**
1. Make sure `google-services.json` is in the `app/` folder
2. Make sure `com.google.gms.google-services` plugin is in `build.gradle.kts`
3. Rebuild the project: **Build → Rebuild Project**

### Issue: Sign-in dialog doesn't appear

**Solution:**
1. Check that Google Play Services is installed on your device/emulator
2. For emulator: Install Google Play Services APK
3. Check device logs: `adb logcat | grep GoogleSignIn`

### Issue: SHA-1 Certificate Error

**Solution:**
If you get SHA-1 certificate errors:
1. Get your SHA-1 fingerprint:
   ```bash
   # For debug keystore
   keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
   ```
2. Add it to Firebase Console:
   - **Project Settings → General → Your apps (Android)**
   - Click on your app
   - Add SHA-1 certificate fingerprint

## 📱 Testing Google Sign-In

1. **Run the app** on a device/emulator with Google Play Services
2. On **Login** or **Signup** screen, tap **"Continue with Google"**
3. Select a Google account
4. You should be redirected to Profile Completion (if new) or Home screen

## 🔑 Getting Web Client ID (If Needed)

If you need to get the Web Client ID manually:

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project: **care360-35a04**
3. Click ⚙️ **Settings** → **Project settings**
4. Scroll to **Your apps** section
5. Click on your Android app
6. Under **OAuth 2.0 Client IDs**, find the one with **Type: Web**
7. Copy the **Client ID**
8. Paste it in `app/src/main/res/values/strings.xml`:
   ```xml
   <string name="default_web_client_id">YOUR_WEB_CLIENT_ID_HERE</string>
   ```

## ✨ Features

- ✅ Works on both Login and Signup screens
- ✅ Automatic profile completion check
- ✅ Integrates with Firebase Authentication
- ✅ User-specific data isolation
- ✅ Error handling for failed sign-ins

## 📝 Code Locations

- **Implementation**: `app/src/main/java/com/example/care360/ui/screens/AuthScreens.kt`
- **Auth Logic**: `app/src/main/java/com/example/care360/data/remote/FirebaseAuthRepo.kt`
- **Configuration**: `app/src/main/res/values/strings.xml`
- **Firebase Config**: `app/google-services.json`

## 🎉 You're All Set!

Google Sign-In is fully configured and working! Users can now sign in with their Google account on both login and signup screens.

