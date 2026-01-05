package com.appium.tests;

import com.appium.utils.AdbHelper;
import com.appium.utils.AppiumDriverManager;
import io.appium.java_client.android.AndroidDriver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.TimeoutException;

import java.time.Duration;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AppInstallationTest {

    private AndroidDriver driver;
    private AdbHelper adbHelper;
    
    // Store JSON result from testAppInteraction for reuse in other test cases
    private static JsonNode storedJsonResult = null;
    
    // Store fingerprint from first testAppInteraction call for comparison
    private static String storedFingerprint = null;

    private static final String DEVICE_NAME = "0K53822135212B22";
    private static final String APP_PATH =
            "/Users/achintyakaushaljha/Downloads/app-release (8).apk";
    private static final String APP_PACKAGE_NAME = "id.bureau.sdkdemo";
    private static final String INPUT_BOX_VALUE = "user"; // Value entered in INPUT_BOX during testAppInteraction
    
    // VPN Package for monkey command test
    private static final String VPN_PACKAGE_MONKEY = "com.free.vpn.super.hotspot.open";
    
    // VPN Connect Button Locator
    public static final By VPN_CONNECT_BUTTON_MONKEY = 
            By.xpath("//android.widget.ImageView[@resource-id=\"com.free.vpn.super.hotspot.open:id/iv_connect\"]");

    // ================== TURBO VPN CONFIG ==================
    private static final String VPN_PACKAGE =
            "free.vpn.unblock.proxy.turbovpn";
    private static final String VPN_LAUNCH_ACTIVITY =
            "free.vpn.unblock.proxy.turbovpn.ui.launcher.LauncherActivity";
    // ======================================================

    public static final By DEVICE_ONLY_CTA =
            By.xpath("//androidx.compose.ui.platform.w0/android.view.View/android.view.View/android.view.View[3]/android.widget.Button");
    public static final By INPUT_BOX =
            By.xpath("//android.widget.EditText");
    public static final By SUBMIT_BUTTON =
            By.xpath("//android.widget.Button");
    public static final By RESULT_TEXT_VIEW =
            By.xpath("//android.widget.ScrollView/android.view.View[3]/android.widget.TextView");
            

    // VPN UI Locators
    public static final By VPN_CLOSE_BUTTON = 
            By.xpath("//android.widget.ImageView[@resource-id='free.vpn.unblock.proxy.turbovpn:id/iv_close_left']");
    public static final By VPN_CONNECT_BUTTON = 
            By.xpath("//android.widget.ImageView[@resource-id='free.vpn.unblock.proxy.turbovpn:id/connectImageView']");
    public static final By VPN_CONNECT_FIRST_CLOSE = 
            By.xpath("//android.widget.ImageView[@resource-id='free.vpn.unblock.proxy.turbovpn:id/iv_close_btn']");

    private static final int WAIT_TIMEOUT_SECONDS = 30;

    @BeforeEach
    public void setUp(TestInfo testInfo) {
        System.out.println("Setting up test: " + testInfo.getDisplayName());
        System.out.println("Device Name: " + DEVICE_NAME);
        System.out.println("App Path: " + APP_PATH);

        adbHelper = new AdbHelper(DEVICE_NAME);
    }

    @Test
    @Order(2)
    public void testAppInstallation() {

        // Step 0: Launch Turbo VPN before installation
        System.out.println("\n=== STEP 0: LAUNCHING TURBO VPN ===");
        
        if (adbHelper.isAppInstalled(VPN_PACKAGE)) {
            System.out.println("✓ Turbo VPN is installed");
            System.out.println("Launching Turbo VPN...");
            
            // Try launching with activity first
            boolean launched = adbHelper.launchApp(VPN_PACKAGE, VPN_LAUNCH_ACTIVITY);
            if (!launched) {
                System.out.println("⚠ Launch with activity failed, trying without activity...");
                // Try without activity name (will use default launcher activity)
                launched = adbHelper.launchApp(VPN_PACKAGE, null);
            }
            
            if (launched) {
                System.out.println("✓ Turbo VPN launch command sent");
                System.out.println("  Please check your device - Turbo VPN should be visible on screen");
                
                // Wait for app to appear on screen
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                
                // Verify app is running/visible
                if (adbHelper.isAppRunning(VPN_PACKAGE)) {
                    System.out.println("✓ Turbo VPN is running and should be visible on device");
                } else {
                    System.out.println("⚠ Turbo VPN may not be in foreground");
                }
                
                // Wait for VPN UI to load
                try {
                    Thread.sleep(3000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                
                // Connect with Appium to interact with VPN UI
                System.out.println("\nConnecting with Appium to interact with VPN UI...");
                AndroidDriver vpnDriver = null;
                try {
                    vpnDriver = AppiumDriverManager.getAndroidDriverForInstalledApp(DEVICE_NAME, VPN_PACKAGE);
                    System.out.println("✓ Connected to Turbo VPN app");
                    
                    WebDriverWait vpnWait = new WebDriverWait(vpnDriver, Duration.ofSeconds(WAIT_TIMEOUT_SECONDS));
                    
                    // Step 1: Click VPN Close Button
                    System.out.println("\nStep 1: Clicking VPN Close Button...");
                    vpnWait.until(ExpectedConditions.elementToBeClickable(VPN_CLOSE_BUTTON)).click();
                    System.out.println("✓ Clicked VPN Close Button");
                    
                    // Small wait between clicks
                    Thread.sleep(1000);
                    
                    // Step 2: Click Connect VPN Button
                    System.out.println("\nStep 2: Clicking Connect VPN Button...");
                    vpnWait.until(ExpectedConditions.elementToBeClickable(VPN_CONNECT_BUTTON)).click();
                    System.out.println("✓ Clicked Connect VPN Button");
                    
                    // Small wait between clicks
                    Thread.sleep(1000);
                    
                    // Step 3: Click Connect VPN First Close Button
                    System.out.println("\nStep 3: Clicking Connect VPN First Close Button...");
                    vpnWait.until(ExpectedConditions.elementToBeClickable(VPN_CONNECT_FIRST_CLOSE)).click();
                    System.out.println("✓ Clicked Connect VPN First Close Button");
                    
                    System.out.println("\n✓ All VPN UI interactions completed");
                    
                } catch (Exception e) {
                    System.err.println("⚠ Could not interact with VPN UI: " + e.getMessage());
                    System.err.println("  Proceeding with installation anyway");
                } finally {
                    // Close VPN Appium session
                    if (vpnDriver != null) {
                        try {
                            vpnDriver.quit();
                            System.out.println("✓ Closed VPN Appium session");
                        } catch (Exception e) {
                            System.err.println("⚠ Error closing VPN session: " + e.getMessage());
                        }
                    }
                }
                
                // Wait 10 seconds before proceeding to APK installation
                System.out.println("\nWaiting 10 seconds before proceeding to APK installation...");
                try {
                    Thread.sleep(10000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                System.out.println("✓ Wait completed, proceeding with APK installation");
            } else {
                System.out.println("⚠ Could not launch Turbo VPN");
                System.out.println("  Proceeding with installation anyway");
            }
        } else {
            System.out.println("⚠ Turbo VPN is NOT installed on device");
            System.out.println("  Proceeding with installation anyway");
        }

        System.out.println("\n=== Testing App Installation ===");

        String packageName = APP_PACKAGE_NAME;
        if (packageName == null || packageName.isEmpty()) {
            packageName = adbHelper.getPackageName(APP_PATH);
            if (packageName == null) {
                System.out.println("⚠ Could not extract package name.");
                return;
            }
        }

        boolean appInstalled = adbHelper.isAppInstalled(packageName);

        if (appInstalled) {
            System.out.println("✓ App already installed, reinstalling...");
            adbHelper.uninstallApp(packageName);

            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        boolean installed = adbHelper.installApp(APP_PATH, false);
        if (!installed) {
            System.err.println("✗ Installation failed");
            return;
        }

        System.out.println("✓ App installed successfully");

        System.out.println("\nLaunching app...");
        adbHelper.launchApp(packageName, null);

        System.out.println("\nConnecting with Appium...");
        try {
            driver = AppiumDriverManager
                    .getAndroidDriverForInstalledApp(DEVICE_NAME, packageName);
            System.out.println("✓ Appium connected. Session: " + driver.getSessionId());
        } catch (Exception e) {
            System.out.println("⚠ Appium connection failed: " + e.getMessage());
            driver = null;
        }
    }

    @Test
    @Order(4)
    public void testCheckAppStatus() {
        System.out.println("\n=== Checking App Status ===");
        if (adbHelper.isAppInstalled(APP_PACKAGE_NAME)) {
            System.out.println("✓ App is installed");
        } else {
            System.out.println("✗ App is NOT installed");
        }
    }

    @Test
    @Order(5)
    public void testAppInteraction() {

        System.out.println("\n=== Testing App Interaction ===");

        if (!adbHelper.isAppInstalled(APP_PACKAGE_NAME)) {
            System.err.println("✗ App not installed. Run installation test first.");
            return;
        }

        adbHelper.launchApp(APP_PACKAGE_NAME, null);

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        try {
            driver = AppiumDriverManager
                    .getAndroidDriverForInstalledApp(DEVICE_NAME, APP_PACKAGE_NAME);
        } catch (Exception e) {
            System.err.println("✗ Appium connection failed");
            return;
        }

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(WAIT_TIMEOUT_SECONDS));

        try {
            wait.until(ExpectedConditions.elementToBeClickable(DEVICE_ONLY_CTA)).click();
            wait.until(ExpectedConditions.elementToBeClickable(INPUT_BOX)).sendKeys(INPUT_BOX_VALUE);
            wait.until(ExpectedConditions.elementToBeClickable(SUBMIT_BUTTON)).click();
            System.out.println("✓ UI interaction successful");
            
            // Wait 5 seconds after interactions
            System.out.println("\nWaiting 5 seconds...");
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            // Fetch and log text from TextView element
            System.out.println("\nFetching text from result TextView...");
            try {
                // Scroll down to bring the element into view
                System.out.println("Scrolling down to find TextView element...");
                try {
                    // Get screen dimensions
                    var size = driver.manage().window().getSize();
                    int startX = size.width / 2;
                    int startY = (int) (size.height * 0.7); // Start from 70% down
                    int endY = (int) (size.height * 0.3);   // Scroll to 30% down
                    
                    // Perform swipe gesture to scroll down
                    driver.executeScript("mobile: swipe", 
                        java.util.Map.of(
                            "startX", startX,
                            "startY", startY,
                            "endX", startX,
                            "endY", endY,
                            "duration", 800
                        ));
                    System.out.println("✓ Scrolled down");
                    
                    // Wait a bit after scrolling for UI to settle
                    Thread.sleep(1500);
                    
                } catch (Exception scrollError) {
                    System.out.println("⚠ Could not scroll: " + scrollError.getMessage());
                    System.out.println("  Trying to find element without scrolling...");
                }
                
                // Wait for element to be visible (after scrolling)
                wait.until(ExpectedConditions.visibilityOfElementLocated(RESULT_TEXT_VIEW));
                System.out.println("✓ TextView element is visible");
                
                var textViewElement = driver.findElement(RESULT_TEXT_VIEW);
                
                // Try multiple ways to get the text
                String resultText = null;
                
                // Method 1: getText()
                try {
                    resultText = textViewElement.getText();
                    System.out.println("  getText() result: '" + resultText + "'");
                } catch (Exception e) {
                    System.out.println("  getText() failed: " + e.getMessage());
                }
                
                // Method 2: getAttribute("text")
                if (resultText == null || resultText.isEmpty()) {
                    try {
                        resultText = textViewElement.getAttribute("text");
                        System.out.println("  getAttribute('text') result: '" + resultText + "'");
                    } catch (Exception e) {
                        System.out.println("  getAttribute('text') failed: " + e.getMessage());
                    }
                }
                
                // Method 3: getAttribute("content-desc")
                if (resultText == null || resultText.isEmpty()) {
                    try {
                        resultText = textViewElement.getAttribute("content-desc");
                        System.out.println("  getAttribute('content-desc') result: '" + resultText + "'");
                    } catch (Exception e) {
                        System.out.println("  getAttribute('content-desc') failed: " + e.getMessage());
                    }
                }
                
                // Method 4: getAttribute("name")
                if (resultText == null || resultText.isEmpty()) {
                    try {
                        resultText = textViewElement.getAttribute("name");
                        System.out.println("  getAttribute('name') result: '" + resultText + "'");
                    } catch (Exception e) {
                        System.out.println("  getAttribute('name') failed: " + e.getMessage());
                    }
                }
                
                // Store and log the result as JSON
                if (resultText != null && !resultText.isEmpty()) {
                    ObjectMapper objectMapper = new ObjectMapper();
                    JsonNode jsonResult = null;
                    
                    try {
                        // Try to parse the text as JSON (if it's already JSON format)
                        jsonResult = objectMapper.readTree(resultText);
                        System.out.println("\n✓ Text is valid JSON format");
                    } catch (Exception jsonParseError) {
                        // If not JSON, wrap it in a JSON object
                        Map<String, Object> jsonMap = new HashMap<>();
                        jsonMap.put("text", resultText);
                        jsonMap.put("source", "TextView");
                        jsonMap.put("timestamp", System.currentTimeMillis());
                        jsonResult = objectMapper.valueToTree(jsonMap);
                        System.out.println("\n✓ Text wrapped in JSON object");
                    }
                    
                    // Convert to pretty-printed JSON string
                    String jsonString = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonResult);
                    
                    System.out.println("\n✓ Text stored as JSON:");
                    System.out.println(jsonString);
                    
                    // Store the JSON for reuse in other test cases
                    storedJsonResult = jsonResult;
                    System.out.println("✓ JSON stored for use in other test cases");
                    
                    // Extract and store fingerprint for comparison in later test
                    try {
                        JsonNode fingerprintNode = jsonResult.path("fingerprint");
                        if (fingerprintNode.isMissingNode()) {
                            fingerprintNode = jsonResult.path("fingerPrint");
                        }
                        if (!fingerprintNode.isMissingNode()) {
                            storedFingerprint = fingerprintNode.asText();
                            System.out.println("✓ Fingerprint stored: " + storedFingerprint);
                        }
                    } catch (Exception e) {
                        System.out.println("⚠ Could not extract fingerprint: " + e.getMessage());
                    }
                    
                } else {
                    System.out.println("\n⚠ TextView element found but text is empty or null");
                    System.out.println("  Element details:");
                    try {
                        System.out.println("    Tag: " + textViewElement.getTagName());
                        System.out.println("    Displayed: " + textViewElement.isDisplayed());
                        System.out.println("    Enabled: " + textViewElement.isEnabled());
                    } catch (Exception e) {
                        System.out.println("    Could not get element details: " + e.getMessage());
                    }
                }
                
            } catch (TimeoutException e) {
                System.err.println("✗ Timeout waiting for TextView element: " + e.getMessage());
                System.err.println("  Element may not be visible yet or xpath is incorrect");
            } catch (Exception e) {
                System.err.println("✗ Could not fetch text from TextView: " + e.getMessage());
                e.printStackTrace();
            }
            
        } catch (Exception e) {
            System.err.println("✗ UI interaction failed: " + e.getMessage());
        }
    }

    @Test
    @Order(6)
    public void testDeveloperModeCheck() {
        System.out.println("\n=== Testing Developer Mode Check ===");
        
        // Check if JSON was fetched from testAppInteraction
        if (storedJsonResult == null) {
            fail("JSON result not available. Please run testAppInteraction first to fetch the JSON data.");
        }
        
        // Check developer mode status on device
        boolean developerModeEnabled = adbHelper.isDeveloperModeEnabled();
        System.out.println("Developer Mode on Device: " + (developerModeEnabled ? "ENABLED" : "DISABLED"));
        
        // Extract developer mode value from JSON
        JsonNode developerModeNode = storedJsonResult.path("developerMode");
        if (developerModeNode.isMissingNode()) {
            // Try alternative field names
            developerModeNode = storedJsonResult.path("developer_mode");
            if (developerModeNode.isMissingNode()) {
                developerModeNode = storedJsonResult.path("developerModeEnabled");
            }
        }
        
        if (developerModeNode.isMissingNode()) {
            fail("Developer mode field not found in JSON. Available fields: " + 
                 storedJsonResult.fieldNames().toString());
        }
        
        boolean jsonDeveloperMode = developerModeNode.asBoolean();
        System.out.println("Developer Mode in JSON: " + jsonDeveloperMode);
        
        // Assert that JSON value matches device status
        assertEquals(developerModeEnabled, jsonDeveloperMode, 
            "Developer mode in JSON (" + jsonDeveloperMode + ") should match device status (" + 
            developerModeEnabled + ")");
        
        System.out.println("✓ Developer mode check passed: JSON matches device status");
    }
    
    @Test
    @Order(7)
    public void testGooglePlayStoreInstallCheck() {
        System.out.println("\n=== Testing Google Play Store Install Check ===");
        
        // Check if JSON was fetched from testAppInteraction
        if (storedJsonResult == null) {
            fail("JSON result not available. Please run testAppInteraction first to fetch the JSON data.");
        }
        
        // Since we manually installed the app (not from Play Store), it should be false
        boolean expectedPlayStoreInstall = false;
        System.out.println("Expected Play Store Install (manual install): " + expectedPlayStoreInstall);
        
        // Extract play store install value from JSON
        JsonNode playStoreNode = storedJsonResult.path("playStoreInstall");
        if (playStoreNode.isMissingNode()) {
            // Try alternative field names
            playStoreNode = storedJsonResult.path("play_store_install");
            if (playStoreNode.isMissingNode()) {
                playStoreNode = storedJsonResult.path("googlePlayStoreInstall");
            }
            if (playStoreNode.isMissingNode()) {
                playStoreNode = storedJsonResult.path("installedFromPlayStore");
            }
        }
        
        if (playStoreNode.isMissingNode()) {
            fail("Play Store install field not found in JSON. Available fields: " + 
                 storedJsonResult.fieldNames().toString());
        }
        
        boolean jsonPlayStoreInstall = playStoreNode.asBoolean();
        System.out.println("Play Store Install in JSON: " + jsonPlayStoreInstall);
        
        // Assert that JSON value matches expected (false for manual install)
        assertEquals(expectedPlayStoreInstall, jsonPlayStoreInstall, 
            "Play Store install in JSON (" + jsonPlayStoreInstall + ") should be false since " + 
            "app was manually installed");
        
        System.out.println("✓ Play Store install check passed: JSON correctly shows manual install");
    }
    
    @Test
    @Order(8)
    public void testSimPresentCheck() {
        System.out.println("\n=== Testing SIM Present Check ===");
        
        // Check if JSON was fetched from testAppInteraction
        if (storedJsonResult == null) {
            fail("JSON result not available. Please run testAppInteraction first to fetch the JSON data.");
        }
        
        // Check SIM presence on device
        boolean simPresent = adbHelper.isSimPresent();
        System.out.println("SIM Present on Device: " + (simPresent ? "YES" : "NO"));
        
        // Extract SIM present value from JSON
        JsonNode simPresentNode = storedJsonResult.path("issimpresent");
        if (simPresentNode.isMissingNode()) {
            // Try alternative field names
            simPresentNode = storedJsonResult.path("isSimPresent");
            if (simPresentNode.isMissingNode()) {
                simPresentNode = storedJsonResult.path("simPresent");
            }
            if (simPresentNode.isMissingNode()) {
                simPresentNode = storedJsonResult.path("is_sim_present");
            }
        }
        
        if (simPresentNode.isMissingNode()) {
            fail("SIM present field not found in JSON. Available fields: " + 
                 storedJsonResult.fieldNames().toString());
        }
        
        boolean jsonSimPresent = simPresentNode.asBoolean();
        System.out.println("SIM Present in JSON: " + jsonSimPresent);
        
        // Assert that JSON value matches device status
        assertEquals(simPresent, jsonSimPresent, 
            "SIM present in JSON (" + jsonSimPresent + ") should match device status (" + 
            simPresent + ")");
        
        System.out.println("✓ SIM present check passed: JSON matches device status");
    }
    
    @Test
    @Order(9)
    public void testAdbConnectedCheck() {
        System.out.println("\n=== Testing ADB Connected Check ===");
        
        // Check if JSON was fetched from testAppInteraction
        if (storedJsonResult == null) {
            fail("JSON result not available. Please run testAppInteraction first to fetch the JSON data.");
        }
        
        // Check ADB connection status on device
        boolean adbConnected = adbHelper.isAdbConnected();
        System.out.println("ADB Connected: " + (adbConnected ? "YES" : "NO"));
        
        // Extract ADB connected value from JSON
        JsonNode adbConnectedNode = storedJsonResult.path("adbConnected");
        if (adbConnectedNode.isMissingNode()) {
            // Try alternative field names
            adbConnectedNode = storedJsonResult.path("adb_connected");
            if (adbConnectedNode.isMissingNode()) {
                adbConnectedNode = storedJsonResult.path("isAdbConnected");
            }
        }
        
        if (adbConnectedNode.isMissingNode()) {
            fail("ADB connected field not found in JSON. Available fields: " + 
                 storedJsonResult.fieldNames().toString());
        }
        
        boolean jsonAdbConnected = adbConnectedNode.asBoolean();
        System.out.println("ADB Connected in JSON: " + jsonAdbConnected);
        
        // Assert that JSON value matches device status
        assertEquals(adbConnected, jsonAdbConnected, 
            "ADB connected in JSON (" + jsonAdbConnected + ") should match device status (" + 
            adbConnected + ")");
        
        System.out.println("✓ ADB connected check passed: JSON matches device status");
    }
    
    @Test
    @Order(10)
    public void testAdbEnabledCheck() {
        System.out.println("\n=== Testing ADB Enabled Check ===");
        
        // Check if JSON was fetched from testAppInteraction
        if (storedJsonResult == null) {
            fail("JSON result not available. Please run testAppInteraction first to fetch the JSON data.");
        }
        
        // Check ADB enabled status on device
        boolean adbEnabled = adbHelper.isAdbEnabled();
        System.out.println("ADB Enabled on Device: " + (adbEnabled ? "YES" : "NO"));
        
        // Extract ADB enabled value from JSON
        JsonNode adbEnabledNode = storedJsonResult.path("adbEnabled");
        if (adbEnabledNode.isMissingNode()) {
            // Try alternative field names
            adbEnabledNode = storedJsonResult.path("adb_enabled");
            if (adbEnabledNode.isMissingNode()) {
                adbEnabledNode = storedJsonResult.path("isAdbEnabled");
            }
        }
        
        if (adbEnabledNode.isMissingNode()) {
            fail("ADB enabled field not found in JSON. Available fields: " + 
                 storedJsonResult.fieldNames().toString());
        }
        
        boolean jsonAdbEnabled = adbEnabledNode.asBoolean();
        System.out.println("ADB Enabled in JSON: " + jsonAdbEnabled);
        
        // Assert that JSON value matches device status
        assertEquals(adbEnabled, jsonAdbEnabled, 
            "ADB enabled in JSON (" + jsonAdbEnabled + ") should match device status (" + 
            adbEnabled + ")");
        
        System.out.println("✓ ADB enabled check passed: JSON matches device status");
    }
    
    @Test
    @Order(11)
    public void testOemUnlockAllowedCheck() {
        System.out.println("\n=== Testing OEM Unlock Allowed Check ===");
        
        // Check if JSON was fetched from testAppInteraction
        if (storedJsonResult == null) {
            fail("JSON result not available. Please run testAppInteraction first to fetch the JSON data.");
        }
        
        // Check OEM unlock allowed status on device
        boolean oemUnlockAllowed = adbHelper.isOemUnlockAllowed();
        System.out.println("OEM Unlock Allowed on Device: " + (oemUnlockAllowed ? "YES" : "NO"));
        
        // Extract OEM unlock allowed value from JSON
        JsonNode oemUnlockNode = storedJsonResult.path("isOemUnlockAllowed");
        if (oemUnlockNode.isMissingNode()) {
            // Try alternative field names
            oemUnlockNode = storedJsonResult.path("oemUnlockAllowed");
            if (oemUnlockNode.isMissingNode()) {
                oemUnlockNode = storedJsonResult.path("is_oem_unlock_allowed");
            }
            if (oemUnlockNode.isMissingNode()) {
                oemUnlockNode = storedJsonResult.path("oem_unlock_allowed");
            }
        }
        
        // Special case: If field is missing in JSON AND device says it's not enabled, test should pass
        if (oemUnlockNode.isMissingNode()) {
            if (!oemUnlockAllowed) {
                System.out.println("✓ OEM unlock allowed field not present in JSON, but device confirms it's disabled.");
                System.out.println("✓ Test passed: Field missing and device status is false (both indicate disabled state)");
                return; // Test passes successfully
            } else {
                fail("OEM unlock allowed field not found in JSON, but device reports it as enabled. " +
                     "Available fields: " + storedJsonResult.fieldNames().toString());
            }
        }
        
        boolean jsonOemUnlockAllowed = oemUnlockNode.asBoolean();
        System.out.println("OEM Unlock Allowed in JSON: " + jsonOemUnlockAllowed);
        
        // Assert that JSON value matches device status
        assertEquals(oemUnlockAllowed, jsonOemUnlockAllowed, 
            "OEM unlock allowed in JSON (" + jsonOemUnlockAllowed + ") should match device status (" + 
            oemUnlockAllowed + ")");
        
        System.out.println("✓ OEM unlock allowed check passed: JSON matches device status");
    }
    
    @Test
    @Order(12)
    public void testAccessibilityEnabledCheck() {
        System.out.println("\n=== Testing Accessibility Enabled Check ===");
        
        // Check if JSON was fetched from testAppInteraction
        if (storedJsonResult == null) {
            fail("JSON result not available. Please run testAppInteraction first to fetch the JSON data.");
        }
        
        // Check accessibility enabled status on device
        boolean accessibilityEnabled = adbHelper.isAccessibilityEnabled();
        System.out.println("Accessibility Enabled on Device: " + (accessibilityEnabled ? "YES" : "NO"));
        
        // Extract accessibility enabled value from JSON
        JsonNode accessibilityNode = storedJsonResult.path("accessibilityEnabled");
        if (accessibilityNode.isMissingNode()) {
            // Try alternative field names
            accessibilityNode = storedJsonResult.path("accessibility_enabled");
            if (accessibilityNode.isMissingNode()) {
                accessibilityNode = storedJsonResult.path("isAccessibilityEnabled");
            }
            if (accessibilityNode.isMissingNode()) {
                accessibilityNode = storedJsonResult.path("accessibilityenabled");
            }
        }
        
        if (accessibilityNode.isMissingNode()) {
            fail("Accessibility enabled field not found in JSON. Available fields: " + 
                 storedJsonResult.fieldNames().toString());
        }
        
        boolean jsonAccessibilityEnabled = accessibilityNode.asBoolean();
        System.out.println("Accessibility Enabled in JSON: " + jsonAccessibilityEnabled);
        
        // Assert that JSON value matches device status
        assertEquals(accessibilityEnabled, jsonAccessibilityEnabled, 
            "Accessibility enabled in JSON (" + jsonAccessibilityEnabled + ") should match device status (" + 
            accessibilityEnabled + ")");
        
        System.out.println("✓ Accessibility enabled check passed: JSON matches device status");
    }
    
    @Test
    @Order(13)
    public void testEmulatorCheck() {
        System.out.println("\n=== Testing Emulator Check ===");
        
        // Check if JSON was fetched from testAppInteraction
        if (storedJsonResult == null) {
            fail("JSON result not available. Please run testAppInteraction first to fetch the JSON data.");
        }
        
        // Extract emulator value from JSON
        JsonNode emulatorNode = storedJsonResult.path("emulator");
        if (emulatorNode.isMissingNode()) {
            // Try alternative field names
            emulatorNode = storedJsonResult.path("isEmulator");
            if (emulatorNode.isMissingNode()) {
                emulatorNode = storedJsonResult.path("is_emulator");
            }
        }
        
        if (emulatorNode.isMissingNode()) {
            fail("Emulator field not found in JSON. Available fields: " + 
                 storedJsonResult.fieldNames().toString());
        }
        
        boolean jsonEmulator = emulatorNode.asBoolean();
        System.out.println("Emulator in JSON: " + jsonEmulator);
        
        // Assert that emulator is false since we're on a physical device
        assertFalse(jsonEmulator, 
            "Emulator in JSON should be false for physical device, but got: " + 
            jsonEmulator);
        
        System.out.println("✓ Emulator check passed: JSON correctly shows false for physical device");
    }
    
    @Test
    @Order(14)
    public void testPackageNameCheck() {
        System.out.println("\n=== Testing Package Name Check ===");
        
        // Check if JSON was fetched from testAppInteraction
        if (storedJsonResult == null) {
            fail("JSON result not available. Please run testAppInteraction first to fetch the JSON data.");
        }
        
        // Expected package name
        String expectedPackageName = APP_PACKAGE_NAME; // "id.bureau.sdkdemo"
        System.out.println("Expected Package Name: " + expectedPackageName);
        
        // Extract package name value from JSON
        JsonNode packageNameNode = storedJsonResult.path("package");
        if (packageNameNode.isMissingNode()) {
            // Try alternative field names
            packageNameNode = storedJsonResult.path("package_name");
            if (packageNameNode.isMissingNode()) {
                packageNameNode = storedJsonResult.path("appPackage");
            }
            if (packageNameNode.isMissingNode()) {
                packageNameNode = storedJsonResult.path("app_package");
            }
        }
        
        if (packageNameNode.isMissingNode()) {
            fail("Package name field not found in JSON. Available fields: " + 
                 storedJsonResult.fieldNames().toString());
        }
        
        String jsonPackageName = packageNameNode.asText();
        System.out.println("Package Name in JSON: " + jsonPackageName);
        
        // Assert that package name matches expected value
        assertEquals(expectedPackageName, jsonPackageName, 
            "Package name in JSON (" + jsonPackageName + ") should match expected value (" + 
            expectedPackageName + ")");
        
        System.out.println("✓ Package name check passed: JSON correctly shows " + expectedPackageName);
    }
    
    @Test
    @Order(15)
    public void testRootedCheck() {
        System.out.println("\n=== Testing Rooted Check ===");
        
        // Check if JSON was fetched from testAppInteraction
        if (storedJsonResult == null) {
            fail("JSON result not available. Please run testAppInteraction first to fetch the JSON data.");
        }
        
        // Check if device is rooted at ADB level
        boolean deviceRooted = adbHelper.isDeviceRooted();
        System.out.println("Device Rooted (ADB check): " + (deviceRooted ? "YES" : "NO"));
        
        // Extract rooted value from JSON
        JsonNode rootedNode = storedJsonResult.path("rooted");
        if (rootedNode.isMissingNode()) {
            // Try alternative field names
            rootedNode = storedJsonResult.path("isRooted");
            if (rootedNode.isMissingNode()) {
                rootedNode = storedJsonResult.path("is_rooted");
            }
        }
        
        if (rootedNode.isMissingNode()) {
            fail("Rooted field not found in JSON. Available fields: " + 
                 storedJsonResult.fieldNames().toString());
        }
        
        boolean jsonRooted = rootedNode.asBoolean();
        System.out.println("Rooted in JSON: " + jsonRooted);
        
        // Assert that JSON value matches device status
        assertEquals(deviceRooted, jsonRooted, 
            "Rooted in JSON (" + jsonRooted + ") should match device status (" + 
            deviceRooted + ")");
        
        System.out.println("✓ Rooted check passed: JSON matches device status");
    }
    
    @Test
    @Order(16)
    public void testUserIdCheck() {
        System.out.println("\n=== Testing User ID Check ===");
        
        // Check if JSON was fetched from testAppInteraction
        if (storedJsonResult == null) {
            fail("JSON result not available. Please run testAppInteraction first to fetch the JSON data.");
        }
        
        // Expected user ID is the value entered in INPUT_BOX
        String expectedUserId = INPUT_BOX_VALUE; // "user"
        System.out.println("Expected User ID (from INPUT_BOX): " + expectedUserId);
        
        // Extract user ID value from JSON
        JsonNode userIdNode = storedJsonResult.path("userId");
        if (userIdNode.isMissingNode()) {
            // Try alternative field names
            userIdNode = storedJsonResult.path("user_id");
            if (userIdNode.isMissingNode()) {
                userIdNode = storedJsonResult.path("userid");
            }
            if (userIdNode.isMissingNode()) {
                userIdNode = storedJsonResult.path("uid");
            }
        }
        
        if (userIdNode.isMissingNode()) {
            fail("User ID field not found in JSON. Available fields: " + 
                 storedJsonResult.fieldNames().toString());
        }
        
        String jsonUserId = userIdNode.asText();
        System.out.println("User ID in JSON: " + jsonUserId);
        
        // Assert that user ID matches the value entered in INPUT_BOX
        assertEquals(expectedUserId, jsonUserId, 
            "User ID in JSON (" + jsonUserId + ") should match the value entered in INPUT_BOX (" + 
            expectedUserId + ")");
        
        System.out.println("✓ User ID check passed: JSON correctly shows " + expectedUserId);
    }
    
    @Test
    @Order(17)
    public void testDeviceModelCheck() {
        System.out.println("\n=== Testing Device Model Check ===");
        
        // Check if JSON was fetched from testAppInteraction
        if (storedJsonResult == null) {
            fail("JSON result not available. Please run testAppInteraction first to fetch the JSON data.");
        }
        
        // Get device model from ADB
        String deviceModel = adbHelper.getDeviceModel();
        if (deviceModel == null || deviceModel.isEmpty()) {
            fail("Could not retrieve device model from ADB");
        }
        System.out.println("Device Model (ADB check): " + deviceModel);
        
        // Extract model value from JSON
        JsonNode modelNode = storedJsonResult.path("model");
        if (modelNode.isMissingNode()) {
            // Try alternative field names
            modelNode = storedJsonResult.path("deviceModel");
            if (modelNode.isMissingNode()) {
                modelNode = storedJsonResult.path("device_model");
            }
            if (modelNode.isMissingNode()) {
                modelNode = storedJsonResult.path("productModel");
            }
        }
        
        if (modelNode.isMissingNode()) {
            fail("Model field not found in JSON. Available fields: " + 
                 storedJsonResult.fieldNames().toString());
        }
        
        String jsonModel = modelNode.asText();
        System.out.println("Model in JSON: " + jsonModel);
        
        // Assert that model in JSON matches device model
        assertEquals(deviceModel, jsonModel, 
            "Model in JSON (" + jsonModel + ") should match device model (" + 
            deviceModel + ")");
        
        System.out.println("✓ Device model check passed: JSON matches device model");
    }
    
    @Test
    @Order(18)
    public void testIpSecurityVpnCheck() {
        System.out.println("\n=== Testing IPSecurity VPN Check ===");
        
        // Check if JSON was fetched from testAppInteraction
        if (storedJsonResult == null) {
            fail("JSON result not available. Please run testAppInteraction first to fetch the JSON data.");
        }
        
        // Extract IPSecurity object from JSON
        JsonNode ipSecurityNode = storedJsonResult.path("IPSecurity");
        if (ipSecurityNode.isMissingNode()) {
            // Try alternative field names
            ipSecurityNode = storedJsonResult.path("ipSecurity");
            if (ipSecurityNode.isMissingNode()) {
                ipSecurityNode = storedJsonResult.path("ip_security");
            }
        }
        
        if (ipSecurityNode.isMissingNode() || !ipSecurityNode.isObject()) {
            fail("IPSecurity object not found in JSON. Available fields: " + 
                 storedJsonResult.fieldNames().toString());
        }
        
        System.out.println("✓ IPSecurity object found in JSON");
        
        // Extract VPN flag
        JsonNode vpnNode = ipSecurityNode.path("VPN");
        if (vpnNode.isMissingNode()) {
            vpnNode = ipSecurityNode.path("vpn");
        }
        
        if (vpnNode.isMissingNode()) {
            fail("VPN field not found in IPSecurity object. Available fields: " + 
                 ipSecurityNode.fieldNames().toString());
        }
        
        boolean jsonVpn = vpnNode.asBoolean();
        System.out.println("VPN in JSON: " + jsonVpn);
        
        // Assert that VPN is true
        assertTrue(jsonVpn, "VPN flag in IPSecurity should be true, but got: " + jsonVpn);
        
        System.out.println("✓ IPSecurity VPN check passed: VPN flag is true");
    }
    
    @Test
    @Order(19)
    public void testIpSecurityProxyCheck() {
        System.out.println("\n=== Testing IPSecurity Proxy Check ===");
        
        // Check if JSON was fetched from testAppInteraction
        if (storedJsonResult == null) {
            fail("JSON result not available. Please run testAppInteraction first to fetch the JSON data.");
        }
        
        // Extract IPSecurity object from JSON
        JsonNode ipSecurityNode = storedJsonResult.path("IPSecurity");
        if (ipSecurityNode.isMissingNode()) {
            // Try alternative field names
            ipSecurityNode = storedJsonResult.path("ipSecurity");
            if (ipSecurityNode.isMissingNode()) {
                ipSecurityNode = storedJsonResult.path("ip_security");
            }
        }
        
        if (ipSecurityNode.isMissingNode() || !ipSecurityNode.isObject()) {
            fail("IPSecurity object not found in JSON. Available fields: " + 
                 storedJsonResult.fieldNames().toString());
        }
        
        System.out.println("✓ IPSecurity object found in JSON");
        
        // Extract isProxy flag
        JsonNode isProxyNode = ipSecurityNode.path("isProxy");
        if (isProxyNode.isMissingNode()) {
            isProxyNode = ipSecurityNode.path("is_proxy");
        }
        
        if (isProxyNode.isMissingNode()) {
            fail("isProxy field not found in IPSecurity object. Available fields: " + 
                 ipSecurityNode.fieldNames().toString());
        }
        
        boolean jsonIsProxy = isProxyNode.asBoolean();
        System.out.println("isProxy in JSON: " + jsonIsProxy);
        
        // Assert that isProxy is true
        assertTrue(jsonIsProxy, "isProxy flag in IPSecurity should be true, but got: " + jsonIsProxy);
        
        System.out.println("✓ IPSecurity Proxy check passed: isProxy flag is true");
    }
    
    @Test
    @Order(20)
    public void testIpSecurityThreatLevelCheck() {
        System.out.println("\n=== Testing IPSecurity Threat Level Check ===");
        
        // Check if JSON was fetched from testAppInteraction
        if (storedJsonResult == null) {
            fail("JSON result not available. Please run testAppInteraction first to fetch the JSON data.");
        }
        
        // Extract IPSecurity object from JSON
        JsonNode ipSecurityNode = storedJsonResult.path("IPSecurity");
        if (ipSecurityNode.isMissingNode()) {
            // Try alternative field names
            ipSecurityNode = storedJsonResult.path("ipSecurity");
            if (ipSecurityNode.isMissingNode()) {
                ipSecurityNode = storedJsonResult.path("ip_security");
            }
        }
        
        if (ipSecurityNode.isMissingNode() || !ipSecurityNode.isObject()) {
            fail("IPSecurity object not found in JSON. Available fields: " + 
                 storedJsonResult.fieldNames().toString());
        }
        
        System.out.println("✓ IPSecurity object found in JSON");
        
        // Extract threatLevel
        JsonNode threatLevelNode = ipSecurityNode.path("threatLevel");
        if (threatLevelNode.isMissingNode()) {
            threatLevelNode = ipSecurityNode.path("threat_level");
        }
        
        if (threatLevelNode.isMissingNode()) {
            fail("threatLevel field not found in IPSecurity object. Available fields: " + 
                 ipSecurityNode.fieldNames().toString());
        }
        
        String jsonThreatLevel = threatLevelNode.asText();
        System.out.println("Threat Level in JSON: " + jsonThreatLevel);
        
        // Assert that threat level is either "LOW" or "MEDIUM"
        assertTrue("LOW".equalsIgnoreCase(jsonThreatLevel) || "MEDIUM".equalsIgnoreCase(jsonThreatLevel),
            "Threat level should be either 'LOW' or 'MEDIUM', but got: " + jsonThreatLevel);
        
        System.out.println("✓ IPSecurity threat level check passed: Threat level is " + jsonThreatLevel);
    }
    
    @Test
    @Order(21)
    public void testRiskCausesCheck() {
        System.out.println("\n=== Testing Risk Causes Check ===");
        
        // Check if JSON was fetched from testAppInteraction
        if (storedJsonResult == null) {
            fail("JSON result not available. Please run testAppInteraction first to fetch the JSON data.");
        }
        
        // Extract riskCauses array from JSON
        JsonNode riskCausesNode = storedJsonResult.path("riskCauses");
        if (riskCausesNode.isMissingNode()) {
            // Try alternative field names
            riskCausesNode = storedJsonResult.path("risk_causes");
            if (riskCausesNode.isMissingNode()) {
                riskCausesNode = storedJsonResult.path("riskCausesList");
            }
        }
        
        if (riskCausesNode.isMissingNode() || !riskCausesNode.isArray()) {
            fail("riskCauses array not found in JSON. Available fields: " + 
                 storedJsonResult.fieldNames().toString());
        }
        
        System.out.println("✓ riskCauses array found in JSON");
        
        // Convert array to list of strings for easier checking
        java.util.List<String> riskCausesList = new java.util.ArrayList<>();
        for (JsonNode cause : riskCausesNode) {
            if (cause.isTextual()) {
                riskCausesList.add(cause.asText());
            }
        }
        
        System.out.println("Risk Causes in JSON: " + riskCausesList);
        
        // Check for required risk causes
        String[] requiredCauses = {
            "IS_VPN",
            "IS_PROXY",
            "NOT_INSTALLED_FROM_GOOGLE_PLAY_STORE"
        };
        
        boolean allPresent = true;
        java.util.List<String> missingCauses = new java.util.ArrayList<>();
        
        for (String requiredCause : requiredCauses) {
            boolean found = riskCausesList.contains(requiredCause);
            if (found) {
                System.out.println("✓ Found required risk cause: " + requiredCause);
            } else {
                System.out.println("✗ Missing required risk cause: " + requiredCause);
                missingCauses.add(requiredCause);
                allPresent = false;
            }
        }
        
        // Assert that all required risk causes are present
        assertTrue(allPresent, 
            "All required risk causes should be present. Missing: " + missingCauses.toString() + 
            ". Found risk causes: " + riskCausesList.toString());
        
        System.out.println("✓ Risk causes check passed: All required causes (IS_VPN, IS_PROXY, NOT_INSTALLED_FROM_GOOGLE_PLAY_STORE) are present");
    }
    
    @Test
    @Order(22)
    public void testFingerprintComparisonAfterReinstall() {
        System.out.println("\n=== Testing Fingerprint Comparison After Reinstall ===");
        
        // Check if fingerprint was stored from previous testAppInteraction
        if (storedFingerprint == null || storedFingerprint.isEmpty()) {
            fail("Fingerprint not available from previous testAppInteraction. Please run testAppInteraction first.");
        }
        
        System.out.println("Previous fingerprint: " + storedFingerprint);
        
        // Step 1: Uninstall the app
        System.out.println("\n=== Step 1: Uninstalling App ===");
        boolean uninstalled = adbHelper.uninstallApp(APP_PACKAGE_NAME);
        if (!uninstalled) {
            System.err.println("⚠ Failed to uninstall app, but continuing...");
        } else {
            System.out.println("✓ App uninstalled successfully");
        }
        
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Step 2: Perform testAppInstallation steps
        System.out.println("\n=== Step 2: Performing App Installation (same as testAppInstallation) ===");
        
        // Step 2.1: Launch Turbo VPN before installation
        System.out.println("\n=== STEP 2.1: LAUNCHING TURBO VPN ===");
        
        if (adbHelper.isAppInstalled(VPN_PACKAGE)) {
            System.out.println("✓ Turbo VPN is installed");
            System.out.println("Launching Turbo VPN...");
            
            boolean launched = adbHelper.launchApp(VPN_PACKAGE, VPN_LAUNCH_ACTIVITY);
            if (!launched) {
                System.out.println("⚠ Launch with activity failed, trying without activity...");
                launched = adbHelper.launchApp(VPN_PACKAGE, null);
            }
            
            if (launched) {
                System.out.println("✓ Turbo VPN launch command sent");
                
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                
                if (adbHelper.isAppRunning(VPN_PACKAGE)) {
                    System.out.println("✓ Turbo VPN is running and should be visible on device");
                }
                
                try {
                    Thread.sleep(3000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                
                // Connect with Appium to interact with VPN UI
                System.out.println("\nConnecting with Appium to interact with VPN UI...");
                AndroidDriver vpnDriver = null;
                try {
                    vpnDriver = AppiumDriverManager.getAndroidDriverForInstalledApp(DEVICE_NAME, VPN_PACKAGE);
                    System.out.println("✓ Connected to Turbo VPN app");
                    
                    WebDriverWait vpnWait = new WebDriverWait(vpnDriver, Duration.ofSeconds(WAIT_TIMEOUT_SECONDS));
                    
                    System.out.println("\nStep 1: Clicking VPN Close Button...");
                    vpnWait.until(ExpectedConditions.elementToBeClickable(VPN_CLOSE_BUTTON)).click();
                    System.out.println("✓ Clicked VPN Close Button");
                    Thread.sleep(1000);
                    
                    System.out.println("\nStep 2: Clicking Connect VPN Button...");
                    vpnWait.until(ExpectedConditions.elementToBeClickable(VPN_CONNECT_BUTTON)).click();
                    System.out.println("✓ Clicked Connect VPN Button");
                    Thread.sleep(1000);
                    
                    System.out.println("\nStep 3: Clicking Connect VPN First Close Button...");
                    vpnWait.until(ExpectedConditions.elementToBeClickable(VPN_CONNECT_FIRST_CLOSE)).click();
                    System.out.println("✓ Clicked Connect VPN First Close Button");
                    
                    System.out.println("\n✓ All VPN UI interactions completed");
                    
                } catch (Exception e) {
                    System.err.println("⚠ Could not interact with VPN UI: " + e.getMessage());
                } finally {
                    if (vpnDriver != null) {
                        try {
                            vpnDriver.quit();
                            System.out.println("✓ Closed VPN Appium session");
                        } catch (Exception e) {
                            System.err.println("⚠ Error closing VPN session: " + e.getMessage());
                        }
                    }
                }
                
                System.out.println("\nWaiting 10 seconds before proceeding to APK installation...");
                try {
                    Thread.sleep(10000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                System.out.println("✓ Wait completed, proceeding with APK installation");
            }
        }
        
        // Step 2.2: Install the app
        System.out.println("\n=== STEP 2.2: Installing App ===");
        String packageName = APP_PACKAGE_NAME;
        
        boolean appInstalled = adbHelper.isAppInstalled(packageName);
        if (appInstalled) {
            System.out.println("✓ App already installed, reinstalling...");
            adbHelper.uninstallApp(packageName);
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        boolean installed = adbHelper.installApp(APP_PATH, false);
        if (!installed) {
            fail("✗ Installation failed");
        }
        System.out.println("✓ App installed successfully");
        
        System.out.println("\nLaunching app...");
        adbHelper.launchApp(packageName, null);
        
        System.out.println("\nConnecting with Appium...");
        AndroidDriver newDriver = null;
        try {
            newDriver = AppiumDriverManager.getAndroidDriverForInstalledApp(DEVICE_NAME, packageName);
            System.out.println("✓ Appium connected. Session: " + newDriver.getSessionId());
        } catch (Exception e) {
            System.out.println("⚠ Appium connection failed: " + e.getMessage());
            fail("Failed to connect with Appium: " + e.getMessage());
        }
        
        // Step 3: Perform testCheckAppStatus steps
        System.out.println("\n=== Step 3: Checking App Status (same as testCheckAppStatus) ===");
        if (adbHelper.isAppInstalled(APP_PACKAGE_NAME)) {
            System.out.println("✓ App is installed");
        } else {
            System.out.println("✗ App is NOT installed");
        }
        
        // Step 4: Perform testAppInteraction steps
        System.out.println("\n=== Step 4: Performing App Interaction (same as testAppInteraction) ===");
        
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        WebDriverWait wait = new WebDriverWait(newDriver, Duration.ofSeconds(WAIT_TIMEOUT_SECONDS));
        
        try {
            wait.until(ExpectedConditions.elementToBeClickable(DEVICE_ONLY_CTA)).click();
            wait.until(ExpectedConditions.elementToBeClickable(INPUT_BOX)).sendKeys(INPUT_BOX_VALUE);
            wait.until(ExpectedConditions.elementToBeClickable(SUBMIT_BUTTON)).click();
            System.out.println("✓ UI interaction successful");
            
            System.out.println("\nWaiting 5 seconds...");
            Thread.sleep(5000);
            
            System.out.println("\nFetching text from result TextView...");
            try {
                var size = newDriver.manage().window().getSize();
                int startX = size.width / 2;
                int startY = (int) (size.height * 0.7);
                int endY = (int) (size.height * 0.3);
                
                newDriver.executeScript("mobile: swipe", 
                    java.util.Map.of(
                        "startX", startX,
                        "startY", startY,
                        "endX", startX,
                        "endY", endY,
                        "duration", 800
                    ));
                Thread.sleep(1500);
            } catch (Exception e) {
                System.out.println("⚠ Could not scroll: " + e.getMessage());
            }
            
            wait.until(ExpectedConditions.visibilityOfElementLocated(RESULT_TEXT_VIEW));
            var textViewElement = newDriver.findElement(RESULT_TEXT_VIEW);
            
            String resultText = null;
            try {
                resultText = textViewElement.getText();
            } catch (Exception e) {
                resultText = textViewElement.getAttribute("text");
            }
            if (resultText == null || resultText.isEmpty()) {
                resultText = textViewElement.getAttribute("content-desc");
            }
            if (resultText == null || resultText.isEmpty()) {
                resultText = textViewElement.getAttribute("name");
            }
            
            if (resultText == null || resultText.isEmpty()) {
                fail("Could not fetch text from TextView");
            }
            
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode newJsonResult = null;
            try {
                newJsonResult = objectMapper.readTree(resultText);
                System.out.println("✓ Text is valid JSON format");
            } catch (Exception e) {
                fail("Could not parse JSON from TextView: " + e.getMessage());
            }
            
            // Step 5: Extract and compare fingerprint
            System.out.println("\n=== Step 5: Comparing Fingerprint ===");
            JsonNode newFingerprintNode = newJsonResult.path("fingerprint");
            if (newFingerprintNode.isMissingNode()) {
                newFingerprintNode = newJsonResult.path("fingerPrint");
            }
            
            if (newFingerprintNode.isMissingNode()) {
                fail("Fingerprint field not found in new JSON response. Available fields: " + 
                     newJsonResult.fieldNames().toString());
            }
            
            String newFingerprint = newFingerprintNode.asText();
            System.out.println("New fingerprint: " + newFingerprint);
            System.out.println("Previous fingerprint: " + storedFingerprint);
            
            assertEquals(storedFingerprint, newFingerprint, 
                "Fingerprint should be the same after reinstall. Previous: " + storedFingerprint + 
                ", New: " + newFingerprint);
            
            System.out.println("✓ Fingerprint comparison passed: Fingerprint is same as previous instance");
            
        } catch (Exception e) {
            System.err.println("✗ Error during interaction: " + e.getMessage());
            e.printStackTrace();
            fail("Error during interaction: " + e.getMessage());
        } finally {
            if (newDriver != null) {
                try {
                    newDriver.quit();
                } catch (Exception e) {
                    System.err.println("⚠ Error closing driver: " + e.getMessage());
                }
            }
        }
    }
    
    @Test
    @Order(1)
    public void testLaunchVpnWithMonkey() {
        System.out.println("\n=== Testing VPN Launch with Monkey Command ===");
        
        // Check if VPN package is installed
        if (!adbHelper.isAppInstalled(VPN_PACKAGE_MONKEY)) {
            System.out.println("⚠ VPN package (" + VPN_PACKAGE_MONKEY + ") is not installed on device");
            System.out.println("  Skipping test - please install the VPN app first");
            return;
        }
        
        System.out.println("✓ VPN package is installed: " + VPN_PACKAGE_MONKEY);
        System.out.println("Launching VPN app using monkey command...");
        
        // Launch app using monkey command
        boolean launched = adbHelper.launchAppWithMonkey(VPN_PACKAGE_MONKEY);
        
        if (!launched) {
            System.err.println("✗ Failed to launch VPN app using monkey command");
            fail("VPN app launch failed using monkey command");
        }
        
        System.out.println("✓ VPN app launched successfully using monkey command");
        
        // Wait for app to appear
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Connect Appium to VPN app to interact with UI
        AndroidDriver vpnDriver = null;
        try {
            vpnDriver = AppiumDriverManager.getAndroidDriverForInstalledApp(DEVICE_NAME, VPN_PACKAGE_MONKEY);
            System.out.println("✓ Appium connected to VPN app. Session: " + vpnDriver.getSessionId());
            
            WebDriverWait vpnWait = new WebDriverWait(vpnDriver, Duration.ofSeconds(WAIT_TIMEOUT_SECONDS));
            
            // Wait for and click connect button
            System.out.println("Waiting for connect button and clicking it...");
            try {
                vpnWait.until(ExpectedConditions.elementToBeClickable(VPN_CONNECT_BUTTON_MONKEY)).click();
                System.out.println("✓ Clicked VPN connect button");
                
                // Wait 10 seconds for VPN to connect
                System.out.println("Waiting 10 seconds for VPN to connect...");
                Thread.sleep(10000);
                
            } catch (TimeoutException e) {
                System.err.println("⚠ Timeout waiting for connect button: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("⚠ Error clicking connect button: " + e.getMessage());
            }
            
        } catch (Exception e) {
            System.out.println("⚠ Could not connect Appium to VPN app: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Close VPN driver session
            if (vpnDriver != null) {
                try {
                    vpnDriver.quit();
                    System.out.println("✓ VPN Appium session closed.");
                } catch (Exception e) {
                    System.err.println("⚠ Error closing VPN driver: " + e.getMessage());
                }
            }
            // Ensure driver variable is null for next test
            driver = null;
        }
        
        // Put VPN app in background by launching home screen or another app
        System.out.println("Putting VPN app in background...");
        try {
            // Launch home screen to put VPN in background
            Process process = Runtime.getRuntime().exec(
                new String[]{"adb", "-s", DEVICE_NAME, "shell", "input", "keyevent", "KEYCODE_HOME"}
            );
            process.waitFor();
            System.out.println("✓ VPN app moved to background");
            
            // Small wait to ensure background transition
            Thread.sleep(1000);
        } catch (Exception e) {
            System.err.println("⚠ Error putting VPN app in background: " + e.getMessage());
        }
        
        System.out.println("✓ VPN launch with monkey command test completed");
        System.out.println("  Next tests (testAppInstallation, testCheckAppStatus, testAppInteraction) will execute...");
        
        // Ensure no driver reference remains
        driver = null;
        
        // Small delay to ensure cleanup is complete
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @AfterEach
    public void tearDown() {
        System.out.println("\nTearing down test...");
        try {
            if (driver != null) {
                AppiumDriverManager.quitDriver();
                System.out.println("Appium session closed");
            }
        } catch (Exception e) {
            System.err.println("⚠ Error in tearDown: " + e.getMessage());
        } finally {
            // Always ensure driver is null
            driver = null;
        }
    }
}
