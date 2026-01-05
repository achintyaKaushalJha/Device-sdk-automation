package com.appium.utils;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

public class AppiumDriverManager {
    
    private static AndroidDriver driver;
    private static final String APPIUM_SERVER_URL = "http://127.0.0.1:4723";
    
    /**
     * Creates and returns an AndroidDriver instance for a physical device
     * 
     * @param deviceName The name or UDID of the physical device
     * @param appPath Path to the APK file to install (can be null if app is already installed)
     * @return AndroidDriver instance
     * @throws MalformedURLException if the Appium server URL is invalid
     */
    public static AndroidDriver getAndroidDriver(String deviceName, String appPath) 
            throws MalformedURLException {
        
        UiAutomator2Options options = new UiAutomator2Options();
        
        // Device configuration
        options.setDeviceName(deviceName);
        options.setPlatformName("Android");
        
        // App configuration - if appPath is provided, Appium will install it
        if (appPath != null && !appPath.isEmpty()) {
            options.setApp(appPath);
        }
        
        // Optional: Set app package and activity if app is already installed
        // options.setAppPackage("com.example.app");
        // options.setAppActivity("com.example.app.MainActivity");
        
        // Additional options
        options.setAutomationName("UiAutomator2");
        options.setNoReset(false); // Set to true if you don't want to reset app state
        options.setFullReset(false); // Set to true if you want to uninstall app before installing
        
        // Options to avoid secure settings permission issues on physical devices
        options.setSkipUnlock(true); // Skip device unlock (avoids secure settings modifications)
        options.setAutoGrantPermissions(true); // Auto-grant app permissions (but skip secure settings)
        options.setSkipServerInstallation(true); // Skip server installation if already installed
        
        // Additional options to prevent secure settings modifications
        // These help avoid WRITE_SECURE_SETTINGS permission errors
        try {
            // Try to set additional options that might help
            options.setUiautomator2ServerLaunchTimeout(Duration.ofSeconds(60)); // Increase timeout
        } catch (Exception e) {
            // Ignore if option doesn't exist in this version
        }
        
        // Create driver instance
        driver = new AndroidDriver(new URL(APPIUM_SERVER_URL), options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        
        return driver;
    }
    
    /**
     * Gets the current driver instance
     * @return AndroidDriver instance
     */
    public static AndroidDriver getDriver() {
        return driver;
    }
    
    /**
     * Creates and returns an AndroidDriver instance for an already-installed app
     * This method connects to an app that's already installed on the device
     * 
     * @param deviceName The name or UDID of the physical device
     * @param packageName The package name of the installed app
     * @return AndroidDriver instance
     * @throws MalformedURLException if the Appium server URL is invalid
     */
    public static AndroidDriver getAndroidDriverForInstalledApp(String deviceName, String packageName) 
            throws MalformedURLException {
        
        UiAutomator2Options options = new UiAutomator2Options();
        
        // Device configuration
        options.setDeviceName(deviceName);
        options.setPlatformName("Android");
        
        // Connect to already-installed app
        options.setAppPackage(packageName);
        // Note: You may need to specify the main activity
        // options.setAppActivity("com.example.app.MainActivity");
        
        // Additional options
        options.setAutomationName("UiAutomator2");
        options.setNoReset(true); // Don't reset app state
        options.setFullReset(false);
        
        // Options to avoid secure settings permission issues on physical devices
        options.setSkipUnlock(true);
        options.setAutoGrantPermissions(true);
        options.setSkipServerInstallation(true);
        
        // Additional options to prevent secure settings modifications
        try {
            options.setUiautomator2ServerLaunchTimeout(Duration.ofSeconds(60));
        } catch (Exception e) {
            // Ignore if option doesn't exist in this version
        }
        
        // Create driver instance
        driver = new AndroidDriver(new URL(APPIUM_SERVER_URL), options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        
        return driver;
    }
    
    /**
     * Closes the driver and quits the session
     */
    public static void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}

