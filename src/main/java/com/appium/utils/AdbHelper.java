package com.appium.utils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.regex.Pattern;

/**
 * Helper class for ADB operations
 * This allows us to install apps and check installation status without going through Appium's initialization
 */
public class AdbHelper {

    private final String deviceId;

    public AdbHelper(String deviceId) {
        this.deviceId = deviceId;
    }

    /**
     * Checks if an app is installed on the device
     */
    public boolean isAppInstalled(String packageName) {
        try {
            Process process = Runtime.getRuntime().exec(
                new String[]{"adb", "-s", deviceId, "shell", "pm", "list", "packages", packageName}
            );

            BufferedReader reader =
                    new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line = reader.readLine();
            reader.close();
            process.waitFor();

            return line != null && line.contains("package:" + packageName);
        } catch (Exception e) {
            System.err.println("Error checking if app is installed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Uninstalls an app from the device
     */
    public boolean uninstallApp(String packageName) {
        try {
            System.out.println("Uninstalling app: " + packageName);
            Process process = Runtime.getRuntime().exec(
                new String[]{"adb", "-s", deviceId, "uninstall", packageName}
            );

            BufferedReader reader =
                    new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader errorReader =
                    new BufferedReader(new InputStreamReader(process.getErrorStream()));

            String line;
            StringBuilder output = new StringBuilder();

            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
                System.out.println("ADB Uninstall: " + line);
            }
            while ((line = errorReader.readLine()) != null) {
                output.append(line).append("\n");
                System.out.println("ADB Uninstall Error: " + line);
            }

            reader.close();
            errorReader.close();

            int exitCode = process.waitFor();
            String outputStr = output.toString();

            if (exitCode == 0 || outputStr.contains("Success")) {
                System.out.println("✓ App uninstalled successfully");
                return true;
            } else {
                return outputStr.contains("not installed");
            }
        } catch (Exception e) {
            System.err.println("Error uninstalling app: " + e.getMessage());
            return false;
        }
    }

    /**
     * Installs an APK file on the device
     */
    public boolean installApp(String apkPath, boolean forceReinstall) {
        try {
            System.out.println("Installing app via ADB: " + apkPath);

            if (forceReinstall) {
                String packageName = getPackageName(apkPath);
                if (packageName != null && isAppInstalled(packageName)) {
                    uninstallApp(packageName);
                    Thread.sleep(1000);
                }
            }

            Process process = Runtime.getRuntime().exec(
                new String[]{"adb", "-s", deviceId, "install", "-r", apkPath}
            );

            BufferedReader reader =
                    new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader errorReader =
                    new BufferedReader(new InputStreamReader(process.getErrorStream()));

            String line;
            StringBuilder output = new StringBuilder();
            StringBuilder errorOutput = new StringBuilder();

            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
                System.out.println("ADB Install: " + line);
            }
            while ((line = errorReader.readLine()) != null) {
                errorOutput.append(line).append("\n");
                System.out.println("ADB Install Error: " + line);
            }

            reader.close();
            errorReader.close();

            process.waitFor();
            String allOutput = output + errorOutput.toString();

            if (allOutput.toLowerCase().contains("success")) {
                System.out.println("✓ App installed successfully");
                return true;
            }

            System.err.println("✗ App installation failed");
            System.err.println(allOutput);
            return false;

        } catch (Exception e) {
            System.err.println("Error installing app: " + e.getMessage());
            return false;
        }
    }

    public boolean installApp(String apkPath) {
        return installApp(apkPath, false);
    }

    /**
     * Extracts package name from APK file
     */
    public String getPackageName(String apkPath) {
        try {
            Process process = Runtime.getRuntime().exec(
                new String[]{"aapt", "dump", "badging", apkPath}
            );

            BufferedReader reader =
                    new BufferedReader(new InputStreamReader(process.getInputStream()));

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("package: name=")) {
                    Pattern pattern = Pattern.compile("name='([^']+)'");
                    var matcher = pattern.matcher(line);
                    if (matcher.find()) {
                        reader.close();
                        process.waitFor();
                        return matcher.group(1);
                    }
                }
            }
            reader.close();
            process.waitFor();
        } catch (Exception e) {
            System.err.println("Error extracting package name: " + e.getMessage());
        }
        return null;
    }

    /**
     * Launches an app by package name and brings it to foreground
     */
    public boolean launchApp(String packageName, String activityName) {
        try {
            String command;
            if (activityName != null && !activityName.isEmpty()) {
                // Use am start with flags to bring app to foreground
                command = "am start -n " + packageName + "/" + activityName + " --activity-clear-top";
            } else {
                // Use monkey to launch app (brings to foreground automatically)
                command = "monkey -p " + packageName +
                        " -c android.intent.category.LAUNCHER 1";
            }

            System.out.println("Executing: adb shell " + command);
            Process process = Runtime.getRuntime().exec(
                new String[]{"adb", "-s", deviceId, "shell", command}
            );

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println("Launch output: " + line);
            }
            while ((line = errorReader.readLine()) != null) {
                System.err.println("Launch error: " + line);
            }
            
            reader.close();
            errorReader.close();
            
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                System.out.println("✓ App launch command executed successfully");
                
                // Bring app to foreground explicitly
                bringAppToForeground(packageName);
                
                return true;
            } else {
                System.err.println("⚠ App launch command exited with code: " + exitCode);
                return false;
            }

        } catch (Exception e) {
            System.err.println("Error launching app: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Brings an app to foreground using monkey command (most reliable)
     */
    public void bringAppToForeground(String packageName) {
        try {
            // Use monkey command which reliably brings app to foreground
            System.out.println("Bringing app to foreground...");
            Process process = Runtime.getRuntime().exec(
                new String[]{"adb", "-s", deviceId, "shell", "monkey -p " + packageName + " -c android.intent.category.LAUNCHER 1"}
            );
            process.waitFor();
            System.out.println("✓ App should now be visible on device");
        } catch (Exception e) {
            System.err.println("⚠ Could not bring app to foreground: " + e.getMessage());
        }
    }
    
    /**
     * Checks if an app is currently running in foreground
     */
    public boolean isAppRunning(String packageName) {
        try {
            // Use dumpsys window to check current focus
            Process process = Runtime.getRuntime().exec(
                new String[]{"adb", "-s", deviceId, "shell", "dumpsys", "window", "windows"}
            );

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                // Check for mCurrentFocus or mFocusedApp which contain the current app
                if ((line.contains("mCurrentFocus") || line.contains("mFocusedApp")) 
                    && line.contains(packageName)) {
                    reader.close();
                    process.waitFor();
                    return true;
                }
            }
            reader.close();
            process.waitFor();
        } catch (Exception e) {
            System.err.println("Error checking if app is running: " + e.getMessage());
        }
        return false;
    }

    // ================= VPN HELPERS (ADDED) =================

    /**
     * Checks if Developer Options is enabled on the device
     */
    public boolean isDeveloperModeEnabled() {
        try {
            Process process = Runtime.getRuntime().exec(
                new String[]{"adb", "-s", deviceId, "shell", "settings", "get", "global", "development_settings_enabled"}
            );

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line = reader.readLine();
            reader.close();
            process.waitFor();

            // Returns "1" if enabled, "0" or null if disabled
            return line != null && line.trim().equals("1");
        } catch (Exception e) {
            System.err.println("Error checking developer mode: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Checks if SIM card is present in the device
     */
    public boolean isSimPresent() {
        try {
            Process process = Runtime.getRuntime().exec(
                new String[]{"adb", "-s", deviceId, "shell", "getprop", "gsm.sim.state"}
            );

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line = reader.readLine();
            reader.close();
            process.waitFor();

            // Returns "1" or "5" if SIM is present and ready, "0" or empty if not
            if (line != null) {
                String simState = line.trim();
                // State 1 = ABSENT, 2 = PIN_REQUIRED, 3 = PUK_REQUIRED, 5 = READY
                // We consider it present if state is not "1" (ABSENT)
                return !simState.equals("1") && !simState.isEmpty();
            }
            return false;
        } catch (Exception e) {
            System.err.println("Error checking SIM presence: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Checks if ADB is connected (we're already connected via this helper, so this should be true)
     */
    public boolean isAdbConnected() {
        try {
            // Check if device is still connected via ADB
            Process process = Runtime.getRuntime().exec(
                new String[]{"adb", "-s", deviceId, "shell", "echo", "connected"}
            );
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            System.err.println("Error checking ADB connection: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Checks if ADB debugging is enabled on the device
     */
    public boolean isAdbEnabled() {
        try {
            Process process = Runtime.getRuntime().exec(
                new String[]{"adb", "-s", deviceId, "shell", "settings", "get", "global", "adb_enabled"}
            );

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line = reader.readLine();
            reader.close();
            process.waitFor();

            // Returns "1" if enabled, "0" or null if disabled
            return line != null && line.trim().equals("1");
        } catch (Exception e) {
            System.err.println("Error checking ADB enabled status: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Checks if OEM unlock is allowed on the device
     */
    public boolean isOemUnlockAllowed() {
        try {
            Process process = Runtime.getRuntime().exec(
                new String[]{"adb", "-s", deviceId, "shell", "getprop", "sys.oem_unlock_allowed"}
            );

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line = reader.readLine();
            reader.close();
            process.waitFor();

            // Returns "1" if allowed, "0" or empty if not allowed
            return line != null && line.trim().equals("1");
        } catch (Exception e) {
            System.err.println("Error checking OEM unlock allowed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Checks if Accessibility Services are enabled on the device
     */
    public boolean isAccessibilityEnabled() {
        try {
            // First, try checking settings - this is more reliable
            Process settingsProcess = Runtime.getRuntime().exec(
                new String[]{"adb", "-s", deviceId, "shell", "settings", "get", "secure", "enabled_accessibility_services"}
            );
            BufferedReader settingsReader = new BufferedReader(new InputStreamReader(settingsProcess.getInputStream()));
            String settingsLine = settingsReader.readLine();
            settingsReader.close();
            settingsProcess.waitFor();
            
            // If the setting returns a non-null, non-empty value, accessibility is enabled
            if (settingsLine != null && !settingsLine.trim().isEmpty() && !settingsLine.trim().equals("null")) {
                System.out.println("Accessibility services found via settings: " + settingsLine.trim());
                return true;
            }
            
            // Fallback: Use dumpsys accessibility to check if any accessibility services are enabled
            Process process = Runtime.getRuntime().exec(
                new String[]{"adb", "-s", deviceId, "shell", "dumpsys", "accessibility"}
            );

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            boolean foundEnabled = false;
            
            while ((line = reader.readLine()) != null) {
                // Look for "Enabled services:" line which lists enabled services
                if (line.contains("Enabled services:")) {
                    // Check if there's content after "Enabled services:" (not just empty braces)
                    String afterColon = line.substring(line.indexOf("Enabled services:") + "Enabled services:".length()).trim();
                    // If there's content (not just empty braces {}), accessibility is enabled
                    if (!afterColon.isEmpty() && !afterColon.equals("{}") && !afterColon.equals("{{}}")) {
                        foundEnabled = true;
                        System.out.println("Accessibility services found via dumpsys: " + line);
                        break;
                    }
                }
                // Alternative check: look for enabled services in different format
                if (line.contains("mEnabledServices") && line.contains(":")) {
                    String afterColon = line.substring(line.indexOf(":") + 1).trim();
                    if (!afterColon.isEmpty() && !afterColon.equals("null") && !afterColon.equals("{}")) {
                        foundEnabled = true;
                        System.out.println("Accessibility services found via mEnabledServices: " + line);
                        break;
                    }
                }
                // Check for accessibility state flags
                if (line.contains("mIsEnabled=true") || line.contains("enabled=true")) {
                    foundEnabled = true;
                    System.out.println("Accessibility enabled flag found: " + line);
                    break;
                }
            }
            reader.close();
            process.waitFor();
            
            return foundEnabled;
        } catch (Exception e) {
            System.err.println("Error checking accessibility enabled: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Checks whether a VPN connection is active on the device
     */
    public boolean isVpnConnected() {
        try {
            Process process = Runtime.getRuntime().exec(
                new String[]{"adb", "-s", deviceId, "shell", "dumpsys", "connectivity"}
            );

            BufferedReader reader =
                    new BufferedReader(new InputStreamReader(process.getInputStream()));

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.toLowerCase().contains("vpn")
                        && line.toLowerCase().contains("connected")) {
                    reader.close();
                    process.waitFor();
                    return true;
                }
            }

            reader.close();
            process.waitFor();
        } catch (Exception e) {
            System.err.println("Error checking VPN status: " + e.getMessage());
        }
        return false;
    }

    /**
     * Explicit helper to launch VPN apps
     */
    public boolean launchVpnApp(String vpnPackage, String vpnActivity) {
        return launchApp(vpnPackage, vpnActivity);
    }
    
    /**
     * Checks if the device is rooted
     */
    public boolean isDeviceRooted() {
        try {
            // Try to execute su command - if it works, device is rooted
            Process process = Runtime.getRuntime().exec(
                new String[]{"adb", "-s", deviceId, "shell", "su", "-c", "echo", "root_check"}
            );
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            
            String line = reader.readLine();
            String errorLine = errorReader.readLine();
            reader.close();
            errorReader.close();
            
            int exitCode = process.waitFor();
            
            // If su command succeeds (exit code 0) and returns "root_check", device is rooted
            if (exitCode == 0 && line != null && line.trim().equals("root_check")) {
                return true;
            }
            
            // Alternative: Check for root-related properties
            Process propProcess = Runtime.getRuntime().exec(
                new String[]{"adb", "-s", deviceId, "shell", "getprop", "ro.build.tags"}
            );
            BufferedReader propReader = new BufferedReader(new InputStreamReader(propProcess.getInputStream()));
            String propLine = propReader.readLine();
            propReader.close();
            propProcess.waitFor();
            
            // If build tags contain "test-keys" or "dev-keys", might indicate root
            if (propLine != null && (propLine.contains("test-keys") || propLine.contains("dev-keys"))) {
                return true;
            }
            
            return false;
        } catch (Exception e) {
            System.err.println("Error checking if device is rooted: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Gets the device model name
     */
    public String getDeviceModel() {
        try {
            Process process = Runtime.getRuntime().exec(
                new String[]{"adb", "-s", deviceId, "shell", "getprop", "ro.product.model"}
            );
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line = reader.readLine();
            reader.close();
            process.waitFor();
            
            return line != null ? line.trim() : null;
        } catch (Exception e) {
            System.err.println("Error getting device model: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Launches an app using monkey command: adb shell monkey -p <package> -c android.intent.category.LAUNCHER 1
     */
    public boolean launchAppWithMonkey(String packageName) {
        try {
            System.out.println("Launching app using monkey command: " + packageName);
            Process process = Runtime.getRuntime().exec(
                new String[]{"adb", "-s", deviceId, "shell", "monkey", "-p", packageName, 
                            "-c", "android.intent.category.LAUNCHER", "1"}
            );
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            
            String line;
            StringBuilder output = new StringBuilder();
            StringBuilder errorOutput = new StringBuilder();
            
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
                System.out.println("Monkey output: " + line);
            }
            while ((line = errorReader.readLine()) != null) {
                errorOutput.append(line).append("\n");
                System.err.println("Monkey error: " + line);
            }
            
            reader.close();
            errorReader.close();
            
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                System.out.println("✓ App launched successfully using monkey command");
                return true;
            } else {
                System.err.println("✗ Monkey command failed with exit code: " + exitCode);
                return false;
            }
        } catch (Exception e) {
            System.err.println("Error launching app with monkey command: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
