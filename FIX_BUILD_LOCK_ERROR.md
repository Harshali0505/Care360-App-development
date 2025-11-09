# Fix: Unable to Delete Directory Error

## Problem
Windows is locking build files because Android Studio or another process is using them.

## Quick Fix (3 Steps)

### Step 1: Close Everything
1. **Close Android Studio completely** (File → Exit)
2. **Close any File Explorer windows** showing the project folder
3. **Wait 5 seconds** for Windows to release the files

### Step 2: Clean Build Folder
**Option A - Using Command Prompt:**
1. Press `Win + R`
2. Type: `cmd` and press Enter
3. Run these commands:

```bash
cd "C:\Users\Harshali g\AndroidStudioProjects\care3602"
rmdir /s /q app\build
```

**Option B - Using File Explorer:**
1. Open File Explorer
2. Navigate to: `C:\Users\Harshali g\AndroidStudioProjects\care3602\app`
3. Delete the `build` folder (right-click → Delete)
4. If it says "in use", restart your computer

### Step 3: Reopen Android Studio
1. **Open Android Studio**
2. Click **"Import Project"** or **File → Open**
3. Select: `C:\Users\Harshali g\AndroidStudioProjects\care3602`
4. Android Studio will automatically re-sync and build

---

## Alternative: Use Android Studio's Invalidate Caches

### Steps:
1. In Android Studio: **File → Invalidate Caches**
2. Check **"Clear VCS cache"** (optional)
3. Click **"Invalidate and Restart"**
4. Wait for Android Studio to restart
5. Click **"Build" → "Rebuild Project"**

---

## If Still Not Working

Try this PowerShell command:

```powershell
# Open PowerShell in project folder
cd "C:\Users\Harshali g\AndroidStudioProjects\care3602"

# Stop Gradle daemon
.\gradlew --stop

# Delete build folders
Remove-Item -Recurse -Force app\build
Remove-Item -Recurse -Force build

# Reopen Android Studio
```

---

## ✅ Success Indicators

After following these steps, you should see:
- ✅ Android Studio opens without errors
- ✅ "Gradle sync" completes successfully
- ✅ You can click the green "Run" button
- ✅ App installs on emulator/device

---

## 🚀 After Fix: Run the App

Once build errors are fixed:

1. Click **Run** button (green play icon)
2. App will install on your device/emulator
3. Test these features:
   - 💬 **Chatbot** - Ask health questions
   - 🤖 **ML Analysis** - Add abnormal vitals
   - 🔔 **Notifications** - Add medicines
   - 📍 **Nearby** - Shows instructions (Maps disabled until API key added)

All features except Maps work without API key! 🎉


