package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Waits;
import org.openqa.selenium.By;

import static be.pxl.qacademy.mobile.support.Waits.id;

/**
 * Basis voor alle Page Objects (schermen). Steps kennen geen locators: enkel de schermen.
 * Elementen die op elk scherm staan (titelbalk, offline-balk, terugknop) staan hier.
 */
public abstract class BaseScreen {

    protected static final By TOPBAR_TITLE = id("topbar-title");
    protected static final By TOPBAR_BACK = id("topbar-back");
    protected static final By OFFLINE_BANNER = id("offline-banner");

    public String title() {
        return Waits.textOf(TOPBAR_TITLE);
    }

    public void waitForTitle(String expected) {
        Waits.textEquals(TOPBAR_TITLE, expected);
    }

    public void back() {
        Waits.click(TOPBAR_BACK);
    }

    public boolean offlineBannerShown() {
        return Waits.isPresent(OFFLINE_BANNER);
    }

    public String offlineBannerText() {
        return Waits.textOf(OFFLINE_BANNER);
    }

    public void waitUntilOnlineBannerGone() {
        Waits.gone(OFFLINE_BANNER);
    }

    public boolean isTextShown(String exactText) {
        return Waits.isPresent(Waits.text(exactText));
    }

    public void waitForText(String exactText) {
        Waits.visible(Waits.text(exactText));
    }
}
