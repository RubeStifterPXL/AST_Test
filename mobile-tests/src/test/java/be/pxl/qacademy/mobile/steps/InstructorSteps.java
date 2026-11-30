package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.config.Account;
import be.pxl.qacademy.mobile.factories.RunAccounts;
import be.pxl.qacademy.mobile.factories.TestCourse;
import be.pxl.qacademy.mobile.screens.InstructorCoursesScreen;
import be.pxl.qacademy.mobile.screens.ManageCourseScreen;
import be.pxl.qacademy.mobile.screens.NavBar;
import be.pxl.qacademy.mobile.support.TestContext;
import be.pxl.qacademy.mobile.support.Waits;
import io.cucumber.java.nl.Als;
import io.cucumber.java.nl.Dan;
import io.cucumber.java.nl.Gegeven;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Instructor: eigen cursussen, roster, aanwezigheid en resultaten. */
public class InstructorSteps {

    private final TestContext context;
    private final NavBar nav = new NavBar();
    private final InstructorCoursesScreen courses = new InstructorCoursesScreen();
    private final ManageCourseScreen manage = new ManageCourseScreen();

    public InstructorSteps(TestContext context) {
        this.context = context;
    }

    @Gegeven("er is een gepubliceerde cursus {string} gegeven door {string}")
    public void courseTaughtBy(String name, String alias) {
        TestCourse course = context.newCourse()
                .titled(CourseSetupSteps.label(name))
                .taughtBy(RunAccounts.byAlias(alias))
                .withModule("Les 1", "Eerste les")
                .create();
        context.remember(name, course);
    }

    // ---------- M25 ----------

    @Dan("toont My courses van de instructor {string}")
    public void count(String expected) {
        courses.waitUntilLoaded();
        assertThat(courses.countText()).isEqualTo(expected);
    }

    @Dan("bevat My courses van de instructor exact {string} en {string}")
    public void exactly(String first, String second) {
        assertThat(courses.waitUntilLoaded().allSlugs())
                .containsExactlyInAnyOrder(context.course(first).slug(), context.course(second).slug());
    }

    // ---------- Manage ----------

    private void openManage(String course) {
        if (!Waits.isPresent(Waits.id("instructor-courses-list"))) {
            if (Waits.isPresent(Waits.id("topbar-back"))) {
                manage.back();
            }
            nav.openInstructorCourses();
        }
        courses.waitUntilLoaded().manage(context.course(course).slug());
        manage.waitUntilShown();
    }

    @Als("ik de deelnemers van {string} open")
    public void openRoster(String course) {
        openManage(course);
        manage.openRoster();
    }

    @Als("ik de aanwezigheden van {string} open")
    public void openAttendance(String course) {
        openManage(course);
        manage.openAttendance();
    }

    @Als("ik de aanwezigheden van {string} opnieuw open")
    public void reopenAttendance(String course) {
        manage.back();
        courses.waitUntilLoaded();
        openAttendance(course);
    }

    @Als("ik de resultaten van {string} open")
    public void openResults(String course) {
        if (!Waits.isPresent(Waits.id("manage-tab-results"))) {
            openManage(course);
        }
        manage.openResults();
    }

    @Dan("staan {string} en {string} in de roster met status {string}, zonder e-mailadres")
    public void roster(String a, String b, String status) {
        for (String alias : List.of(a, b)) {
            Account student = RunAccounts.byAlias(alias);
            manage.waitForStudent(student.displayName());
            assertThat(manage.rosterStatusOf(student.displayName())).contains(status);
        }
        String screen = manage.visibleText();
        assertThat(screen).as("e-mailadressen in de roster").doesNotContain("@");
    }

    @Als("ik {string} kies voor {string}")
    public void choose(String option, String alias) {
        Account student = RunAccounts.byAlias(alias);
        manage.waitForStudent(student.displayName());
        manage.chooseAttendance(student.displayName(), option);
    }

    @Als("ik de aanwezigheden bewaar")
    public void saveAttendance() {
        manage.saveAttendance();
    }

    @Dan("is {string} gekozen voor {string}")
    public void chosen(String option, String alias) {
        Account student = RunAccounts.byAlias(alias);
        manage.waitForStudent(student.displayName());
        Waits.until(option + " gekozen voor " + alias, () -> manage.isAttendanceSelected(student.displayName(), option));
    }

    @Dan("bewaart de API {string} voor {string} en {string} voor {string} in {string}")
    public void apiAttendance(String s1, String a1, String s2, String a2, String course) {
        Map<String, String> saved = context.api().attendance(context.course(course).id());
        assertThat(saved).containsEntry(RunAccounts.byAlias(a1).userId(), s1)
                .containsEntry(RunAccounts.byAlias(a2).userId(), s2);
    }

    @Dan("bewaart de API geen aanwezigheden voor {string}")
    public void noApiAttendance(String course) {
        assertThat(context.api().attendance(context.course(course).id())).isEmpty();
    }

    @Dan("zie ik een foutmelding en geen {string}")
    public void errorNotSaved(String successText) {
        // Een foutmelding verschijnt en de succesmelding niet.
        assertThat(Waits.appears(Waits.textContains(successText), Duration.ofSeconds(3))).isFalse();
        Waits.until("foutmelding na bewaren zonder keuze",
                () -> Waits.isPresent(Waits.textContains("Select")) || Waits.isPresent(Waits.textContains("select"))
                        || Waits.isPresent(Waits.textContains("Choose")) || Waits.isPresent(Waits.textContains("choose"))
                        || Waits.isPresent(Waits.textContains("at least")) || Waits.isPresent(Waits.textContains("Nothing")));
    }

    // ---------- resultaten ----------

    @Als("ik voor {string} score {string} als geslaagd bewaar")
    public void savePassed(String alias, String score) {
        saveResult(alias, score, true);
    }

    @Als("ik voor {string} score {string} als niet geslaagd bewaar")
    public void saveFailed(String alias, String score) {
        saveResult(alias, score, false);
    }

    private void saveResult(String alias, String score, boolean passed) {
        Account student = RunAccounts.byAlias(alias);
        manage.waitForStudent(student.displayName());
        manage.enterScore(student.displayName(), score);
        manage.setPassed(student.displayName(), passed);
        manage.saveResult(student.displayName());
    }
}
