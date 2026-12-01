package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Device;
import be.pxl.qacademy.mobile.support.Gestures;
import be.pxl.qacademy.mobile.support.Waits;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static be.pxl.qacademy.mobile.support.Waits.id;

/** Catalogus (gast, student, instructor): zoeken, filters, lijst, Load more. */
public class CatalogScreen extends BaseScreen {

    private static final By SEARCH = id("catalog-search");
    private static final By SEARCH_BUTTON = id("catalog-search-button");
    private static final By FILTER_TOGGLE = id("catalog-filter-toggle");
    private static final By FILTER_FREE = id("filter-free");
    private static final By FILTER_UPCOMING = id("filter-upcoming");
    private static final By FILTER_MAX_PRICE = id("filter-max-price");
    private static final By FILTER_AGE = id("filter-age");
    private static final By FILTER_APPLY = id("filter-apply");
    private static final By FILTER_RESET = id("filter-reset");
    private static final By LIST = id("catalog-list");
    private static final By RESULT_COUNT = id("catalog-result-count");
    private static final By EMPTY = id("catalog-empty");
    private static final By ERROR = id("catalog-error");
    private static final By ERROR_RETRY = id("catalog-error-retry");
    private static final By LOADING = id("catalog-loading");
    private static final By LOAD_MORE = id("catalog-load-more");
    private static final By END_OF_LIST = Waits.text("End of list");
    private static final By GUEST_LOGIN = id("guest-login");
    /** Testlijsten zijn klein (eigen data); meer pagina's betekent dat er niet gefilterd werd. */
    private static final int MAX_PAGES = 8;
    private static final By COURSE_TITLES = By.xpath("//*[starts-with(@resource-id,'course-title-')]");

    public static By card(String slug) {
        return id("course-card-" + slug);
    }

    private static By titleOf(String slug) {
        return id("course-title-" + slug);
    }

    private static By openButton(String slug) {
        return id("course-open-" + slug);
    }

    public CatalogScreen waitUntilLoaded() {
        Waits.until("Catalogus geladen (lijst, lege toestand of fout)",
                () -> Waits.isPresent(RESULT_COUNT) || Waits.isPresent(EMPTY) || Waits.isPresent(ERROR));
        return this;
    }

    // ---------- zoeken ----------

    public void searchFor(String text) {
        Waits.type(SEARCH, text);
        Waits.click(SEARCH_BUTTON);
        Device.hideKeyboard();
    }

    /** Zoeken met de Enter/zoektoets van het toetsenbord in plaats van de knop. */
    public void searchWithKeyboard(String text) {
        // Eerst tikken: de IME-actie gaat naar het veld met de focus (sendKeys alleen geeft geen focus).
        Waits.click(SEARCH);
        Waits.type(SEARCH, text);
        Device.pressEnter();
    }

    public String searchText() {
        return Waits.visible(SEARCH).getText();
    }

    // ---------- filters ----------

    public void openFilters() {
        if (!Waits.isPresent(FILTER_APPLY)) {
            Waits.click(FILTER_TOGGLE);
            Waits.visible(FILTER_APPLY);
        }
    }

    /** Klapt het filterpaneel dicht (als het open staat), zodat de lijst het scherm krijgt. */
    public void hideFilters() {
        if (Waits.isPresent(FILTER_APPLY)) {
            Device.hideKeyboard();
            Waits.click(FILTER_TOGGLE);
            Waits.gone(FILTER_APPLY);
        }
    }

    public void setFreeOnly(boolean on) {
        openFilters();
        setSwitch(FILTER_FREE, on);
    }

    public void setUpcomingOnly(boolean on) {
        openFilters();
        setSwitch(FILTER_UPCOMING, on);
    }

    public void setMaxPrice(String value) {
        openFilters();
        Waits.type(FILTER_MAX_PRICE, value);
    }

    public void setAge(String value) {
        openFilters();
        Waits.type(FILTER_AGE, value);
    }

    public void applyFilters() {
        Device.hideKeyboard();
        Waits.click(FILTER_APPLY);
    }

    public void resetFilters() {
        openFilters();
        Device.hideKeyboard();
        Waits.click(FILTER_RESET);
    }

    public boolean freeOnly() {
        openFilters();
        return isChecked(FILTER_FREE);
    }

    public boolean upcomingOnly() {
        openFilters();
        return isChecked(FILTER_UPCOMING);
    }

    public String maxPrice() {
        openFilters();
        return fieldValue(FILTER_MAX_PRICE, "Max price (EUR)");
    }

    public String age() {
        openFilters();
        return fieldValue(FILTER_AGE, "Age");
    }

    private void setSwitch(By locator, boolean on) {
        if (isChecked(locator) != on) {
            Waits.click(locator);
            Waits.until("Schakelaar " + locator + " wordt " + on, () -> isChecked(locator) == on);
        }
    }

    /** Compose-switch: de toestand staat op het element zelf of op het onderliggende Switch-element. */
    private boolean isChecked(By locator) {
        WebElement element = Waits.visible(locator);
        if ("true".equals(element.getAttribute("checked"))) {
            return true;
        }
        List<WebElement> inner = element.findElements(By.className("android.view.View"));
        inner.addAll(element.findElements(By.className("android.widget.Switch")));
        return inner.stream().anyMatch(e -> "true".equals(e.getAttribute("checked")));
    }

    /** Leeg veld toont in Compose het label als tekst: dat telt als leeg. */
    private String fieldValue(By locator, String label) {
        String text = Waits.visible(locator).getText();
        return text == null || text.equals(label) ? "" : text;
    }

