package io.github.abshpak.api.clients;

import io.github.abshpak.api.dto.BrandDto;
import io.github.abshpak.api.dto.BrandErrorsDto;
import io.github.abshpak.api.dto.BrandRequestDto;
import io.github.abshpak.api.dto.ErrorDto;
import io.github.abshpak.api.dto.SuccessDto;
import io.github.abshpak.api.raw.BrandsApiRaw;
import io.qameta.allure.Step;
import lombok.RequiredArgsConstructor;

import java.util.List;

import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.NO_CONTENT;
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_CONTENT;

@RequiredArgsConstructor
public class BrandsApiClient {

    private final BrandsApiRaw raw;

    @Step("[api] Создать бренд \"{request.name}\"")
    public BrandDto createBrand(BrandRequestDto request) {
        return raw.postBrandRequest(request)
                .then()
                .statusCode(CREATED.value())
                .extract()
                .as(BrandDto.class);
    }

    @Step("[api] Создать бренд со slug \"{request.slug}\" и получить конфликт")
    public BrandErrorsDto createBrandConflict(BrandRequestDto request) {
        return raw.postBrandRequest(request)
                .then()
                .statusCode(CONFLICT.value())
                .extract()
                .as(BrandErrorsDto.class);
    }

    @Step("[api] Создать бренд с неверными данными и получить ошибки проверки")
    public BrandErrorsDto createBrandUnprocessable(BrandRequestDto request) {
        return raw.postBrandRequest(request)
                .then()
                .statusCode(UNPROCESSABLE_CONTENT.value())
                .extract()
                .as(BrandErrorsDto.class);
    }

    @Step("[api] Получить все бренды")
    public List<BrandDto> getBrands() {
        var brands = raw.getBrandsRequest()
                .then()
                .statusCode(OK.value())
                .extract()
                .as(BrandDto[].class);
        return List.of(brands);
    }

    @Step("[api] Получить бренд {brandId}")
    public BrandDto getBrand(String brandId) {
        return raw.getBrandRequest(brandId)
                .then()
                .statusCode(OK.value())
                .extract()
                .as(BrandDto.class);
    }

    @Step("[api] Запросить бренд {brandId} и получить \"не найден\"")
    public ErrorDto getMissingBrand(String brandId) {
        return raw.getBrandRequest(brandId)
                .then()
                .statusCode(NOT_FOUND.value())
                .extract()
                .as(ErrorDto.class);
    }

    @Step("[api] Изменить бренд {brandId}")
    public SuccessDto updateBrand(String brandId, BrandRequestDto request) {
        return raw.putBrandRequest(brandId, request)
                .then()
                .statusCode(OK.value())
                .extract()
                .as(SuccessDto.class);
    }

    @Step("[api] Удалить бренд {brandId}")
    public void deleteBrand(String brandId) {
        raw.deleteBrandRequest(brandId)
                .then()
                .statusCode(NO_CONTENT.value());
    }

    @Step("[api] Удалить бренд {brandId} без авторизации и получить отказ")
    public ErrorDto deleteBrandUnauthorized(String brandId) {
        return raw.deleteBrandRequest(brandId)
                .then()
                .statusCode(UNAUTHORIZED.value())
                .extract()
                .as(ErrorDto.class);
    }

    @Step("[api] Удалить бренд {brandId} без прав и получить запрет")
    public ErrorDto deleteBrandForbidden(String brandId) {
        return raw.deleteBrandRequest(brandId)
                .then()
                .statusCode(FORBIDDEN.value())
                .extract()
                .as(ErrorDto.class);
    }
}
