package io.github.abshpak.api.clients;

import io.github.abshpak.api.dto.ErrorDto;
import io.github.abshpak.api.dto.LoginRequestDto;
import io.github.abshpak.api.dto.TokenDto;
import io.github.abshpak.api.dto.UserDto;
import io.github.abshpak.api.raw.UsersApiRaw;
import io.qameta.allure.Step;
import lombok.RequiredArgsConstructor;

import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@RequiredArgsConstructor
public class UsersApiClient {

    private final UsersApiRaw raw;

    @Step("[api] Войти как {request.email}")
    public TokenDto login(LoginRequestDto request) {
        return raw.postLoginRequest(request)
                .then()
                .statusCode(OK.value())
                .extract()
                .as(TokenDto.class);
    }

    @Step("[api] Войти как {request.email} и получить отказ")
    public ErrorDto loginUnauthorized(LoginRequestDto request) {
        return raw.postLoginRequest(request)
                .then()
                .statusCode(UNAUTHORIZED.value())
                .extract()
                .as(ErrorDto.class);
    }

    @Step("[api] Получить профиль текущего пользователя")
    public UserDto getCurrentUser() {
        return raw.getCurrentUserRequest()
                .then()
                .statusCode(OK.value())
                .extract()
                .as(UserDto.class);
    }

    @Step("[api] Запросить профиль и получить отказ")
    public ErrorDto getCurrentUserUnauthorized() {
        return raw.getCurrentUserRequest()
                .then()
                .statusCode(UNAUTHORIZED.value())
                .extract()
                .as(ErrorDto.class);
    }
}
