package io.github.abshpak.ui.steps;

import io.github.abshpak.api.dto.InvoiceDto;
import io.github.abshpak.api.dto.LoginRequestDto;
import io.github.abshpak.api.services.ToolshopService;
import io.qameta.allure.Step;

/**
 * Customer data looked up through the API: the source of truth for what the UI should show.
 */
public class CustomerSteps {

    private final ToolshopService toolshop = new ToolshopService();

    @Step("Получить имя покупателя через API")
    public String getFullName(LoginRequestDto credentials) {
        var token = toolshop.users().login(credentials).getAccessToken();
        var profile = toolshop.withToken(token).users().getCurrentUser();
        return profile.getFirstName() + " " + profile.getLastName();
    }


    @Step("Найти счет {invoiceNumber} через API")
    public InvoiceDto getInvoice(LoginRequestDto credentials, String invoiceNumber) {
        var token = toolshop.users().login(credentials).getAccessToken();
        return toolshop.withToken(token).invoices().getInvoiceByNumber(invoiceNumber);
    }
}
