package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Waits;
import org.openqa.selenium.By;

import static be.pxl.qacademy.mobile.support.Waits.id;

/** Betaalscherm: titel, bedrag, betaalmethode (Card of Wallet) en betalen. */
public class PaymentScreen extends BaseScreen {

    private static final By COURSE_TITLE = id("pay-course-title");
    private static final By AMOUNT = id("pay-amount");
    private static final By METHOD_CARD = id("pay-method-external");
    private static final By METHOD_WALLET = id("pay-method-wallet");
    private static final By CONFIRM = id("pay-confirm");

    public PaymentScreen waitUntilShown() {
        Waits.visible(CONFIRM);
        return this;
    }

    public boolean isShown() {
        return Waits.isPresent(CONFIRM);
    }

    public String courseTitle() {
        return Waits.textOf(COURSE_TITLE);
    }

    public String amount() {
        return Waits.textOf(AMOUNT);
    }

    public void payWithCard() {
        Waits.click(METHOD_CARD);
        Waits.click(CONFIRM);
    }

    public void payWithWallet() {
        Waits.click(METHOD_WALLET);
        Waits.click(CONFIRM);
    }
}
