# Quick Start Guide

## Step-by-Step: Running Your First Test

### Step 1: Start Appium Server (In a SEPARATE Terminal)

**Open a NEW terminal window** (keep it open) and run:

```bash
appium
```

You should see output like:
```
[Appium] Appium REST http interface listener started on 0.0.0.0:4723
```

**Important:** Keep this terminal window open and running. The Appium server must be running before you execute tests.

### Step 2: Verify Your Device is Connected

In another terminal, check your device:

```bash
adb devices
```

You should see your device listed:
```
List of devices attached
64a7aef0    device
```

### Step 3: Run Your Tests (In a DIFFERENT Terminal)

**Open ANOTHER terminal window** (or use your project terminal) and run:

```bash
cd /Users/achintyakaushaljha/Desktop/appium
mvn test
```

### Summary: You Need 2 Terminal Windows

1. **Terminal 1**: Running Appium server (`appium`)
   - Keep this running
   - Don't close it while testing

2. **Terminal 2**: Running your tests (`mvn test`)
   - Run your Maven commands here
   - This is where you'll see test results

## Visual Workflow

```
Terminal 1 (Appium Server)          Terminal 2 (Your Tests)
─────────────────────────           ────────────────────────
$ appium                            $ cd /Users/achintyakaushaljha/Desktop/appium
[Appium] Starting...                 $ mvn test
[Appium] Server running on           [INFO] Running tests...
       http://127.0.0.1:4723        [INFO] Test results...
       (Keep this running)          [INFO] Tests completed
```

## Troubleshooting

### "Connection refused" error
- **Problem**: Appium server is not running
- **Solution**: Start Appium server in Terminal 1 first

### "Device not found" error
- **Problem**: Device not connected or not authorized
- **Solution**: Run `adb devices` and ensure device shows as "device" (not "unauthorized")

### Tests hang or timeout
- **Problem**: Appium server might have crashed
- **Solution**: Check Terminal 1 for errors, restart Appium server

## Pro Tips

1. **Use the helper script** to start Appium:
   ```bash
   ./start-appium.sh
   ```

2. **Run Appium in background** (optional):
   ```bash
   appium &
   ```

3. **Check if Appium is running**:
   ```bash
   curl http://127.0.0.1:4723/status
   ```

4. **Stop Appium server**:
   - If in foreground: Press `Ctrl+C`
   - If in background: `pkill -f appium`

