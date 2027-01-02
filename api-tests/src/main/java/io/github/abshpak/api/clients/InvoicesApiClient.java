package io.github.abshpak.api.clients;

import io.github.abshpak.api.dto.InvoiceDocumentStatusDto;
import io.github.abshpak.api.dto.InvoiceDto;
import io.github.abshpak.api.dto.InvoiceErrorsDto;
import io.github.abshpak.api.dto.InvoiceRequestDto;
import io.github.abshpak.api.dto.InvoicesPageDto;
import io.github.abshpak.api.raw.InvoicesApiRaw;
import io.qameta.allure.Step;
import lombok.RequiredArgsConstructor;

import static io.github.abshpak.api.raw.InvoicesApiRaw.PDF_CONTENT_TYPE;
import static org.hamcrest.Matchers.oneOf;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_CONTENT;

@RequiredArgsConstructor
public class InvoicesApiClient {

    private final InvoicesApiRaw raw;

    @Step("[api] Оформить счет по корзине {request.cartId}")
    public InvoiceDto createInvoice(InvoiceRequestDto request) {
        return raw.postInvoiceRequest(request)
                .then()
                .statusCode(CREATED.value())
                .extract()
                .as(InvoiceDto.class);
    }

    @Step("[api] Оформить счет по корзине {request.cartId} и получить ошибку проверки")
    public InvoiceErrorsDto createInvoiceUnprocessable(InvoiceRequestDto request) {
        return raw.postInvoiceRequest(request)
                .then()
                .statusCode(UNPROCESSABLE_CONTENT.value())
                .extract()
                .as(InvoiceErrorsDto.class);
    }

    @Step("[api] Получить счет {invoiceId}")
    public InvoiceDto getInvoice(String invoiceId) {
        return raw.getInvoiceRequest(invoiceId)
                .then()
                .statusCode(OK.value())
                .extract()
                .as(InvoiceDto.class);
    }

    /**
     * Finds an invoice by the number shown to the customer (INV-...).
     */
    @Step("[api] Найти счет по номеру {invoiceNumber}")
    public InvoiceDto getInvoiceByNumber(String invoiceNumber) {
        return raw.searchInvoicesRequest(invoiceNumber)
                .then()
                .statusCode(OK.value())
                .extract()
                .as(InvoicesPageDto.class)
                .getData().stream()
                .filter(invoice -> invoiceNumber.equals(invoice.getInvoiceNumber()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No invoice with number " + invoiceNumber));
    }

    /**
     * Status of the invoice PDF job. Toolshop answers 400 with NOT_INITIATED until the job
     * picks the invoice up, so 400 is a normal answer here, not an error.
     */
    @Step("[api] Получить статус PDF счета {invoiceNumber}")
    public String getInvoiceDocumentStatus(String invoiceNumber) {
        return raw.getInvoiceDocumentStatusRequest(invoiceNumber)
                .then()
                .statusCode(oneOf(OK.value(), BAD_REQUEST.value()))
                .extract()
                .as(InvoiceDocumentStatusDto.class)
                .getStatus();
    }

    @Step("[api] Скачать PDF счета {invoiceNumber}")
    public byte[] downloadInvoicePdf(String invoiceNumber) {
        return raw.getInvoicePdfRequest(invoiceNumber)
                .then()
                .statusCode(OK.value())
                .contentType(PDF_CONTENT_TYPE)
                .extract()
                .asByteArray();
    }

    /**
     * Requests an invoice PDF without expecting success, for access checks.
     */
    @Step("[api] Запросить PDF счета {invoiceNumber} и получить код ответа")
    public int getInvoicePdfResponseCode(String invoiceNumber) {
        return raw.getInvoicePdfRequest(invoiceNumber).statusCode();
    }
}
