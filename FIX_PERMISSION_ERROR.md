# Fix: WRITE_SECURE_SETTINGS Permission Error

## The Problem

You're getting this error:
```
java.lang.SecurityException: Permission denial, must have one of: [android.permission.WRITE_SECURE_SETTINGS]
```

This happens because Appium tries to modify Android's hidden API policy settings during initialization, which requires special permissions that aren't available on unrooted physical devices.

## Solutions (Try in Order)

### Solution 1: Start Appium with Relaxed Security (RECOMMENDED)

**Stop your current Appium server** (if running) and restart it with:

```bash
appium --relaxed-security
```

Or use the updated script:
```bash
./start-appium.sh
```

This tells Appium to be less strict about permissions and may skip some secure settings operations.

**Then run your tests again:**
```bash
mvn test
```

### Solution 2: Grant Permission via ADB

Try granting the permission manually (may not work on all devices):

```bash
# Grant permission to shell
adb -s 64a7aef0 shell pm grant com.android.shell android.permission.WRITE_SECURE_SETTINGS

# Or try with root (if device supports it)
adb -s 64a7aef0 root
adb -s 64a7aef0 shell pm grant com.android.shell android.permission.WRITE_SECURE_SETTINGS
```

**Note:** This may not work on unrooted devices or devices with strict security policies.

### Solution 3: Enable Developer Options on Device

On your Android device:

1. Go to **Settings** → **Developer Options**
2. Look for and enable:
   - **"USB debugging (Security settings)"** (if available)
   - **"Disable permission monitoring"** (if available)
   - **"Stay awake"** (optional)

3. Some devices have additional options like:
   - **"Allow mock locations"**
   - **"USB debugging"** (should already be enabled)

4. Restart your device and try again.

### Solution 4: Use ADB to Modify Settings Manually (Advanced)

If you have root access or your device allows it, you can try to manually set the hidden API policy:

```bash
# Connect to device shell
adb -s 64a7aef0 shell

# Try to set the policy (may require root)
su
settings put global hidden_api_policy_pre_p_apps 1
settings put global hidden_api_policy_p_apps 1
settings put global hidden_api_policy 1
exit
exit
```

**Warning:** This requires root access and may not work on all devices.

### Solution 5: Use an Emulator Instead (Workaround)

If you continue to have issues with the physical device, you can test with an Android emulator:

1. Create an emulator in Android Studio
2. Start the emulator
3. Update `DEVICE_NAME` in your test to the emulator's name (e.g., `emulator-5554`)
4. Run your tests

Emulators typically don't have these permission restrictions.

## Quick Fix Checklist

1. ✅ **Stop current Appium server** (Ctrl+C in the terminal running Appium)
2. ✅ **Start Appium with relaxed security**: `appium --relaxed-security`
3. ✅ **Verify device is connected**: `adb devices`
4. ✅ **Run tests**: `mvn test`

## What We've Already Fixed in Code

The code has been updated with:
- `setSkipUnlock(true)` - Skips unlock operations
- `setAutoGrantPermissions(true)` - Auto-grants app permissions
- `setSkipServerInstallation(true)` - Skips server reinstallation

However, the hidden API policy modification happens during Appium server initialization, which is why starting with `--relaxed-security` is important.

## Still Having Issues?

If none of the above work:

1. **Check your Android version**: Some newer Android versions (Android 10+) have stricter security policies
2. **Try a different device**: Some manufacturers (Samsung, Xiaomi) have additional security layers
3. **Check Appium logs**: Look at the Appium server terminal for more detailed error messages
4. **Consider using Appium Inspector**: This can help verify your device connection

## Expected Success Output

When it works, you should see:
```
[INFO] Running com.appium.tests.AppInstallationTest
Setting up test: testAppInstallation
Device Name: 64a7aef0
App Path: /Users/achintyakaushaljha/Downloads/app-release (10).apk
Driver initialized successfully
App installation test passed!
```

