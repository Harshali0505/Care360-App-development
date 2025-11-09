# Gemini API Troubleshooting Guide

## 🔍 Issues Fixed

I've identified and fixed several issues with your Gemini API integration:

### 1. **Outdated Model Name**
- **Problem**: Using `"gemini-pro"` which may be deprecated
- **Fix**: Updated to `"gemini-1.5-flash"` (latest free model)
- **Location**: `GeminiService.kt` line 30

### 2. **Silent API Failures**
- **Problem**: Errors were caught but not properly logged
- **Fix**: Added detailed logging at each step
- **Location**: `GeminiService.kt` and `ChatbotScreen.kt`

### 3. **Empty Response Handling**
- **Problem**: API might return null/empty text, causing fallback to rule-based
- **Fix**: Added explicit null/empty checks before using response
- **Location**: `GeminiService.kt` lines 97-100

### 4. **Initialization Check**
- **Problem**: API key validation wasn't strict enough
- **Fix**: Added check for placeholder values
- **Location**: `GeminiService.kt` lines 24-27

## ✅ How to Verify Your API Key is Working

### Step 1: Check Your API Key

1. Open `app/src/main/res/values/strings.xml`
2. Find: `<string name="gemini_api_key">YOUR_GEMINI_API_KEY</string>`
3. Make sure it's NOT `YOUR_GEMINI_API_KEY` or empty
4. Should look like: `<string name="gemini_api_key">AIzaSyABC123...</string>`

### Step 2: Check Logcat

1. Open Android Studio
2. Go to **View → Tool Windows → Logcat**
3. Filter by: `GeminiService` or `ChatbotScreen`
4. Look for these messages:

**If API key is correct:**
```
D/GeminiService: Gemini model initialized successfully with model: gemini-1.5-flash
D/ChatbotScreen: Gemini initialized: true
```

**If API key is wrong:**
```
W/GeminiService: Invalid or placeholder API key provided
W/ChatbotScreen: Gemini API key not configured or is placeholder
```

**If API call fails:**
```
E/GeminiService: Error generating response: [error message]
```

### Step 3: Test the Chatbot

1. Open the app
2. Navigate to Chatbot screen
3. Check the welcome message:
   - **AI Working**: "Hello! I'm Care360 AI Assistant powered by Gemini AI..."
   - **AI Not Working**: "Note: AI features require API key setup..."

4. Ask a question like: "What should I eat if I have diabetes?"
   - **AI Working**: You'll get a detailed, contextual response
   - **AI Not Working**: You'll get a rule-based response with bullet points

## 🔧 Common Issues and Solutions

### Issue 1: Still Getting Rule-Based Responses

**Possible Causes:**
1. API key not set correctly
2. API key is invalid or expired
3. Network connectivity issues
4. API quota exceeded