    // ---------- resultaten ----------

    /** Getal uit "N courses". */
    public int resultCount() {
        String text = Waits.textOf(RESULT_COUNT);
        return Integer.parseInt(text.replaceAll("[^0-9]", ""));
    }

    public String resultCountText() {
        return Waits.textOf(RESULT_COUNT);
    }

    public boolean isEmptyStateShown() {
        return Waits.isPresent(EMPTY);
    }

    public String emptyMessage() {
        return Waits.textOf(EMPTY);
    }

    public String errorMessage() {
        return Waits.textOf(ERROR);
    }

    public boolean errorShown() {
        return Waits.isPresent(ERROR);
    }

    public void retry() {
        Waits.click(ERROR_RETRY);
    }

    public boolean isListed(String slug) {
        return Waits.isPresent(card(slug));
    }

    public void waitUntilListed(String slug) {
        Waits.visible(card(slug));
    }

    /** Titels die nu op het scherm staan (zichtbaar deel van de lijst). */
    public List<String> visibleTitles() {
        List<String> titles = new ArrayList<>();
        for (WebElement e : Waits.all(COURSE_TITLES)) {
            titles.add(e.getText());
        }
        return titles;
    }

    /** Slugs van de cursuskaarten die nu in de boom staan (zichtbaar deel van de lijst). */
    public List<String> slugsOnScreen() {
        List<String> slugs = new ArrayList<>();
        for (WebElement title : Waits.all(COURSE_TITLES)) {
            slugs.add(title.getAttribute("resource-id").substring("course-title-".length()));
        }
        return slugs;
    }

    /**
     * Doorloopt de hele (gefilterde) lijst met het scroll-gebaar, tikt op Load more tot
     * "End of list" en geeft alle verschillende slugs in volgorde van verschijnen terug.
     */
    public List<String> collectAllSlugs() {
        return collect(true);
    }

    /**
     * Alle cursussen die nu geladen zijn (zonder Load more te gebruiken), van boven naar onder.
     * Komt dezelfde kaart twee keer op één scherm voor (dubbel geladen), dan staat ze twee keer
     * in het resultaat, zodat een test dubbels kan vaststellen.
     */
    public List<String> collectSlugsWithoutLoadMore() {
        return collect(false);
    }

    /**
     * Scrolt (gebaar) van boven naar onder en verzamelt de slugs. Stopt bij "End of list", bij
     * een Load more-knop (als {@code useLoadMore} false is) of als twee scrollbewegingen niets
     * nieuws opleveren. De terugkeerwaarde van scrollGesture is bij Compose-lijsten niet
     * betrouwbaar, daarom kijken we naar de inhoud.
     */
    private List<String> collect(boolean useLoadMore) {
        hideFilters();
        Gestures.scrollToTop(LIST);
        Set<String> seen = new LinkedHashSet<>();
        List<String> duplicates = new ArrayList<>();
        int unchanged = 0;
        int pages = 1;
        for (int guard = 0; guard < 120 && unchanged < 2; guard++) {
            List<String> onScreen = slugsOnScreen();
            Set<String> unique = new LinkedHashSet<>(onScreen);
            if (unique.size() < onScreen.size()) {
                duplicates.addAll(onScreen.stream().filter(s -> onScreen.indexOf(s) != onScreen.lastIndexOf(s)).distinct().toList());
            }
            boolean grew = seen.addAll(unique);
            if (Waits.isPresent(END_OF_LIST)) {
                break;
            }
            if (Waits.isPresent(LOAD_MORE)) {
                if (!useLoadMore) {
                    break;
                }
                if (pages >= MAX_PAGES) {
                    break;
                }
                loadMore();
                pages++;
                unchanged = 0;
                continue;
            }
            Gestures.scrollOnce(LIST, "down", 0.6);
            unchanged = grew ? 0 : unchanged + 1;
        }
        List<String> result = new ArrayList<>(seen);
        result.addAll(duplicates);
        return result;
    }

    /** Wacht tot de lijst klaar is met laden (geen lader meer). */
    public void waitUntilIdle() {
        Waits.waiting(Duration.ofSeconds(20)).until(d -> !Waits.isPresent(LOADING));
    }

    /** Scrolt naar de Load more-knop (scroll-gebaar) en tikt erop. */
    public void loadMore() {
        Gestures.scrollTo(LIST, LOAD_MORE).click();
        Waits.waiting(Duration.ofSeconds(20)).until(d -> !Waits.isPresent(LOADING));
    }

    public boolean loadMoreShown() {
        return Waits.isPresent(LOAD_MORE);
    }

    public boolean endOfListShown() {
        return Waits.isPresent(END_OF_LIST);
    }

    public WebElement scrollToCourse(String slug) {
        return Gestures.scrollTo(LIST, titleOf(slug));
    }

    public void scrollToEnd() {
        Gestures.scrollTo(LIST, END_OF_LIST);
    }

    public void openCourse(String slug) {
        Gestures.scrollTo(LIST, openButton(slug)).click();
    }

    public String titleOfCourse(String slug) {
        return Waits.textOf(titleOf(slug));
    }

    public String priceOfCourse(String slug) {
        return Waits.textOf(id("course-price-" + slug));
    }

    public void tapGuestLogin() {
        Waits.click(GUEST_LOGIN);
    }

    public boolean guestLoginShown() {
        return Waits.isPresent(GUEST_LOGIN);
    }

    public void pullToRefresh() {
        Gestures.pullToRefresh(LIST);
    }
}
