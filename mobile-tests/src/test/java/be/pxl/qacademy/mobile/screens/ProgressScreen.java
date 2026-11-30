package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Gestures;
import be.pxl.qacademy.mobile.support.Waits;
import org.openqa.selenium.By;

import java.util.List;

import static be.pxl.qacademy.mobile.support.Waits.id;

/** Progress van de student: tabs Attendance, Results en Certificates (per cursus-id). */
public class ProgressScreen extends BaseScreen {

    private static final By TAB_ATTENDANCE = id("progress-tab-attendance");
    private static final By TAB_RESULTS = id("progress-tab-results");
    private static final By TAB_CERTIFICATES = id("progress-tab-certificates");
    private static final By ATTENDANCE_LIST = id("attendance-list");
    private static final By RESULTS_LIST = id("results-list");
    private static final By CERTIFICATES_LIST = id("certificates-list");

    public ProgressScreen openAttendance() {
        Waits.click(TAB_ATTENDANCE);
        return this;
    }

    public ProgressScreen openResults() {
        Waits.click(TAB_RESULTS);
        return this;
    }

    public ProgressScreen openCertificates() {
        Waits.click(TAB_CERTIFICATES);
        return this;
    }

    // ---------- aanwezigheid ----------

    public String attendanceStatus(String courseId) {
        return textInList(ATTENDANCE_LIST, id("attendance-status-" + courseId));
    }

    public String attendanceTitle(String courseId) {
        return textInList(ATTENDANCE_LIST, id("attendance-title-" + courseId));
    }

    // ---------- resultaten ----------

    /** "Score: 68". */
    public String resultScore(String courseId) {
        return textInList(RESULTS_LIST, id("result-score-" + courseId));
    }

    /** "Passed" of "Not passed". */
    public String resultPassed(String courseId) {
        return textInList(RESULTS_LIST, id("result-passed-" + courseId));
    }

    // ---------- certificaten ----------

    public boolean hasCertificate(String courseId) {
        if (!Waits.isPresent(CERTIFICATES_LIST)) {
            return false;
        }
        try {
            Gestures.scrollTo(CERTIFICATES_LIST, id("certificate-row-" + courseId));
            return true;
        } catch (AssertionError e) {
            return false;
        }
    }

    public String certificateNumber(String courseId) {
        return textInList(CERTIFICATES_LIST, id("certificate-number-" + courseId));
    }

    public String certificateScore(String courseId) {
        return textInList(CERTIFICATES_LIST, id("certificate-score-" + courseId));
    }

    public String certificateModules(String courseId) {
        return textInList(CERTIFICATES_LIST, id("certificate-modules-" + courseId));
    }

    public String certificateInstructors(String courseId) {
        return textInList(CERTIFICATES_LIST, id("certificate-instructors-" + courseId));
    }

    public void downloadCertificate(String courseId) {
        Gestures.scrollTo(CERTIFICATES_LIST, id("certificate-download-" + courseId)).click();
    }

    /** Lege toestand van de huidige tab (de app toont dan een melding in plaats van een lijst). */
    public boolean emptyStateShown(List<String> possibleMessages) {
        return possibleMessages.stream().anyMatch(m -> Waits.isPresent(Waits.textContains(m)));
    }

    private String textInList(By list, By target) {
        Waits.until("lijst geladen: " + list, () -> Waits.isPresent(list));
        return Gestures.scrollTo(list, target).getText();
    }
}
