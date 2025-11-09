# Care360 - Quick Start Guide

## 🚀 Getting Started in 3 Steps

### Step 1: Add Google Maps API Key ⚠️ (Required for Maps to work)

1. Get your API key from [Google Cloud Console](https://console.cloud.google.com/)
2. Open `app/src/main/AndroidManifest.xml`
3. Find line 17: `android:value="YOUR_GOOGLE_MAPS_API_KEY"`
4. Replace `YOUR_GOOGLE_MAPS_API_KEY` with your actual key
5. Save the file

### Step 2: Build & Run

```bash
./gradlew build
./gradlew installDebug
```

Or simply click "Run" in Android Studio.

### Step 3: Test Features

#### 📍 Maps & GPS (Nearby Tab)
- Open app → Tap "Nearby" at bottom
- Grant location permission
- Tap location icon (FAB) to get your location
- Tap any facility to open in Google Maps

#### 💬 Chatbot
- Open app → Navigate to Chatbot
- Try: "What should I eat if I have diabetes?"
- Try: "Tell me about exercise for heart health"

#### 🤖 ML Analysis
- Open app → Go to "Vitals" tab
- Tap "Add Vital"
- Enter: BP 150/95, Sugar 180
- Save multiple readings
- Check automatic analysis

#### 🔔 Notifications
- Go to "Medication" tab
- Add a medicine
- Set time to current time + 1 minute
- Wait for notification

---

## 📂 File Structure

```
app/src/main/java/com/example/care360/
├── ui/screens/
│   ├── MapsScreen.kt        # Experiments 6 & 7
│   ├── ChatbotScreen.kt     # Experiment 8
│   └── NearbyScreen.kt      # Wrapper for Maps
├── ml/
│   └── HealthAnalysis.kt    # Experiment 9
└── notifications/
    ├── AINotificationManager.kt    # Experiment 10
    ├── MedicationReminderReceiver.kt
    └── HealthCheckReceiver.kt
```

---

## 🎯 Key Points for Viva

1. **Maps**: Intent-based integration with Google Maps
2. **GPS**: FusedLocationProviderClient for accurate location
3. **Chatbot**: Rule-based pattern matching (no external API)
4. **ML Analysis**: Medical thresholds + temporal analysis
5. **Notifications**: AlarmManager + ML triggers + Priorities

---

## 📱 Test Checklist

- [ ] Maps shows facilities list
- [ ] Location permission granted
- [ ] Can get current location
- [ ] Distance calculation works
- [ ] Chatbot responds to health questions
- [ ] ML analysis detects abnormal vitals
- [ ] Medication reminder notification works
- [ ] Health alert notification appears

---

## 🐛 Common Issues

**Maps not working**: Check API key in AndroidManifest.xml  
**Location not showing**: Grant permission, enable device GPS  
**Notifications not appearing**: Check Android version, grant permission  
**ML not analyzing**: Add at least 3 readings with abnormal values

---

## 📚 More Info

- **Detailed Guide**: `EXPERIMENTS_IMPLEMENTATION_GUIDE.md`
- **Summary**: `IMPLEMENTATION_SUMMARY.md`
- **Code**: Extensive comments in all source files

---

**Ready to Demo!** 🎉

