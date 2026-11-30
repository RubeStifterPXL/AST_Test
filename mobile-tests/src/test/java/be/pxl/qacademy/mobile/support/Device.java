package be.pxl.qacademy.mobile.support;

import be.pxl.qacademy.mobile.config.Config;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.ScreenOrientation;

import java.util.Map;

/**
 * Toestelacties: netwerk, rotatie, deep links en bestanden. Het netwerk wordt na elk scenario
 * altijd terug aangezet (zie {@link Hooks}), ook als het scenario faalt.
 */
public final class Device {

    private Device() {
    }

    /** Wifi én mobiele data uit; anders blijft de emulator online (zie opdracht). */
    public static void goOffline() {
        setConnectivity(false);
    }

    public static void goOnline() {
        setConnectivity(true);
    }

    private static void setConnectivity(boolean on) {
        DriverManager.driver().executeScript("mobile: setConnectivity", Map.of("wifi", on, "data", on));
    }

    public static void rotate(ScreenOrientation orientation) {
        AndroidDriver driver = DriverManager.driver();
        if (driver.getOrientation() != orientation) {
            driver.rotate(orientation);
        }
    }

    public static void openDeepLink(String url) {
        DriverManager.driver().executeScript("mobile: deepLink", Map.of("url", url, "package", Config.appPackage()));
    }

    /** Leest een bestand van het toestel (bv. een gedownload certificaat). */
    public static byte[] pullFile(String devicePath) {
        return DriverManager.driver().pullFile(devicePath);
    }

    public static String shell(String command, String... args) {
        Object out = DriverManager.driver().executeScript("mobile: shell", Map.of("command", command, "args", java.util.List.of(args)));
        return out == null ? "" : out.toString();
    }

    /** Enter/zoektoets van het toetsenbord. */
    public static void pressEnter() {
        DriverManager.driver().pressKey(new io.appium.java_client.android.nativekey.KeyEvent(
                io.appium.java_client.android.nativekey.AndroidKey.ENTER));
    }

    public static void hideKeyboard() {
        AndroidDriver driver = DriverManager.driver();
        if (driver.isKeyboardShown()) {
            driver.hideKeyboard();
        }
    }
}
