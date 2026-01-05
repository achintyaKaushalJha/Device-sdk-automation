# Test Cases Summary - AppInstallationTest.java

## Overview
**Total Test Cases: 16**

Tests are executed in a specific order using `@Order` annotations. Order 2 (`testAppInteraction`) opens SDK, triggers session, and fetches JSON response which is then validated by subsequent tests.

---

## Test Cases

### Order 1: `testAppInstallation()`
Launches Turbo VPN, interacts with VPN UI, installs/uninstalls main app APK, launches app and connects with Appium.

### Order 2: `testAppInteraction()`
Opens SDK, triggers the session, interacts with UI (clicks Device Only CTA, enters "user" in input box, clicks Submit), scrolls to TextView, fetches JSON response and stores it for validation tests.

### Order 3: `testCheckAppStatus()`
Checks if app is installed on device.

---

## JSON Validation Test Cases (Orders 4-15)

*These tests use the JSON stored from `testAppInteraction()`*

### Order 4: `testDeveloperModeCheck()`
Opens SDK, triggers the session, then validates if `developerMode` status in response is same as that in system (via ADB).

### Order 5: `testGooglePlayStoreInstallCheck()`
Opens SDK, triggers the session, then validates if `playStoreInstall` value in response is `false` (app manually installed).

### Order 6: `testSimPresentCheck()`
Opens SDK, triggers the session, then validates if `issimpresent` status in response is same as that in system (via ADB).

### Order 7: `testAdbConnectedCheck()`
Opens SDK, triggers the session, then validates if `adbConnected` status in response is same as that in system.

### Order 8: `testAdbEnabledCheck()`
Opens SDK, triggers the session, then validates if `adbEnabled` status in response is same as that in system (via ADB).

### Order 9: `testOemUnlockAllowedCheck()`
Opens SDK, triggers the session, then validates if `isOemUnlockAllowed` status in response is same as that in system (via ADB). Passes if field missing AND device reports disabled.

### Order 10: `testAccessibilityEnabledCheck()`
Opens SDK, triggers the session, then validates if `accessibilityEnabled` status in response is same as that in system (via ADB).

### Order 11: `testEmulatorCheck()`
Opens SDK, triggers the session, then validates if `emulator` value in response is `false` (physical device).

### Order 12: `testPackageNameCheck()`
Opens SDK, triggers the session, then validates if `package` value in response equals `"id.bureau.sdkdemo"`.

### Order 13: `testRootedCheck()`
Opens SDK, triggers the session, then validates if `rooted` status in response is same as that in system (via ADB `su` command).

### Order 14: `testUserIdCheck()`
Opens SDK, triggers the session, then validates if `userId` value in response equals `"user"` (value entered in INPUT_BOX).

### Order 15: `testDeviceModelCheck()`
Opens SDK, triggers the session, then validates if `model` value in response is same as device model name in system (via ADB `ro.product.model`).

---

### Order 16: `testLaunchVpnWithMonkey()`
Launches VPN app (`com.free.vpn.super.hotspot.open`) using monkey command: `adb shell monkey -p <package> -c android.intent.category.LAUNCHER 1`, then verifies app is running.

---

## Test Dependencies

- **Order 1 → Order 2**: Installation must complete before interaction
- **Order 2 → Orders 4-15**: `testAppInteraction` must run first to store JSON
- **Order 16**: Independent (no JSON dependency)

---

## Configuration

- **Device Name**: `0K53822135212B22`
- **App Package**: `id.bureau.sdkdemo`
- **Input Box Value**: `"user"`
- **VPN Package (Monkey)**: `com.free.vpn.super.hotspot.open`
- **Turbo VPN Package**: `free.vpn.unblock.proxy.turbovpn`

---

*Last Updated: Based on AppInstallationTest.java*
