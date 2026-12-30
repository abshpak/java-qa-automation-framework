package io.github.abshpak.api.raw;

import io.github.abshpak.api.dto.LoginRequestDto;
import io.github.abshpak.api.spec.ToolshopSpecProvider;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import lombok.RequiredArgsConstructor;

import static io.restassured.RestAssured.given;

@RequiredArgsConstructor
public class UsersApiRaw {

    private static final String LOGIN_PATH = "/users/login";
    private static final String CURRENT_USER_PATH = "/users/me";

    private final ToolshopSpecProvider spec;

    @Step("[api] Отправить запрос POST " + LOGIN_PATH)
    public Response postLoginRequest(LoginRequestDto body) {
        return given()
                .spec(spec.request())
                .body(body)
                .when()
                .post(LOGIN_PATH);
    }

    @Step("[api] Отправить запрос GET " + CURRENT_USER_PATH)
    public Response getCurrentUserRequest() {
        return given()
                .spec(spec.request())
                .when()
                .get(CURRENT_USER_PATH);
    }
}
