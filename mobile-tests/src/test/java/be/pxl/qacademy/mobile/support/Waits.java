package be.pxl.qacademy.mobile.support;

import be.pxl.qacademy.mobile.config.Config;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.FluentWait;

import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;

/**
 * Expliciete waits (nooit Thread.sleep). Alle wachttijden komen uit TIMEOUT_SECONDS.
 * Locators zijn de test-id's van de app ({@link #id(String)}) of een exacte tekst ({@link #text(String)}).
 */
public final class Waits {

    private Waits() {
    }

    public static By id(String testId) {
        return AppiumBy.id(testId);
    }

    /** Element met exact deze tekst (Compose zet de tekst van een knop in een kind-TextView). */
    public static By text(String exactText) {
        return AppiumBy.androidUIAutomator("new UiSelector().text(\"" + exactText.replace("\"", "\\\"") + "\")");
    }

    public static By textContains(String part) {
        return AppiumBy.androidUIAutomator("new UiSelector().textContains(\"" + part.replace("\"", "\\\"") + "\")");
    }

    public static FluentWait<AndroidDriver> waiting() {
        return waiting(Config.timeout());
    }

    public static FluentWait<AndroidDriver> waiting(Duration timeout) {
        return new FluentWait<>(DriverManager.driver())
                .withTimeout(timeout)
                .pollingEvery(Duration.ofMillis(250))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                // UiAutomator2 meldt soms tijdelijk geen toegang tot de UI-boom (app start of animeert)
                .ignoring(org.openqa.selenium.WebDriverException.class);
    }

    public static WebElement visible(By locator) {
        return visible(locator, Config.timeout());
    }

    public static WebElement visible(By locator, Duration timeout) {
        return waiting(timeout)
                .withMessage(() -> "Element niet zichtbaar binnen " + timeout.toSeconds() + " s: " + locator)
                .until(d -> {
                    WebElement e = d.findElement(locator);
                    return e.isDisplayed() ? e : null;
                });
    }

    public static boolean isPresent(By locator) {
        return !DriverManager.driver().findElements(locator).isEmpty();
    }

    public static boolean appears(By locator, Duration timeout) {
        try {
            visible(locator, timeout);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public static void gone(By locator) {
        waiting().withMessage(() -> "Element verdwijnt niet: " + locator)
                .until(d -> d.findElements(locator).isEmpty());
    }

    public static String textOf(By locator) {
        return visible(locator).getText();
    }

    /**
     * Controle: wacht tot een element exact deze tekst heeft (handig na een herlaadactie).
     * Lukt dat niet, dan is dat een gefaalde verwachting ({@link AssertionError}), zie {@link #expect}.
     */
    public static void textEquals(By locator, String expected) {
        expect("Tekst van " + locator + " werd niet '" + expected + "'",
                () -> expected.equals(DriverManager.driver().findElement(locator).getText()));
    }

    /**
     * Controle in een Dan-stap: wacht tot de voorwaarde waar is. Een time-out is hier geen
     * omgevingsfout maar een gefaalde verwachting, dus {@link AssertionError} (Allure: "failed")
     * in plaats van Seleniums TimeoutException ("broken"). Alleen zo koppelt
     * .github/scripts/allure_bugs.py een rood scenario met @issue=MOB-BUG-xx aan zijn bugrapport.
     */
    public static void expect(String description, Supplier<Boolean> condition) {
        try {
            until(description, condition);
        } catch (TimeoutException e) {
            throw new AssertionError(e.getMessage().lines().findFirst().orElse(description), e);
        }
    }

    public static <T> T until(String description, Supplier<T> condition) {
        return waiting().withMessage(() -> description)
                .until((ExpectedCondition<T>) d -> {
                    T value = condition.get();
                    return value instanceof Boolean b && !b ? null : value;
                });
    }

    public static List<WebElement> all(By locator) {
        return DriverManager.driver().findElements(locator);
    }

    public static void click(By locator) {
        visible(locator).click();
    }

    public static void type(By locator, String value) {
        WebElement field = visible(locator);
        field.clear();
        if (value != null && !value.isEmpty()) {
            field.sendKeys(value);
        }
    }
}
