# Appium Java Project

This project demonstrates how to use Appium with Java to install and test apps on physical Android devices.

## Prerequisites

1. **Java Development Kit (JDK) 11 or higher**
   - Download from: https://adoptium.net/
   - Verify installation: `java -version`

2. **Maven**
   - Download from: https://maven.apache.org/download.cgi
   - Verify installation: `mvn -version`

3. **Android SDK**
   - Download Android Studio: https://developer.android.com/studio
   - Set ANDROID_HOME environment variable
   - Add platform-tools to PATH (contains adb)

4. **Appium Server**
   - Install via npm: `npm install -g appium`
   - Install UiAutomator2 driver: `appium driver install uiautomator2`
   - Start Appium server: `appium`

5. **Physical Android Device**
   - Enable Developer Options on your device
   - Enable USB Debugging
   - Connect device via USB
   - Authorize USB debugging when prompted
   - Verify connection: `adb devices`

## Project Structure

```
appium/
├── pom.xml                          # Maven configuration
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── appium/
│   │               └── utils/
│   │                   └── AppiumDriverManager.java
│   └── test/
│       ├── java/
│       │   └── com/
│       │       └── appium/
│       │           └── tests/
│       │               └── AppInstallationTest.java
│       └── resources/
│           └── apps/                # Place your APK files here
└── README.md
```

## Setup Instructions

1. **Clone or navigate to the project directory**
   ```bash
   cd /Users/achintyakaushaljha/Desktop/appium
   ```

2. **Connect your physical device**
   - Connect your Android device via USB
   - Enable USB debugging
   - Run `adb devices` to verify connection
   - Note your device name/UDID from the output

3. **Start Appium Server (IMPORTANT: In a SEPARATE Terminal)**
   
   ⚠️ **CRITICAL**: The Appium server must be started in a **separate terminal window** and kept running while you execute tests.
   
   **Open a NEW terminal window** (this will be your "Appium Server Terminal") and run:
   
   **Option 1: Simple start (recommended)**
   ```bash
   appium
   ```
   
   **Option 2: Using the provided script**
   ```bash
   ./start-appium.sh
   ```
   
   **Option 3: Start with specific port**
   ```bash
   appium --port 4723
   ```
   
   **Option 4: Start in background (macOS/Linux)**
   ```bash
   appium &
   ```
   
   The server will start on `http://127.0.0.1:4723` by default.
   
   **Keep this terminal open!** The Appium server must remain running while you execute tests.
   
   **Verify Appium is running:**
   - You should see output like: `[Appium] Appium REST http interface listener started on 0.0.0.0:4723`
   - Open a new terminal and test: `curl http://127.0.0.1:4723/status`
   - Or visit in browser: `http://127.0.0.1:4723/status`
   
   **To stop the server:**
   - If running in foreground: Press `Ctrl+C`
   - If running in background: Find the process and kill it: `pkill -f appium`

4. **Update test configuration**
   - Open `src/test/java/com/appium/tests/AppInstallationTest.java`
   - Update `DEVICE_NAME` with your device UDID (from `adb devices`)
   - Update `APP_PATH` with the path to your APK file

5. **Build the project**
   ```bash
   mvn clean compile
   ```

6. **Run tests**
   ```bash
   mvn test
   ```

## Finding Your Device Name

Run the following command to find your device:
```bash
adb devices
```

Output example:
```
List of devices attached
RZ8R90ABCDE    device
```

Use `RZ8R90ABCDE` as your `DEVICE_NAME` in the test file.

## APK File Path

You can place your APK file in:
- `src/test/resources/apps/` directory (recommended)
- Any absolute path on your system

Example:
```java
private static final String APP_PATH = "src/test/resources/apps/myapp.apk";
// or
private static final String APP_PATH = "/Users/username/Downloads/myapp.apk";
```

## Running Tests

### Run all tests
```bash
mvn test
```

### Run specific test class
```bash
mvn test -Dtest=AppInstallationTest
```

### Run specific test method
```bash
mvn test -Dtest=AppInstallationTest#testAppInstallation
```

## Troubleshooting

### Device not detected
- Ensure USB debugging is enabled
- Run `adb kill-server && adb start-server`
- Check USB cable connection
- Try different USB port

### Appium connection failed
- Ensure Appium server is running: `appium`
- Check if port 4723 is available
- Verify Appium server URL in `AppiumDriverManager.java`

### App installation fails
- Verify APK file path is correct
- Check if APK is valid and not corrupted
- Ensure device has enough storage space
- Check device logs: `adb logcat`

### Permission denial: WRITE_SECURE_SETTINGS error
If you get an error like:
```
java.lang.SecurityException: Permission denial, must have one of: [android.permission.WRITE_SECURE_SETTINGS]
```

**Solution 1 (Recommended):** The code has been updated to skip operations that require secure settings. Try running your tests again.

**Solution 2:** Enable additional developer options on your device:
1. Go to **Settings** → **Developer Options**
2. Enable **"USB debugging (Security settings)"** if available
3. Some devices have **"Disable permission monitoring"** - enable it

**Solution 3:** Grant permission via ADB (may require root or special device):
```bash
./grant-permissions.sh 64a7aef0
```

**Solution 4:** If the above don't work, the `AppiumDriverManager` is configured with `setSkipUnlock(true)` which should avoid most secure settings operations. The error might be from Appium server initialization - try restarting the Appium server.

### Build errors
- Ensure Java 11+ is installed: `java -version`
- Ensure Maven is installed: `mvn -version`
- Try cleaning and rebuilding: `mvn clean install`

## Additional Resources

- [Appium Documentation](http://appium.io/docs/en/about-appium/intro/)
- [Appium Java Client](https://github.com/appium/java-client)
- [UiAutomator2 Driver](https://github.com/appium/appium-uiautomator2-driver)

## Notes

- The app will be automatically installed when you provide the `APP_PATH` in the driver options
- Set `setFullReset(true)` if you want to uninstall the app before installing
- Set `setNoReset(true)` if you don't want to reset app data
- The driver will wait up to 10 seconds for elements (implicit wait)

