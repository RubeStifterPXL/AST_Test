package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Gestures;
import be.pxl.qacademy.mobile.support.Waits;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static be.pxl.qacademy.mobile.support.Waits.id;

/** My courses van de instructor: enkel toegewezen cursussen, met aantal. */
public class InstructorCoursesScreen extends BaseScreen {

    private static final By LIST = id("instructor-courses-list");
    private static final By COUNT = id("instructor-courses-count");
    private static final By EMPTY = Waits.text("You are not assigned to any course.");
    private static final By COURSE_TITLES = By.xpath("//*[starts-with(@resource-id,'instructor-course-title-')]");

    public InstructorCoursesScreen waitUntilLoaded() {
        Waits.until("instructor-cursussen geladen (lijst of lege toestand)",
                () -> Waits.isPresent(COUNT) || Waits.isPresent(EMPTY));
        return this;
    }

    public boolean isEmptyStateShown() {
        return Waits.isPresent(EMPTY);
    }

    /** "2 courses". */
    public String countText() {
        return Waits.textOf(COUNT);
    }

    /** Alle cursussen in de lijst (scrollend verzameld), als slugs. */
    public List<String> allSlugs() {
        Set<String> slugs = new LinkedHashSet<>();
        for (int guard = 0; guard < 40; guard++) {
            for (WebElement title : Waits.all(COURSE_TITLES)) {
                slugs.add(title.getAttribute("resource-id").substring("instructor-course-title-".length()));
            }
            if (!Gestures.scrollOnce(LIST, "down", 0.6)) {
                break;
            }
        }
        for (WebElement title : Waits.all(COURSE_TITLES)) {
            slugs.add(title.getAttribute("resource-id").substring("instructor-course-title-".length()));
        }
        return List.copyOf(slugs);
    }

    public String statusOf(String slug) {
        return Gestures.scrollTo(LIST, id("instructor-course-status-" + slug)).getText();
    }

    public void manage(String slug) {
        Gestures.scrollTo(LIST, id("instructor-course-open-" + slug)).click();
    }
}
