# Google Maps API Implementation Guide

This guide provides step-by-step instructions for integrating Google Maps API into your Care360 app.

## 📍 Overview

The Maps feature in Care360 allows users to:
- View nearby hospitals and pharmacies on a map
- See their current location
- Calculate distances to medical facilities
- Open facilities in Google Maps app for navigation

## 🔑 Step 1: Get Google Maps API Key

### 1.1 Create a Google Cloud Project

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Sign in with your Google account
3. Click **"Select a project"** → **"New Project"**
4. Enter project name: `Care360 Maps` (or any name you prefer)
5. Click **"Create"**

### 1.2 Enable Maps SDK for Android

1. In your Google Cloud project, go to **"APIs & Services"** → **"Library"**
2. Search for **"Maps SDK for Android"**
3. Click on **"Maps SDK for Android"**
4. Click **"Enable"** button
5. Wait for the API to be enabled (usually takes a few seconds)

### 1.3 Create API Key

1. Go to **"APIs & Services"** → **"Credentials"**
2. Click **"+ CREATE CREDENTIALS"** → **"API key"**
3. A new API key will be created
4. **Important**: Click on the API key to edit it
5. Under **"API restrictions"**, select **"Restrict key"**
6. Under **"Restrict key to Android apps"**:
   - Click **"Add an item"**
   - Enter your app's package name: `com.example.care360`
   - Get your app's SHA-1 certificate fingerprint (see Step 1.4 below)
   - Paste the SHA-1 fingerprint
7. Under **"Application restrictions"** → **"API restrictions"**:
   - Select **"Restrict key"**
   - Check **"Maps SDK for Android"**
8. Click **"Save"**

### 1.4 Get SHA-1 Certificate Fingerprint

#### For Debug Build (Development):
```bash
# Windows (PowerShell)
cd C:\Users\YourUsername\.android
keytool -list -v -keystore debug.keystore -alias androiddebugkey -storepass android -keypass android

# Mac/Linux
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
```

Look for the line that says **"SHA1:"** and copy that value.

#### For Release Build (Production):
You'll need to get the SHA-1 from your release keystore:
```bash
keytool -list -v -keystore your-release-key.jks -alias your-key-alias
```

### 1.5 Alternative: Unrestricted Key (For Testing Only)

⚠️ **Warning**: Only use this for development/testing. Never use unrestricted keys in production.

1. Create API key as in Step 1.3
2. Don't restrict the key (leave it unrestricted)
3. Copy the API key

## 📱 Step 2: Add API Key to Your App

### 2.1 Update AndroidManifest.xml

1. Open `app/src/main/AndroidManifest.xml`
2. Find this section (around line 22-25):
```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="YOUR_GOOGLE_MAPS_API_KEY" />
```

3. Replace `YOUR_GOOGLE_MAPS_API_KEY` with your actual API key:
```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="AIzaSyABC123def456ghi789jkl012mno345pqr" />
```

### 2.2 Verify Dependencies

Check that these dependencies are in `app/build.gradle.kts`:
```kotlin
// Google Maps
implementation("com.google.android.gms:play-services-maps:18.2.0")
implementation("com.google.maps.android:maps-compose:5.0.0")
implementation("com.google.maps.android:maps-compose-utils:5.0.0")

// Location Services
implementation("com.google.android.gms:play-services-location:21.0.1")
```

These should already be in your project.

## 🗺️ Step 3: Understanding the Current Implementation

### Current Architecture

The app currently uses **Google Maps Intent** (not embedded Maps SDK) to:
- Show a list of nearby facilities
- Open facilities in the Google Maps app when clicked
- Calculate distances using GPS location

### Files Involved

1. **`MapsScreen.kt`**: Main screen with facility list and location tracking
2. **`AndroidManifest.xml`**: Contains Maps API key configuration
3. **`build.gradle.kts`**: Contains Maps dependencies

### Current Features

✅ List of hospitals and pharmacies  
✅ GPS location tracking  
✅ Distance calculation  
✅ Open in Google Maps app  
❌ Embedded map view (not yet implemented)

## 🚀 Step 4: Testing the Integration

### 4.1 Build and Run

1. **Sync Gradle**: File → Sync Project with Gradle Files
2. **Clean Build**: Build → Clean Project
3. **Rebuild**: Build → Rebuild Project
4. **Run**: Run the app on a device or emulator

### 4.2 Test Location Features

1. Open the app
2. Navigate to **"Nearby"** tab (bottom navigation)
3. Grant location permission when prompted
4. You should see:
   - List of nearby hospitals and pharmacies
   - Your current location (if permission granted)
   - Distance to nearest facility

### 4.3 Test Maps Integration

1. Tap on any facility card
2. Google Maps app should open (if installed)
3. Or it will open in a web browser

