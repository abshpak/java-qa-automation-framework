package io.github.abshpak.api;

import io.github.abshpak.api.dto.LoginRequestDto;
import io.github.abshpak.api.services.ToolshopService;

import static io.github.abshpak.api.data.UsersTestData.registeredAdmin;
import static io.github.abshpak.api.data.UsersTestData.registeredCustomer;

public abstract class BaseApiTest {

    protected final ToolshopService toolshop = new ToolshopService();

    protected ToolshopService asAdmin() {
        return loggedInAs(registeredAdmin());
    }

    protected ToolshopService asCustomer() {
        return loggedInAs(registeredCustomer());
    }

    private ToolshopService loggedInAs(LoginRequestDto credentials) {
        var token = toolshop.users().login(credentials).getAccessToken();
        return toolshop.withToken(token);
    }
}
