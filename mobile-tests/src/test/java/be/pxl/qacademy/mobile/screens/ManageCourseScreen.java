package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Device;
import be.pxl.qacademy.mobile.support.DriverManager;
import be.pxl.qacademy.mobile.support.Gestures;
import be.pxl.qacademy.mobile.support.Waits;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static be.pxl.qacademy.mobile.support.Waits.id;

/**
 * "Manage course" van de instructor: tabs Roster, Attendance en Results.
 * <p>
 * Een rij hoort bij een student via zijn naam. De bedieningselementen van een rij (Present,
 * scoreveld, Passed, Save result) zoeken we onder die naam en boven de naam van de volgende
 * student, zodat de schermen niet afhangen van interne id's van een rij.
 */
public class ManageCourseScreen extends BaseScreen {

    private static final By TAB_ROSTER = id("manage-tab-roster");
    private static final By TAB_ATTENDANCE = id("manage-tab-attendance");
    private static final By TAB_RESULTS = id("manage-tab-results");
    private static final By ROSTER_EMPTY = id("roster-empty");
    private static final By ATTENDANCE_EMPTY = id("attendance-mark-empty");
    private static final By RESULTS_EMPTY = id("results-mark-empty");
    private static final By ATTENDANCE_SAVE = id("attendance-save");
    private static final By SCROLLABLE = By.xpath("//*[@scrollable='true']");
    private static final By TEXTS = By.className("android.widget.TextView");
    private static final By EDITS = By.className("android.widget.EditText");
    private static final Set<String> STATUSES = Set.of("Confirmed", "Payment pending", "On waitlist", "Cancelled");

    public ManageCourseScreen waitUntilShown() {
        Waits.visible(TAB_ROSTER);
        return this;
    }

    public ManageCourseScreen openRoster() {
        Waits.click(TAB_ROSTER);
        return this;
    }

    public ManageCourseScreen openAttendance() {
        Waits.click(TAB_ATTENDANCE);
        return this;
    }

    public ManageCourseScreen openResults() {
        Waits.click(TAB_RESULTS);
        return this;
    }

    public boolean rosterEmpty() {
        return Waits.isPresent(ROSTER_EMPTY);
    }

    public boolean attendanceEmpty() {
        return Waits.isPresent(ATTENDANCE_EMPTY);
    }

    public boolean resultsEmpty() {
        return Waits.isPresent(RESULTS_EMPTY);
    }

    // ---------- roster ----------

    public void waitForStudent(String displayName) {
        Waits.until("student '" + displayName + "' zichtbaar", () -> findName(displayName).isPresent());
    }

    /** Status naast de naam van de student in de roster (bv. "Confirmed"). */
    public String rosterStatusOf(String displayName) {
        WebElement name = scrollToName(displayName);
        return closestBelow(name, Waits.all(TEXTS), 260,
                e -> STATUSES.stream().anyMatch(s -> e.getText().contains(s)))
                .map(WebElement::getText)
                .orElseThrow(() -> new AssertionError("Geen status gevonden bij " + displayName));
    }

    /** Volledige tekst van het scherm, om te controleren dat er geen e-mailadres op staat. */
    public String visibleText() {
        StringBuilder sb = new StringBuilder();
        for (WebElement e : Waits.all(TEXTS)) {
            sb.append(e.getText()).append('\n');
        }
        return sb.toString();
    }

    // ---------- aanwezigheid ----------

    /** Kies Present, Absent of Excused bij de student (chip {@code attendance-chip-<studentId>-<STATUS>}). */
    public void chooseAttendance(String displayName, String option) {
        Waits.click(attendanceChip(displayName, option));
    }

    /** Is de gekozen optie bij de student geselecteerd (bewaarde waarde na opnieuw openen)? */
    public boolean isAttendanceSelected(String displayName, String option) {
        List<WebElement> chip = Waits.all(attendanceChip(displayName, option));
        return !chip.isEmpty() && "true".equals(chip.get(0).getAttribute("checked"));
    }

    public void saveAttendance() {
        Device.hideKeyboard();
        Waits.click(ATTENDANCE_SAVE);
    }

    /** Rij-id van de student in de aanwezigheidslijst: {@code attendance-name-<studentId>} met zijn naam. */
    private static By attendanceChip(String displayName, String option) {
        WebElement name = Waits.visible(By.xpath("//*[starts-with(@resource-id,'attendance-name-') and @text="
                + xpathLiteral(displayName) + "]"));
        String studentId = name.getAttribute("resource-id").substring("attendance-name-".length());
        return id("attendance-chip-" + studentId + "-" + option.toUpperCase(java.util.Locale.ROOT));
    }

    private static String xpathLiteral(String value) {
        return value.contains("'") ? "\"" + value + "\"" : "'" + value + "'";
    }

    // ---------- resultaten ----------

    public void enterScore(String displayName, String score) {
        WebElement name = scrollToName(displayName);
        WebElement field = closestBelow(name, Waits.all(EDITS), 420, e -> true)
                .orElseThrow(() -> new AssertionError("Geen scoreveld bij " + displayName));
        field.clear();
        if (score != null && !score.isEmpty()) {
            field.sendKeys(score);
        }
    }

    public void setPassed(String displayName, boolean passed) {
        WebElement name = scrollToName(displayName);
        WebElement label = closestBelow(name, Waits.all(Waits.text("Passed")), 600, e -> true)
                .orElseThrow(() -> new AssertionError("Geen Passed-schakelaar bij " + displayName));
        Rectangle r = label.getRect();
        WebElement toggle = DriverManager.driver().findElements(By.xpath("//*[@checkable='true']")).stream()
                .filter(e -> Math.abs(center(e.getRect()) - center(r)) < 90)
                .findFirst().orElse(label);
        if ("true".equals(toggle.getAttribute("checked")) != passed) {
            toggle.click();
        }
    }

    public void saveResult(String displayName) {
        WebElement name = scrollToName(displayName);
        WebElement save = closestBelow(name, Waits.all(Waits.text("Save result")), 900, e -> true)
                .orElseThrow(() -> new AssertionError("Geen Save result bij " + displayName));
        save.click();
    }

    public String scoreFieldText(String displayName) {
        WebElement name = scrollToName(displayName);
        return closestBelow(name, Waits.all(EDITS), 420, e -> true).map(WebElement::getText).orElse("");
    }

    // ---------- hulp ----------

    private Optional<WebElement> findName(String displayName) {
        return Waits.all(Waits.text(displayName)).stream().findFirst();
    }

    private WebElement scrollToName(String displayName) {
        if (Waits.isPresent(SCROLLABLE)) {
            return Gestures.scrollTo(SCROLLABLE, Waits.text(displayName));
        }
        return Waits.visible(Waits.text(displayName));
    }

    /** Eerste element onder {@code anchor} binnen {@code maxDistance} pixels dat aan de voorwaarde voldoet. */
    private static Optional<WebElement> closestBelow(WebElement anchor, List<WebElement> candidates, int maxDistance,
                                                     java.util.function.Predicate<WebElement> condition) {
        int top = anchor.getRect().y;
        return candidates.stream()
                .filter(e -> {
                    int y = e.getRect().y;
                    return y >= top && y - top <= maxDistance;
                })
                .filter(condition)
                .min(Comparator.comparingInt(e -> e.getRect().y - top));
    }

    private static int center(Rectangle r) {
        return r.y + r.height / 2;
    }
}
