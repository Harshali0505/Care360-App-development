# API Keys Setup Guide

This guide explains how to set up the API keys for Gemini AI and Health News features in Care360.

## 1. Gemini AI API Key Setup

The chatbot uses Google's Gemini AI for intelligent health assistance.

### Steps to Get Gemini API Key:

1. Go to [Google AI Studio](https://aistudio.google.com/apikey)
2. Sign in with your Google account
3. Click **"Create API Key"** or **"Get API Key"**
4. Select or create a Google Cloud project
5. Copy the generated API key

### Adding the API Key:

1. Open `app/src/main/res/values/strings.xml`
2. Find the line: `<string name="gemini_api_key">YOUR_GEMINI_API_KEY</string>`
3. Replace `YOUR_GEMINI_API_KEY` with your actual API key
4. Example: `<string name="gemini_api_key">AIzaSyABC123def456ghi789jkl012mno345pqr</string>`

### Note:
- If you don't add the API key, the chatbot will use rule-based responses as a fallback
- The API key is free for development use with reasonable limits

---

## 2. News API Key Setup

The Health Info screen displays latest health-related news and articles.

### Steps to Get NewsAPI Key:

1. Go to [NewsAPI.org](https://newsapi.org/register)
2. Sign up for a free account (or sign in if you have one)
3. Navigate to your dashboard/account page
4. Copy your **API Key** from the dashboard

### Adding the API Key:

1. Open `app/src/main/res/values/strings.xml`
2. Find the line: `<string name="news_api_key">YOUR_NEWS_API_KEY</string>`
3. Replace `YOUR_NEWS_API_KEY` with your actual API key
4. Example: `<string name="news_api_key">a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6</string>`

### Note:
- The free tier of NewsAPI allows up to 100 requests per day
- If you don't add the API key, the app will show mock health articles
- For production use, consider upgrading your NewsAPI plan

---

## 3. Alternative News Sources

If you prefer not to use NewsAPI, you can:

1. **Modify HealthNewsService.kt** to use a different news API
2. **Use RSS feeds** from health news websites
3. **Use mock data** (already included in the service)

---

## 4. Verification

After adding both API keys:

1. **Rebuild the app** in Android Studio
2. **Open the Chatbot screen** - you should see "AI Powered" badge if Gemini is working
3. **Open Health Info screen** - you should see real health news articles (or mock data if API fails)

---

## Security Note

⚠️ **Important**: The API keys are stored in `strings.xml` which is included in the APK. For production:

1. Consider using **Android Keystore** or **secure storage**
2. Or use **BuildConfig** to inject keys at build time (not commit keys to version control)
3. Or use **Firebase Remote Config** to provide keys dynamically

For development purposes, storing keys in `strings.xml` is acceptable.

---

## Troubleshooting

### Chatbot shows "Using rule-based responses"
- Check that your Gemini API key is correctly set in `strings.xml`
- Verify the API key is valid by checking [Google AI Studio](https://aistudio.google.com/apikey)
- Check Logcat for error messages related to Gemini initialization

### Health News shows mock articles only
- Verify your NewsAPI key is correctly set
- Check if you've exceeded the free tier limit (100 requests/day)
- Check Logcat for API error messages
- Verify your internet connection

### Build errors after adding dependencies
- Sync Gradle files in Android Studio: **File → Sync Project with Gradle Files**
- Clean and rebuild: **Build → Clean Project**, then **Build → Rebuild Project**
- Ensure you're connected to the internet for first-time dependency download

---

## Support

For issues with:
- **Gemini API**: Check [Google AI Documentation](https://ai.google.dev/docs)
- **NewsAPI**: Check [NewsAPI Documentation](https://newsapi.org/docs)
- **App Issues**: Check the project's main README or implementation guides

