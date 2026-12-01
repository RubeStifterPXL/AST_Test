package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Waits;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static be.pxl.qacademy.mobile.support.Waits.id;

/** Navigatiebalk onderaan. Student: Catalog, My courses, Progress, Profile. Instructor: My courses, Profile. */
public class NavBar {

    private static final By ANY_TAB = By.xpath("//*[starts-with(@resource-id,'nav-')]");

    public static final String CATALOG = "nav-catalog";
    public static final String SUBSCRIPTIONS = "nav-subscriptions";
    public static final String PROGRESS = "nav-progress";
    public static final String PROFILE = "nav-profile";
    public static final String INSTRUCTOR_COURSES = "nav-instructor-courses";

    private static final By TOPBAR_BACK = id("topbar-back");

    public void waitUntilShown() {
        Waits.visible(id(PROFILE));
    }

    /**
     * Opent een tab. Staan we op een onderliggend scherm zonder navigatiebalk (bv. het detail van
     * een cursus), dan gaan we eerst terug met de terugknop in de titelbalk.
     */
    public void open(String tabId) {
        for (int i = 0; i < 3 && !Waits.appears(id(tabId), Duration.ofSeconds(2)) && Waits.isPresent(TOPBAR_BACK); i++) {
            Waits.click(TOPBAR_BACK);
        }
        Waits.click(id(tabId));
    }

    public void openCatalog() {
        open(CATALOG);
    }

    public void openMyCourses() {
        open(SUBSCRIPTIONS);
    }

    public void openProgress() {
        open(PROGRESS);
    }

    public void openProfile() {
        open(PROFILE);
    }

    public void openInstructorCourses() {
        open(INSTRUCTOR_COURSES);
    }

    /** Zichtbare labels van de tabs, in volgorde (bv. [Catalog, My courses, Progress, Profile]). */
    public List<String> tabLabels() {
        waitUntilShown();
        List<String> labels = new ArrayList<>();
        for (WebElement tab : Waits.all(ANY_TAB)) {
            List<WebElement> texts = tab.findElements(By.className("android.widget.TextView"));
            labels.add(texts.isEmpty() ? tab.getText() : texts.get(0).getText());
        }
        return labels;
    }

    public boolean isShown() {
        return Waits.isPresent(id(PROFILE));
    }
}
