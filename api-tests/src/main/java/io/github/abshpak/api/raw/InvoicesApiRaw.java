package io.github.abshpak.api.raw;

import io.github.abshpak.api.dto.InvoiceRequestDto;
import io.github.abshpak.api.spec.ToolshopSpecProvider;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import lombok.RequiredArgsConstructor;

import static io.restassured.RestAssured.given;

@RequiredArgsConstructor
public class InvoicesApiRaw {

    public static final String INVOICES_PATH = "/invoices";
    public static final String INVOICE_BY_ID_PATH = "/invoices/{invoiceId}";

    private final ToolshopSpecProvider spec;

    @Step("[api] Отправить запрос POST " + INVOICES_PATH)
    public Response postInvoiceRequest(InvoiceRequestDto request) {
        return given()
                .spec(spec.request())
                .body(request)
                .when()
                .post(INVOICES_PATH);
    }

    @Step("[api] Отправить запрос GET " + INVOICE_BY_ID_PATH)
    public Response getInvoiceRequest(String invoiceId) {
        return given()
                .spec(spec.request())
                .when()
                .get(INVOICE_BY_ID_PATH, invoiceId);
    }
}
