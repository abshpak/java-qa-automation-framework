package io.github.abshpak.ui.pages;

import com.codeborne.selenide.SelenideElement;
import io.github.abshpak.ui.support.Prices;
import io.qameta.allure.Step;

import java.math.BigDecimal;

import static com.codeborne.selenide.Condition.empty;
import static com.codeborne.selenide.Condition.matchText;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static io.github.abshpak.ui.support.UiConditions.NON_BLANK_TEXT;

/**
 * Checkout wizard: cart, sign in, billing address and payment on one page.
 */
public class CheckoutPage extends BasePage {

    private static final String CART_TOTAL = "[data-test='cart-total']";
    private static final String PROCEED_FROM_CART = "[data-test='proceed-1']";
    private static final String PROCEED_FROM_SIGN_IN = "[data-test='proceed-2']";
    private static final String COUNTRY = "[data-test='country']";
    private static final String POSTAL_CODE = "[data-test='postal_code']";
    private static final String HOUSE_NUMBER = "[data-test='house_number']";
    private static final String STREET = "[data-test='street']";
    private static final String STATE = "[data-test='state']";
    private static final String PROCEED_FROM_ADDRESS = "[data-test='proceed-3']";
    private static final String PAYMENT_METHOD = "[data-test='payment-method']";
    private static final String CASH_ON_DELIVERY = "cash-on-delivery";
    private static final String FINISH = "[data-test='finish']";
    private static final String PAYMENT_SUCCESS = "[data-test='payment-success-message']";
    private static final String INVOICE_NUMBER = "#order-confirmation span";
    private static final String INVOICE_NUMBER_PATTERN = "INV-\\d+";

    private final SelenideElement cartTotal = $(CART_TOTAL).as("Сумма корзины");
    private final SelenideElement proceedFromCart = $(PROCEED_FROM_CART).as("Кнопка \"Proceed\" на шаге корзины");
    private final SelenideElement proceedFromSignIn = $(PROCEED_FROM_SIGN_IN).as("Кнопка \"Proceed\" на шаге входа");
    private final SelenideElement country = $(COUNTRY).as("Список стран");
    private final SelenideElement postalCode = $(POSTAL_CODE).as("Поле \"Postal code\"");
    private final SelenideElement houseNumber = $(HOUSE_NUMBER).as("Поле \"House number\"");
    private final SelenideElement street = $(STREET).as("Поле \"Street\"");
    private final SelenideElement state = $(STATE).as("Поле \"State\"");
    private final SelenideElement proceedFromAddress = $(PROCEED_FROM_ADDRESS).as("Кнопка \"Proceed\" на шаге адреса");
    private final SelenideElement paymentMethod = $(PAYMENT_METHOD).as("Список способов оплаты");
    private final SelenideElement finishButton = $(FINISH).as("Кнопка подтверждения оплаты");
    private final SelenideElement paymentSuccess = $(PAYMENT_SUCCESS).as("Сообщение об успешной проверке оплаты");
    private final SelenideElement invoiceNumber = $(INVOICE_NUMBER).as("Номер счета");

    @Step("[ui] Получить сумму корзины")
    public BigDecimal getCartTotal() {
        return Prices.parse(cartTotal.shouldHave(NON_BLANK_TEXT).getText());
    }

    @Step("[ui] Подтвердить корзину")
    public CheckoutPage confirmCart() {
        proceedFromCart.click();
        return this;
    }

    @Step("[ui] Продолжить как вошедший покупатель")
    public CheckoutPage confirmSignIn() {
        proceedFromSignIn.click();
        return this;
    }

    /**
     * Street, city and state are filled in by Toolshop itself from the country and postal code.
     */
    @Step("[ui] Указать адрес: страна {countryCode}, индекс {postalCodeValue}, дом {houseNumberValue}")
    public CheckoutPage fillAddress(String countryCode, String postalCodeValue, String houseNumberValue) {
        // The saved profile address arrives asynchronously and would overwrite what is typed before it
        street.shouldNotBe(empty);
        country.selectOptionByValue(countryCode);
        postalCode.setValue(postalCodeValue);
        houseNumber.setValue(houseNumberValue);
        // The profile has no state, so a filled state means the address lookup has finished
        state.shouldNotBe(empty);
        proceedFromAddress.click();
        return this;
    }

    @Step("[ui] Оплатить наличными при получении")
    public CheckoutPage payOnDelivery() {
        paymentMethod.selectOptionByValue(CASH_ON_DELIVERY);
        // The first click only checks the payment, the second one places the order
        finishButton.click();
        paymentSuccess.shouldBe(visible);
        finishButton.click();
        return this;
    }

    @Step("[ui] Получить номер счета")
    public String getInvoiceNumber() {
        return invoiceNumber.shouldHave(matchText(INVOICE_NUMBER_PATTERN)).getText();
    }
}
