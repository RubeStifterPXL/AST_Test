package be.pxl.qacademy.mobile.support;

import be.pxl.qacademy.mobile.config.Config;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;

/**
 * Driver-fixture: één Appium-sessie per JVM (een sessie starten kost tientallen seconden), maar
 * elke scenario start vanuit een bekende toestand: {@link #resetApp()} stopt de app, wist haar
 * gegevens (uitgelogd, geen cache, geen gedownloade bestanden, geen toestemmingen) en start ze
 * opnieuw op het loginscherm.
 */
public final class DriverManager {

    private static AndroidDriver driver;
    private static boolean shutdownHookAdded;

    private DriverManager() {
    }

    public static synchronized AndroidDriver driver() {
        if (driver == null) {
            driver = create();
            if (!shutdownHookAdded) {
                Runtime.getRuntime().addShutdownHook(new Thread(DriverManager::quit));
                shutdownHookAdded = true;
            }
        }
        return driver;
    }

    private static AndroidDriver create() {
        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName("Android")
                .setAutomationName("UiAutomator2")
                .setAppPackage(Config.appPackage())
                .setAppActivity(Config.appActivity())
                .setNewCommandTimeout(Duration.ofMinutes(5))
                .setAdbExecTimeout(Duration.ofSeconds(60))
                .setUiautomator2ServerLaunchTimeout(Duration.ofSeconds(120))
                .setAutoGrantPermissions(false)
                .setNoReset(true);
        // Compose-app: de test-id's zijn geen "pakket:id/naam" maar gewoon "naam" (zie opdracht).
        options.amend("appium:disableIdLocatorAutocompletion", true);
        String apk = Config.apkPath();
        if (!apk.isBlank() && Files.isRegularFile(Path.of(apk))) {
            options.setApp(Path.of(apk).toAbsolutePath().toString());
        }
        if (!Config.deviceUdid().isBlank()) {
            options.setUdid(Config.deviceUdid());
        }
        try {
            AndroidDriver created = new AndroidDriver(URI.create(Config.appiumUrl()).toURL(), options);
            created.manage().timeouts().implicitlyWait(Duration.ZERO);
            // Compose-animaties (laders) houden de UI-thread bezig: niet wachten op "idle".
            created.setSetting(io.appium.java_client.Setting.WAIT_FOR_IDLE_TIMEOUT, 100);
            return created;
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Ongeldige APPIUM_URL: " + Config.appiumUrl(), e);
        }
    }

    /** Bekende begintoestand: app gestopt, gegevens gewist, opnieuw gestart. */
    public static void resetApp() {
        AndroidDriver d = driver();
        d.terminateApp(Config.appPackage());
        d.executeScript("mobile: clearApp", Map.of("appId", Config.appPackage()));
        d.activateApp(Config.appPackage());
    }

    /**
     * Nieuwe Appium-sessie: herstart ook de UiAutomator2-server op het toestel. Herstelt een
     * emulator waarvan de UI-boom onbereikbaar is geworden ("Timed out ... waiting for the root
     * AccessibilityNodeInfo"), zie {@link Hooks#knownStartState()}.
     */
    public static synchronized void restartSession() {
        quit();
        driver();
    }

    public static synchronized void quit() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (RuntimeException ignored) {
                // sessie was al weg
            }
            driver = null;
        }
    }
}
