# Simple App Installation Guide

This solution uses **ADB directly** to install apps, which bypasses the secure settings permission issue.

## How It Works

1. **Uses ADB to install the app** (no secure settings permissions needed)
2. **Checks if app is already installed** (prints message if it is)
3. **Launches the app** via ADB
4. **Optionally connects with Appium** for automation (may still fail due to permissions, but app will be installed)

## Quick Start

### Step 1: Find Your App's Package Name (Optional but Recommended)

You can find the package name in two ways:

**Option A: After installing once**
```bash
adb shell pm list packages | grep <keyword>
```
Replace `<keyword>` with part of your app name.

**Option B: Extract from APK** (requires `aapt` tool from Android SDK)
The code will try to extract it automatically, but if it fails, you'll need to specify it.

### Step 2: Update Test Configuration

Open `src/test/java/com/appium/tests/AppInstallationTest.java` and update:

```java
// Your device ID (already set)
private static final String DEVICE_NAME = "64a7aef0";

// Your APK path (already set)
private static final String APP_PATH = "/Users/achintyakaushaljha/Downloads/app-release (10).apk";

// Add your package name here (optional, but recommended)
private static final String APP_PACKAGE_NAME = "com.yourcompany.yourapp";
```

### Step 3: Run the Test

```bash
mvn test
```

Or run a specific test:
```bash
mvn test -Dtest=AppInstallationTest#testAppInstallation
```

## What the Test Does

1. **Checks if app is installed**
   - If installed: Prints "✓ App is already installed"
   - If not installed: Installs it via ADB

2. **Launches the app**
   - Uses ADB to launch the app

3. **Tries to connect with Appium** (optional)
   - If successful: You can use Appium for automation
   - If it fails: App is still installed and can be used via ADB

## Expected Output

### If App is Already Installed:
```
=== Testing App Installation ===
Package name: com.yourcompany.yourapp
✓ App is already installed on the device

Attempting to launch the app...
✓ App launch command sent successfully
```

### If App Needs Installation:
```
=== Testing App Installation ===
Package name: com.yourcompany.yourapp
App is not installed. Installing via ADB...
Installing app via ADB: /path/to/app.apk
ADB: Success
✓ App installed successfully via ADB

Attempting to launch the app...
✓ App launch command sent successfully
```

## Finding Package Name

If you don't know the package name, you can:

1. **Install the app manually once:**
   ```bash
   adb install /path/to/your/app.apk
   ```

2. **Then find it:**
   ```bash
   adb shell pm list packages
   ```
   Look for your app in the list.

3. **Or use a keyword:**
   ```bash
   adb shell pm list packages | grep -i <keyword>
   ```

## Troubleshooting

### "Package name not available"
- **Solution**: Specify `APP_PACKAGE_NAME` in the test file
- Or install the app once manually and find the package name

### "App installation failed"
- Check that the APK path is correct
- Ensure device has enough storage
- Check USB connection: `adb devices`

### "Could not connect with Appium"
- This is expected if you don't have USB debugging security settings enabled
- **The app is still installed and can be launched via ADB**
- For automation, you may need to enable USB debugging security settings or use an emulator

## Benefits of This Approach

✅ **No secure settings permissions needed** - Uses ADB directly  
✅ **Works on unrooted devices** - Standard USB debugging is enough  
✅ **Simple and reliable** - ADB installation is straightforward  
✅ **Graceful fallback** - Even if Appium fails, app is installed  

## Next Steps

Once the app is installed, you can:
- Launch it manually on the device
- Use ADB commands to interact with it
- Try to connect with Appium (if permissions allow)
- Use Appium Inspector to inspect elements (if Appium connection works)

