package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.factories.TestCourse;
import be.pxl.qacademy.mobile.screens.CatalogScreen;
import be.pxl.qacademy.mobile.support.TestContext;
import be.pxl.qacademy.mobile.support.Waits;
import io.cucumber.java.nl.Als;
import io.cucumber.java.nl.Dan;
import io.cucumber.java.nl.Gegeven;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** M8: door de catalogus bladeren (scroll-gebaar, Load more) en zoeken op een testlabel. */
public class CatalogBrowseSteps {

    private final TestContext context;
    private final DetailSteps detailSteps;
    private final CatalogScreen catalog = new CatalogScreen();

    public CatalogBrowseSteps(TestContext context, DetailSteps detailSteps) {
        this.context = context;
        this.detailSteps = detailSteps;
    }

    // ---------- testdata ----------

    @Gegeven("er zijn {int} gepubliceerde cursussen met het label {string}")
    public void manyPublishedCourses(int count, String label) {
        for (int i = 1; i <= count; i++) {
            TestCourse course = context.newCourse().titled(label + " " + String.format("%02d", i)).create();
            context.addToGroup(label, course);
            context.remember(label + " " + i, course);
        }
    }

    // ---------- zoeken op label ----------

    @Als("ik in de catalogus zoek op het label {string}")
    public void searchLabel(String label) {
        catalog.searchFor(TestContext.searchTermFor(label));
        catalog.waitUntilLoaded();
    }

    @Dan("toont de catalogus {string}")
    public void resultCount(String expected) {
        Waits.textEquals(Waits.id("catalog-result-count"), expected);
    }

    // ---------- bladeren (scroll-gebaar) ----------

    @Dan("staan er {int} cursussen in de lijst")
    public void cardsInList(int expected) {
        assertThat(catalog.collectSlugsWithoutLoadMore()).hasSize(expected);
    }

    @Als("ik naar beneden scrol en op Load more tik")
    public void scrollAndLoadMore() {
        catalog.loadMore();
    }

    @Als("ik twee keer Load more gebruik")
    public void loadMoreTwice() {
        catalog.loadMore();
        catalog.loadMore();
    }

    @Dan("staan er {int} verschillende cursussen in de lijst")
    public void distinctCards(int expected) {
        assertThat(catalog.collectSlugsWithoutLoadMore()).hasSize(expected).doesNotHaveDuplicates();
    }

    @Dan("zie ik {string} onderaan de lijst")
    public void endOfList(String text) {
        catalog.scrollToEnd();
        assertThat(catalog.isTextShown(text)).isTrue();
    }

    @Dan("is er geen Load more-knop meer")
    public void noLoadMore() {
        assertThat(catalog.loadMoreShown()).as("Load more-knop").isFalse();
    }

    @Dan("zijn alle {int} cursussen met het label {string} precies één keer getoond")
    public void allShownOnce(int count, String label) {
        List<String> expected = context.group(label).stream().map(TestCourse::slug).toList();
        assertThat(expected).hasSize(count);
        assertThat(catalog.collectSlugsWithoutLoadMore()).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Als("ik scrol tot de laatst aangemaakte cursus met het label {string} en ze open")
    public void scrollToLastAndOpen(String label) {
        List<TestCourse> group = context.group(label);
        TestCourse last = group.get(group.size() - 1);
        context.remember("die cursus", last);
        catalog.openCourse(last.slug());
    }

    // ---------- detail ----------

    @Dan("zie ik het detail van die cursus")
    public void seeDetailOfThatCourse() {
        detailSteps.seeDetailOf("die cursus");
    }
}