### 4.4 Verify API Key

If you see errors in Logcat like:
```
Google Maps Android API: Authorization failure
```

This means:
- API key is missing or incorrect
- API key restrictions are too strict
- Maps SDK is not enabled

## 🔧 Step 5: Troubleshooting

### Issue: "Authorization failure" Error

**Solutions:**
1. Verify API key is correct in `AndroidManifest.xml`
2. Check that SHA-1 fingerprint matches your app
3. Ensure "Maps SDK for Android" is enabled in Google Cloud Console
4. Wait 5-10 minutes after creating/updating API key (propagation delay)

### Issue: Maps Don't Open

**Solutions:**
1. Check internet connection
2. Verify Google Maps app is installed (or use web fallback)
3. Check Logcat for error messages

### Issue: Location Not Working

**Solutions:**
1. Grant location permission in app settings
2. Enable location services on device
3. Check that `ACCESS_FINE_LOCATION` permission is in `AndroidManifest.xml`

### Issue: API Key Quota Exceeded

**Solutions:**
1. Check usage in Google Cloud Console → APIs & Services → Dashboard
2. Free tier: $200 credit per month (usually enough for development)
3. Set up billing alerts in Google Cloud Console

## 📊 Step 6: Optional - Add Embedded Map View

If you want to show an embedded map (not just open in Maps app), you'll need to:

### 6.1 Add MapView Composable

Create a new composable that uses `GoogleMap`:

```kotlin
@Composable
fun EmbeddedMapView(
    facilities: List<MedicalFacility>,
    userLocation: Location?
) {
    val mumbai = LatLng(19.0760, 72.8777) // Default center
    var mapProperties by remember {
        mutableStateOf(
            MapProperties(
                mapType = MapType.NORMAL,
                isMyLocationEnabled = userLocation != null
            )
        )
    }
    var uiSettings by remember {
        mutableStateOf(
            MapUiSettings(
                myLocationButtonEnabled = true,
                zoomControlsEnabled = true
            )
        )
    }

    GoogleMap(
        properties = mapProperties,
        uiSettings = uiSettings,
        onMapLoaded = {
            // Map loaded callback
        }
    ) {
        // Add markers for facilities
        facilities.forEach { facility ->
            Marker(
                position = LatLng(facility.latitude, facility.longitude),
                title = facility.name,
                snippet = facility.type.name
            )
        }
        
        // Add user location marker
        userLocation?.let {
            Marker(
                position = LatLng(it.latitude, it.longitude),
                title = "Your Location",
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE)
            )
        }
    }
}
```

### 6.2 Update MapsScreen

Replace the list view with the embedded map view.

## 💰 Step 7: Understanding API Costs

### Free Tier
- **$200 credit per month** (free tier)
- Covers approximately:
  - 28,000 map loads
  - 100,000 static map requests
  - 40,000 directions requests

### Pricing (After Free Tier)
- **Maps SDK for Android**: $7 per 1,000 map loads
- **Places API**: Varies by request type
- **Directions API**: $5 per 1,000 requests

### Cost Optimization Tips
1. Cache map tiles when possible
2. Use static maps for simple displays
3. Implement request throttling
4. Monitor usage in Google Cloud Console

## 🔒 Step 8: Security Best Practices

### For Production Apps

1. **Restrict API Key**:
   - Always restrict keys to specific Android apps
   - Add SHA-1 fingerprints for both debug and release builds
   - Restrict to specific APIs (Maps SDK for Android)

2. **Use Different Keys**:
   - Separate keys for debug and release builds
   - Different keys for different environments (dev, staging, prod)

3. **Monitor Usage**:
   - Set up billing alerts
   - Monitor API usage regularly
   - Set up usage quotas

4. **Rotate Keys**:
   - Rotate keys periodically
   - Revoke old keys after rotation

## 📝 Summary Checklist

- [ ] Created Google Cloud project
- [ ] Enabled Maps SDK for Android
- [ ] Created API key with restrictions
- [ ] Added SHA-1 fingerprint to API key
- [ ] Updated `AndroidManifest.xml` with API key
- [ ] Verified dependencies in `build.gradle.kts`
- [ ] Tested location permissions
- [ ] Tested opening facilities in Maps
- [ ] Checked Logcat for errors
- [ ] Set up billing alerts (optional)

## 🆘 Need Help?

- **Google Maps Documentation**: https://developers.google.com/maps/documentation/android-sdk
- **API Key Issues**: Check Google Cloud Console → APIs & Services → Credentials
- **Billing Issues**: Google Cloud Console → Billing
- **App Issues**: Check Logcat for detailed error messages

---

**Note**: The current implementation uses Google Maps Intent (opens Maps app). For embedded maps, you'll need to implement the `GoogleMap` composable as shown in Step 6.

