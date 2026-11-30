package be.pxl.qacademy.mobile.support;

import be.pxl.qacademy.mobile.api.QAcademyApi;
import be.pxl.qacademy.mobile.config.TestUser;
import be.pxl.qacademy.mobile.factories.CourseBuilder;
import be.pxl.qacademy.mobile.factories.TestCourse;
import be.pxl.qacademy.mobile.factories.TestDataTracker;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gedeelde toestand van één scenario (PicoContainer maakt per scenario een nieuwe instantie en
 * geeft ze aan alle step-klassen). Cursussen krijgen in Gherkin een korte naam ("de cursus",
 * "de wachtlijstcursus"); hier worden ze gekoppeld aan de echte (unieke) cursus.
 */
public class TestContext {

    private final TestDataTracker tracker = new TestDataTracker();
    private final QAcademyApi api = new QAcademyApi();
    private final Map<String, TestCourse> courses = new LinkedHashMap<>();
    private TestUser currentUser;
    private String lastCourseName;

    public TestDataTracker tracker() {
        return tracker;
    }

    public QAcademyApi api() {
        return api;
    }

    public CourseBuilder newCourse() {
        return CourseBuilder.aCourse(tracker);
    }

    public void remember(String name, TestCourse course) {
        courses.put(normalize(name), course);
        lastCourseName = normalize(name);
    }

    public TestCourse course(String name) {
        TestCourse course = courses.get(normalize(name));
        if (course == null) {
            throw new IllegalStateException("Geen cursus '" + name + "' aangemaakt in dit scenario; gekend: " + courses.keySet());
        }
        return course;
    }

    /** De laatst aangemaakte cursus ("de cursus"). */
    public TestCourse course() {
        if (lastCourseName == null) {
            throw new IllegalStateException("Dit scenario maakte nog geen cursus aan");
        }
        return courses.get(lastCourseName);
    }

    private final Map<String, java.util.List<TestCourse>> groups = new LinkedHashMap<>();

    /** Cursussen die samen bij een label horen (bv. alle "Filter"-cursussen van dit scenario). */
    public void addToGroup(String label, TestCourse course) {
        groups.computeIfAbsent(label.toLowerCase(), k -> new java.util.ArrayList<>()).add(course);
    }

    public java.util.List<TestCourse> group(String label) {
        java.util.List<TestCourse> list = groups.get(label.toLowerCase());
        if (list == null) {
            throw new IllegalStateException("Geen cursussen met label '" + label + "' in dit scenario");
        }
        return list;
    }

    /** Zoekterm die enkel de cursussen van deze run met dit label teruggeeft. */
    public static String searchTermFor(String label) {
        return be.pxl.qacademy.mobile.factories.RunId.value() + " " + label;
    }

    public TestUser currentUser() {
        return currentUser;
    }

    public void currentUser(TestUser user) {
        this.currentUser = user;
    }

    private static String normalize(String name) {
        return name.trim().toLowerCase().replaceFirst("^de ", "").replaceFirst("^het ", "");
    }
}
