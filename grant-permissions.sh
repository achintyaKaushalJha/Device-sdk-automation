#!/bin/bash

# Script to grant WRITE_SECURE_SETTINGS permission for Appium
# This helps avoid permission errors when Appium tries to modify secure settings
# 
# Usage: ./grant-permissions.sh [device_id]
# If device_id is not provided, it will use the first connected device

DEVICE_ID=${1:-""}

if [ -z "$DEVICE_ID" ]; then
    echo "No device ID provided. Using first connected device..."
    DEVICE_ID=$(adb devices | grep -v "List" | grep "device" | head -1 | awk '{print $1}')
    
    if [ -z "$DEVICE_ID" ]; then
        echo "Error: No device found. Please connect your device and enable USB debugging."
        exit 1
    fi
fi

echo "Granting WRITE_SECURE_SETTINGS permission for device: $DEVICE_ID"
echo "Note: This requires the device to be authorized for USB debugging."

# Grant the permission to the Appium settings app (required for Appium operations)
echo "Attempting to grant permission to Appium settings app..."
adb -s $DEVICE_ID shell pm grant io.appium.settings android.permission.WRITE_SECURE_SETTINGS 2>/dev/null && echo "✓ Permission granted to io.appium.settings" || echo "✗ Could not grant permission to io.appium.settings"

# Also try granting to shell user (fallback)
echo "Attempting to grant permission to shell user..."
adb -s $DEVICE_ID shell pm grant com.android.shell android.permission.WRITE_SECURE_SETTINGS 2>/dev/null && echo "✓ Permission granted to com.android.shell" || echo "✗ Could not grant permission to com.android.shell"

# Alternative: Try to grant via settings (may require root or special permissions)
echo ""
echo "If the above doesn't work, you may need to:"
echo "1. Enable 'USB debugging (Security settings)' in Developer Options"
echo "2. Or use the Appium configuration that skips secure settings modifications"
echo ""
echo "The AppiumDriverManager has been configured to skip unlock operations"
echo "which should avoid most secure settings permission issues."

