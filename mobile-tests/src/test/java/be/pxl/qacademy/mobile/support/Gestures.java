package be.pxl.qacademy.mobile.support;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;

import java.util.Map;

/**
 * Gebaren via de UiAutomator2-extensies ({@code mobile: scrollGesture}, {@code mobile: swipeGesture}).
 * Compose-lijsten ondersteunen geen UiScrollable, daarom scrollen we stap per stap tot het element
 * er is.
 */
public final class Gestures {

    private static final int MAX_SCROLLS = 25;

    private Gestures() {
    }

    /**
     * Scrolt naar beneden in {@code container} tot {@code target} zichtbaar is.
     *
     * @return het gevonden element
     */
    public static WebElement scrollTo(By container, By target) {
        AndroidDriver driver = DriverManager.driver();
        for (int i = 0; i <= MAX_SCROLLS; i++) {
            for (WebElement candidate : driver.findElements(target)) {
                if (candidate.isDisplayed() && fullyOnScreen(candidate)) {
                    return candidate;
                }
            }
            // De terugkeerwaarde van scrollGesture is bij Compose-lijsten niet betrouwbaar:
            // we stoppen pas als de inhoud na een beweging niet meer verandert.
            String before = driver.getPageSource();
            scrollOnce(container, "down", 0.6);
            if (driver.getPageSource().equals(before) && driver.findElements(target).isEmpty()) {
                break;
            }
        }
        throw new AssertionError("Element niet gevonden na scrollen: " + target);
    }

    /** Eén scrollbeweging; geeft false als de lijst niet verder kan. */
    public static boolean scrollOnce(By container, String direction, double percent) {
        Rectangle r = Waits.visible(container).getRect();
        Object canScroll = DriverManager.driver().executeScript("mobile: scrollGesture", Map.of(
                "left", r.x + r.width / 10, "top", r.y + r.height / 10,
                "width", r.width * 8 / 10, "height", r.height * 8 / 10,
                "direction", direction, "percent", percent));
        return Boolean.TRUE.equals(canScroll);
    }

    /**
     * Scrolt naar boven tot de inhoud niet meer verandert. De terugkeerwaarde van scrollGesture is
     * bij Compose-lijsten niet betrouwbaar (soms false terwijl er nog inhoud boven staat), daarom
     * vergelijken we de page source voor en na elke beweging.
     */
    public static void scrollToTop(By container) {
        AndroidDriver driver = DriverManager.driver();
        String before = driver.getPageSource();
        for (int i = 0; i < MAX_SCROLLS; i++) {
            scrollOnce(container, "up", 1.0);
            String after = driver.getPageSource();
            if (after.equals(before)) {
                return;
            }
            before = after;
        }
    }

    /** Pull-to-refresh: vanaf de bovenkant van de lijst naar beneden slepen. */
    public static void pullToRefresh(By container) {
        scrollToTop(container);
        Rectangle r = Waits.visible(container).getRect();
        DriverManager.driver().executeScript("mobile: swipeGesture", Map.of(
                "left", r.x + r.width / 4, "top", r.y + 20,
                "width", r.width / 2, "height", Math.min(r.height - 40, 900),
                "direction", "down", "percent", 0.9, "speed", 1500));
    }

    private static boolean fullyOnScreen(WebElement element) {
        Rectangle e = element.getRect();
        Dimension screen = DriverManager.driver().manage().window().getSize();
        return e.y >= 0 && e.y + e.height <= screen.height && e.height > 0;
    }
}
