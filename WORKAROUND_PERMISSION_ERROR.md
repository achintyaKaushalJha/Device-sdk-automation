# Workaround for WRITE_SECURE_SETTINGS Error on Physical Devices

## The Problem

Even with `--relaxed-security` and all client-side options, Appium's UiAutomator2 driver still tries to modify hidden API policy settings during initialization, which fails on unrooted physical devices.

## Why This Happens

The UiAutomator2 driver modifies these settings as part of its initialization process:
- `hidden_api_policy_pre_p_apps`
- `hidden_api_policy_p_apps`  
- `hidden_api_policy`

This happens **server-side** during driver initialization, before client capabilities take full effect.

## Workarounds (Try in Order)

### Workaround 1: Enable "USB Debugging (Security Settings)" on Device ⭐ RECOMMENDED

**This is the most reliable solution for many devices:**

1. On your Android device, go to **Settings** → **Developer Options**
2. Look for **"USB debugging (Security settings)"** or **"USB debugging (Security)"**
3. **Enable it**
4. Disconnect and reconnect your USB cable
5. Re-authorize USB debugging when prompted
6. Try running your tests again

**Note:** This option may not be available on all devices/manufacturers.

### Workaround 2: Use Android Emulator

Emulators typically don't have these permission restrictions:

1. Create an Android Virtual Device (AVD) in Android Studio
2. Start the emulator
3. Update your test's `DEVICE_NAME` to the emulator ID (e.g., `emulator-5554`)
4. Run your tests

### Workaround 3: Root Your Device (Advanced)

If you can root your device:
1. Root your Android device
2. Grant root access to ADB: `adb root`
3. Then run your tests

**Warning:** Rooting may void warranty and has security implications.

### Workaround 4: Downgrade Appium/UiAutomator2 Driver

Some older versions of Appium or UiAutomator2 driver may not have this issue:

```bash
# Check current driver version
appium driver list

# Try installing an older version (if available)
appium driver uninstall uiautomator2
appium driver install uiautomator2@<older-version>
```

### Workaround 5: Use Espresso Driver Instead

Try using Espresso driver instead of UiAutomator2:

1. Install Espresso driver: `appium driver install espresso`
2. Update your code to use Espresso instead of UiAutomator2
3. Note: Espresso has different capabilities and limitations

### Workaround 6: Contact Device Manufacturer

Some manufacturers (Samsung, Xiaomi, etc.) have special developer programs or tools that can help with automation testing permissions.

## Current Status

- ✅ Appium server is running with `--relaxed-security`
- ✅ Client code has `skipUnlock`, `autoGrantPermissions`, `skipServerInstallation`
- ✅ Added `disableIdLocatorAutocompletion` option
- ❌ Still fails because server-side initialization modifies secure settings

## Known Limitations

This is a **known limitation** of Appium with certain Android devices and versions:
- Android 10+ devices often have stricter security
- Some manufacturers add additional security layers
- Unrooted devices cannot grant `WRITE_SECURE_SETTINGS` to arbitrary apps

## Recommendation

**For development/testing:** Use an Android emulator (Workaround 2)
**For production testing:** Enable "USB Debugging (Security Settings)" on physical devices (Workaround 1)

## Next Steps

1. Try enabling "USB Debugging (Security Settings)" on your device first
2. If that's not available, use an emulator for testing
3. If you need physical device testing, consider rooting (with caution)

