#!/bin/bash

# Script to start Appium server with relaxed security
# This helps avoid permission errors on physical devices
# Usage: ./start-appium.sh

echo "Starting Appium server with relaxed security..."
echo "Server will be available at: http://127.0.0.1:4723"
echo "Press Ctrl+C to stop the server"
echo ""
echo "Note: Using --relaxed-security flag to avoid permission issues"
echo ""

# Start Appium with relaxed security to avoid WRITE_SECURE_SETTINGS errors
appium --relaxed-security

