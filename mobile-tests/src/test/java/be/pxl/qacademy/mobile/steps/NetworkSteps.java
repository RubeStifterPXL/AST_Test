package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.screens.CatalogScreen;
import be.pxl.qacademy.mobile.support.Device;
import be.pxl.qacademy.mobile.support.Waits;
import io.cucumber.java.nl.Als;
import io.cucumber.java.nl.Dan;
import io.cucumber.java.nl.Gegeven;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Netwerk (M13). Het netwerk wordt na elk scenario altijd terug aangezet in
 * {@link be.pxl.qacademy.mobile.support.Hooks#restoreDevice()}, ook als het scenario faalt.
 */
public class NetworkSteps {

    private static final Duration NETWORK_CHANGE = Duration.ofSeconds(30);

    private final CatalogScreen catalog = new CatalogScreen();

    @Gegeven("het toestel is offline")
    @Als("het toestel offline gaat")
    public void goOffline() {
        Device.goOffline();
        // De app merkt de wijziging via de ConnectivityManager; wacht tot de balk er is
        // (schermen zonder balk, zoals het loginscherm, gaan na de time-out gewoon verder).
        Waits.appears(Waits.id("offline-banner"), Duration.ofSeconds(15));
    }

    @Als("het toestel weer online gaat")
    public void goOnline() {
        Device.goOnline();
        Waits.waiting(NETWORK_CHANGE).withMessage("offline-balk verdwijnt niet na herstel van het netwerk")
                .until(d -> d.findElements(Waits.id("offline-banner")).isEmpty());
    }

    @Dan("zie ik bovenaan {string}")
    public void bannerText(String expected) {
        assertThat(catalog.offlineBannerText()).isEqualTo(expected);
    }

    @Dan("blijven de reeds geladen cursussen zichtbaar")
    public void loadedDataStays() {
        assertThat(catalog.slugsOnScreen()).as("cursussen op het scherm").isNotEmpty();
    }

    @Dan("verdwijnt de offline-balk")
    public void bannerGone() {
        assertThat(catalog.offlineBannerShown()).isFalse();
    }
}
