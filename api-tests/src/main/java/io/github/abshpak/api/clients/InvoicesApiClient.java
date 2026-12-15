package io.github.abshpak.api.clients;

import io.github.abshpak.api.dto.InvoiceDto;
import io.github.abshpak.api.dto.InvoiceErrorsDto;
import io.github.abshpak.api.dto.InvoiceRequestDto;
import io.github.abshpak.api.raw.InvoicesApiRaw;
import io.qameta.allure.Step;
import lombok.RequiredArgsConstructor;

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
}
