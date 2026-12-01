package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Waits;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

import static be.pxl.qacademy.mobile.support.Waits.id;

/** Detail van een cursus (gast, student, instructor). */
public class CourseDetailScreen extends BaseScreen {

    private static final By TITLE = id("detail-title");
    private static final By PRICE = id("detail-price");
    private static final By DATES = id("detail-dates");
    private static final By LOCATION = id("detail-location");
    private static final By CAPACITY = id("detail-capacity");
    private static final By MIN_AGE = id("detail-min-age");
    private static final By DESCRIPTION = id("detail-description");
    private static final By MODULES = By.xpath("//*[starts-with(@resource-id,'module-item-')]");
    private static final By LOGIN_TO_SUBSCRIBE = id("detail-login-to-subscribe");
    private static final By ERROR = id("detail-error");
    private static final By ERROR_RETRY = id("detail-error-retry");

    public CourseDetailScreen waitUntilLoaded() {
        Waits.until("Cursusdetail of foutmelding geladen", () -> Waits.isPresent(TITLE) || Waits.isPresent(ERROR));
        return this;
    }

    public CourseDetailScreen waitForCourse() {
        Waits.visible(TITLE);
        return this;
    }

    public String courseTitle() {
        return Waits.textOf(TITLE);
    }

    public String price() {
        return Waits.textOf(PRICE);
    }

    public String dates() {
        return Waits.textOf(DATES);
    }

    public String location() {
        return Waits.textOf(LOCATION);
    }

    public String capacity() {
        return Waits.textOf(CAPACITY);
    }

    public boolean minAgeShown() {
        return Waits.isPresent(MIN_AGE);
    }

    public String minAge() {
        return Waits.textOf(MIN_AGE);
    }

    public String description() {
        return Waits.textOf(DESCRIPTION);
    }

    /** Teksten van de modules, bv. "1. Intro". */
    public List<String> modules() {
        List<String> modules = new ArrayList<>();
        for (WebElement e : Waits.all(MODULES)) {
            modules.add(e.getText());
        }
        return modules;
    }

    public boolean loginToSubscribeShown() {
        return Waits.isPresent(LOGIN_TO_SUBSCRIBE);
    }

    public void tapLoginToSubscribe() {
        Waits.click(LOGIN_TO_SUBSCRIBE);
    }

    public boolean errorShown() {
        return Waits.isPresent(ERROR);
    }

    public String errorMessage() {
        return Waits.textOf(ERROR);
    }

    public void retry() {
        Waits.click(ERROR_RETRY);
    }

    public boolean retryShown() {
        return Waits.isPresent(ERROR_RETRY);
    }
}
