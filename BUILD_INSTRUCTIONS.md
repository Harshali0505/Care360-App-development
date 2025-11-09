# Build Instructions - Care360 App

## 🚀 How to Build and Run (Without Maps API Key)

### Option 1: Using Android Studio (Easiest)

1. **Close Android Studio completely** (File → Exit)

2. **Restart Android Studio**

3. **Open the project** - File → Open → Select `care3602` folder

4. **Sync Gradle**:
   - Click "File" → "Sync Project with Gradle Files"
   - Wait for sync to complete

5. **Build the app**:
   - Click "Build" → "Rebuild Project"
   - Wait for build to complete

6. **Run the app**:
   - Click the green "Run" button (or press Shift+F10)
   - Select your device/emulator

---

## ✅ What Works Without Maps API Key

You can test these features RIGHT NOW:

### 1. 💬 Chatbot (Experiment 8)
- Go to "Health Info" tab or find Chatbot in navigation
- Try asking:
  - "What should I eat if I have diabetes?"
  - "Tell me about exercise for heart health"
  - "When should I take medication?"
  - "What are normal blood pressure readings?"

### 2. 🤖 ML Health Analysis (Experiment 9)
- Go to "Vitals" tab
- Click "Add Vital"
- Enter some abnormal values:
  - Blood Pressure: 150/95
  - Sugar Level: 180
  - Heart Rate: 110
- Add 2-3 readings
- The system will automatically analyze
- Check the analysis results

### 3. 🔔 Notifications (Experiment 10)
- Go to "Medication" tab
- Click "Add Medicine"
- Enter medicine name and dosage
- Set time to a few minutes from now
- Save and wait for notification

### 4. 📍 Maps (Experiment 6 & 7)
- Click "Nearby" tab
- You'll see instructions on how to add API key
- This is safe to click - won't crash

---

## 🔑 Adding Google Maps API Key (Optional - For Later)

When you're ready to test Maps:

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create project or select existing one
3. Enable "Maps SDK for Android"
4. Create API key
5. Open `app/src/main/AndroidManifest.xml`
6. Find line 18: `android:value="YOUR_GOOGLE_MAPS_API_KEY"`
7. Replace with your actual key
8. Rebuild app

Then uncomment lines 96-99 in `NearbyScreen.kt` to enable full Maps feature.

---

## 🐛 Troubleshooting

### Build Errors

**Error**: "Unable to delete directory" or file locked errors
**Solution**: 
- Close Android Studio
- Close File Explorer windows in project folder
- Restart Android Studio
- Try Build → Rebuild Project

**Error**: Gradle sync failed
**Solution**:
- File → Invalidate Caches → Invalidate and Restart
- Then sync Gradle again

**Error**: Cannot find dependencies
**Solution**:
- Check internet connection
- File → Sync Project with Gradle Files
- Wait for downloads to complete

---

## ✅ Success!

Once app runs, you should see:
- Working bottom navigation
- Chatbot responds to questions
- Vitals tab accepts readings
- Medication tab works
- Nearby tab shows instructions (until API key added)

All experiments except Maps work without API key! 🎉


