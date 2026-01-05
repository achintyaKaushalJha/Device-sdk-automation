#!/bin/bash

# Script to start Appium server without relaxed security
# Usage: ./start-appium-normal.sh

echo "Starting Appium server (normal mode)..."
echo "Server will be available at: http://127.0.0.1:4723"
echo "Press Ctrl+C to stop the server"
echo ""

appium

