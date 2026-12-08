package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Gestures;
import be.pxl.qacademy.mobile.support.Waits;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

import static be.pxl.qacademy.mobile.support.Waits.id;

/** My courses van de student: inschrijvingen met status, Pay, Cancel en pull-to-refresh. */
public class MyCoursesScreen extends BaseScreen {

    private static final By LIST = id("subscriptions-list");
    private static final By EMPTY = Waits.text("You have no subscriptions yet.");
    private static final By CANCEL_DIALOG = id("cancel-dialog");
    private static final By CANCEL_CONFIRM = id("cancel-dialog-confirm");
    private static final By CANCEL_DISMISS = id("cancel-dialog-dismiss");

    private static By item(String slug) {
        return id("subscription-item-" + slug);
    }

    private static By title(String slug) {
        return id("subscription-title-" + slug);
    }

    private static By status(String slug) {
        return id("subscription-status-" + slug);
    }

    private static By open(String slug) {
        return id("subscription-open-" + slug);
    }

    private static By pay(String slug) {
        return id("subscription-pay-" + slug);
    }

    private static By cancel(String slug) {
        return id("subscription-cancel-" + slug);
    }

    public MyCoursesScreen waitUntilLoaded() {
        Waits.until("My courses geladen (lijst of lege toestand)",
                () -> Waits.isPresent(LIST) || Waits.isPresent(EMPTY));
        return this;
    }

    public boolean isEmptyStateShown() {
        return Waits.isPresent(EMPTY);
    }

    /** Scrolt tot de inschrijving zichtbaar is. */
    public WebElement scrollToSubscription(String slug) {
        return Gestures.scrollTo(LIST, title(slug));
    }

    public boolean hasSubscription(String slug) {
        try {
            scrollToSubscription(slug);
            return true;
        } catch (AssertionError e) {
            return false;
        }
    }

    public String statusOf(String slug) {
        Gestures.scrollTo(LIST, status(slug));
        return Waits.textOf(status(slug));
    }

    /** Wacht tot de status (eventueel na verversen) de verwachte waarde heeft. */
    public void waitForStatus(String slug, String expected) {
        Waits.expect("status van " + slug + " wordt '" + expected + "'", () -> {
            List<WebElement> found = Waits.all(status(slug));
            return !found.isEmpty() && expected.equals(found.get(0).getText());
        });
    }

    /** Tekst onder de titel, bv. "€20.00  -  17 Dec 2026, 14:00". */
    public String priceAndDateOf(String slug) {
        WebElement row = Gestures.scrollTo(LIST, item(slug));
        for (WebElement text : row.findElements(By.className("android.widget.TextView"))) {
            String value = text.getText();
            if (value.contains(" - ")) {
                return value;
            }
        }
        throw new AssertionError("Geen prijs/datum gevonden voor " + slug);
    }

    public void openDetails(String slug) {
        Gestures.scrollTo(LIST, open(slug)).click();
    }

    public boolean payButtonShown(String slug) {
        scrollToSubscription(slug);
        return Waits.isPresent(pay(slug));
    }

    public void tapPay(String slug) {
        Gestures.scrollTo(LIST, pay(slug)).click();
    }

    public boolean cancelButtonShown(String slug) {
        scrollToSubscription(slug);
        return Waits.isPresent(cancel(slug));
    }

    public void tapCancel(String slug) {
        Gestures.scrollTo(LIST, cancel(slug)).click();
        Waits.visible(CANCEL_DIALOG);
    }

    public void confirmCancel() {
        Waits.click(CANCEL_CONFIRM);
        Waits.gone(CANCEL_DIALOG);
    }

    public void keep() {
        Waits.click(CANCEL_DISMISS);
        Waits.gone(CANCEL_DIALOG);
    }

    public boolean cancelDialogShown() {
        return Waits.isPresent(CANCEL_DIALOG);
    }

    /** Pull-to-refresh (gebaar) op de lijst. */
    public void pullToRefresh() {
        Gestures.pullToRefresh(LIST);
    }
}
