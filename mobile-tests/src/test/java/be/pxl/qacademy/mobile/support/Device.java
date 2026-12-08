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

    /** Zoek-/Enter-actie van het toetsenbord (IME-actie, zoals een gebruiker op de toets tikt). */
    public static void pressEnter() {
        DriverManager.driver().executeScript("mobile: performEditorAction", Map.of("action", "search"));
    }

    /**
     * Sluit een systeemdialoog "... isn't responding" (ANR) of "... keeps stopping" als die openstaat.
     * Op een trage CI-emulator kan bv. de Pixel Launcher net na het opstarten zo'n dialoog tonen;
     * die ligt dan over de app en blokkeert elk scenario. De app onder test zelf is hier niet de
     * oorzaak: blijft een dialoog over onze app hangen, dan faalt het scenario wel gewoon.
     */
    public static void dismissSystemDialogs() {
        AndroidDriver driver = DriverManager.driver();
        for (int i = 0; i < 3; i++) {
            java.util.List<org.openqa.selenium.WebElement> buttons;
            try {
                buttons = driver.findElements(org.openqa.selenium.By.id("android:id/aerr_close"));
            } catch (org.openqa.selenium.WebDriverException e) {
                // UI-boom onbereikbaar (hangend venster): naar het startscherm en opnieuw kijken
                System.out.println("[device] UI-boom onbereikbaar, HOME: " + e.getMessage().lines().findFirst().orElse(""));
                driver.pressKey(new io.appium.java_client.android.nativekey.KeyEvent(
                        io.appium.java_client.android.nativekey.AndroidKey.HOME));
                continue;
            }
            if (buttons.isEmpty()) {
                return;
            }
            try {
                System.out.println("[device] systeemdialoog gesloten: " + driver.findElements(
                        org.openqa.selenium.By.id("android:id/alertTitle")).stream().map(e -> e.getText()).toList());
                buttons.get(0).click();
            } catch (org.openqa.selenium.StaleElementReferenceException e) {
                // De dialoog verdween zelf tussen zoeken en klikken (de launcher reageert weer): opnieuw kijken
                System.out.println("[device] systeemdialoog was al weg");
            }
        }
    }

    public static void hideKeyboard() {
        AndroidDriver driver = DriverManager.driver();
        if (driver.isKeyboardShown()) {
            driver.hideKeyboard();
        }
    }
}