**Solutions:**
1. **Verify API Key**:
   - Go to [Google AI Studio](https://aistudio.google.com/apikey)
   - Check if your API key is active
   - Create a new key if needed

2. **Check Network**:
   - Ensure device has internet connection
   - Check if firewall is blocking requests

3. **Check API Quota**:
   - Go to Google Cloud Console
   - Check API usage and quotas
   - Free tier: 60 requests per minute

4. **Check Logcat**:
   - Look for error messages
   - Share error details for further debugging

### Issue 2: "Invalid or placeholder API key" Warning

**Solution:**
1. Open `strings.xml`
2. Make sure the API key value is your actual key, not `YOUR_GEMINI_API_KEY`
3. Rebuild the app: **Build → Rebuild Project**

### Issue 3: API Returns Null/Empty

**Possible Causes:**
1. API key doesn't have proper permissions
2. Model name issue (should be fixed now)
3. Request format issue

**Solutions:**
1. **Verify API Key Permissions**:
   - Go to [Google AI Studio](https://aistudio.google.com/apikey)
   - Ensure API key has access to Gemini API

2. **Check Model Name**:
   - Should be `gemini-1.5-flash` (already fixed)
   - Alternative: `gemini-1.5-pro` (if you have access)

3. **Check Logcat**:
   - Look for specific error messages
   - Error will show what went wrong

### Issue 4: App Crashes When Using Chatbot

**Possible Causes:**
1. Missing internet permission
2. Coroutine scope issue
3. Null pointer exception

**Solutions:**
1. **Check Permissions**:
   - Ensure `INTERNET` permission is in `AndroidManifest.xml`
   - Should already be there

2. **Check Logcat**:
   - Look for stack trace
   - Share error details

## 📋 Step-by-Step Verification

### Complete Verification Checklist

1. **API Key Setup**:
   - [ ] API key is in `strings.xml`
   - [ ] API key is NOT `YOUR_GEMINI_API_KEY`
   - [ ] API key is not empty

2. **Build & Run**:
   - [ ] Clean project: **Build → Clean Project**
   - [ ] Rebuild: **Build → Rebuild Project**
   - [ ] Run app on device/emulator

3. **Check Logcat**:
   - [ ] Filter by `GeminiService`
   - [ ] See "Gemini model initialized successfully" message
   - [ ] No error messages

4. **Test Chatbot**:
   - [ ] Open Chatbot screen
   - [ ] See "AI Powered" badge in top bar
   - [ ] Welcome message mentions "Gemini AI"
   - [ ] Ask a question and get AI response (not rule-based)

## 🧪 Test Queries

Try these queries to verify AI is working:

1. **Simple Query**: "What is diabetes?"
   - **AI Response**: Detailed explanation
   - **Rule-based**: Generic response with bullet points

2. **Contextual Query**: "I have high blood pressure. What should I eat?"
   - **AI Response**: Personalized advice
   - **Rule-based**: Generic diet tips

3. **Complex Query**: "How does exercise help with diabetes management?"
   - **AI Response**: Comprehensive explanation
   - **Rule-based**: Basic exercise recommendations

## 📊 Debugging Tips

### Enable Verbose Logging

The code now includes detailed logging. To see all logs:

1. In Logcat, set filter to: `tag:GeminiService OR tag:ChatbotScreen`
2. Set log level to **Verbose** or **Debug**
3. Watch for:
   - API key validation
   - Model initialization
   - API request/response
   - Error messages

### Manual API Key Test

You can test your API key directly:

1. Go to [Google AI Studio](https://aistudio.google.com/)
2. Click "Get API Key" if you don't have one
3. Try the API in the web interface
4. If it works there, it should work in the app

## 🔄 If Still Not Working

If after all these steps it's still not working:

1. **Double-check API Key**:
   - Copy from Google AI Studio
   - Paste directly into `strings.xml`
   - No extra spaces or quotes

2. **Try New API Key**:
   - Create a fresh API key
   - Replace in `strings.xml`
   - Rebuild app

3. **Check Dependencies**:
   - Ensure `generativeai` library is in `build.gradle.kts`
   - Sync Gradle: **File → Sync Project with Gradle Files**

4. **Check Internet Connection**:
   - Test on different network
   - Check if VPN is blocking requests

5. **Share Logcat Output**:
   - Copy error messages from Logcat
   - Include full stack trace if available

## 📝 Summary of Changes Made

1. ✅ Updated model name to `gemini-1.5-flash`
2. ✅ Added API key validation
3. ✅ Improved error logging
4. ✅ Added null/empty response checks
5. ✅ Better fallback handling
6. ✅ Added debug logging in ChatbotScreen

## 🆘 Still Need Help?

If you're still experiencing issues:

1. Check Logcat for specific error messages
2. Verify API key is active in Google AI Studio
3. Test API key in Google AI Studio web interface
4. Ensure you have internet connectivity
5. Check if API quota is exceeded

The code now has much better error reporting, so Logcat should give you clear information about what's going wrong.

