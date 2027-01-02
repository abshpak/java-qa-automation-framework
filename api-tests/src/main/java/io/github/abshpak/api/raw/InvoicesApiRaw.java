package io.github.abshpak.api.raw;

import io.github.abshpak.api.dto.InvoiceRequestDto;
import io.github.abshpak.api.spec.ToolshopSpecProvider;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import lombok.RequiredArgsConstructor;

import static io.restassured.RestAssured.given;

@RequiredArgsConstructor
public class InvoicesApiRaw {

    public static final String PDF_CONTENT_TYPE = "application/pdf";
    private static final String INVOICES_PATH = "/invoices";
    private static final String INVOICE_BY_ID_PATH = "/invoices/{invoiceId}";
    private static final String INVOICES_SEARCH_PATH = "/invoices/search";
    // Toolshop names this path parameter {id}, but expects the invoice number (INV-...), not the id
    private static final String INVOICE_DOCUMENT_STATUS_PATH = "/invoices/{invoiceNumber}/download-pdf-status";
    private static final String INVOICE_PDF_PATH = "/invoices/{invoiceNumber}/download-pdf";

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

    @Step("[api] Отправить запрос GET " + INVOICE_DOCUMENT_STATUS_PATH)
    public Response getInvoiceDocumentStatusRequest(String invoiceNumber) {
        return given()
                .spec(spec.request())
                .when()
                .get(INVOICE_DOCUMENT_STATUS_PATH, invoiceNumber);
    }

    @Step("[api] Отправить запрос GET " + INVOICE_PDF_PATH)
    public Response getInvoicePdfRequest(String invoiceNumber) {
        return given()
                .spec(spec.request())
                .accept(PDF_CONTENT_TYPE)
                .when()
                .get(INVOICE_PDF_PATH, invoiceNumber);
    }


    @Step("[api] Отправить запрос GET " + INVOICES_SEARCH_PATH + "?q={query}")
    public Response searchInvoicesRequest(String query) {
        return given()
                .spec(spec.request())
                .queryParam("q", query)
                .when()
                .get(INVOICES_SEARCH_PATH);
    }
}
