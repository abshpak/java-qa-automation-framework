package io.github.abshpak.api;

import io.github.abshpak.api.dto.LoginRequestDto;
import io.github.abshpak.api.services.ToolshopService;

import static io.github.abshpak.api.data.UsersTestData.registeredAdmin;
import static io.github.abshpak.api.data.UsersTestData.registeredCustomer;

/**
 * Base class for API tests that work through {@link ToolshopService}.
 * Holds only shared setup: an anonymous service and login helpers.
 */
public abstract class BaseApiTest {

    protected final ToolshopService toolshop = new ToolshopService();

    /**
     * Logs in as the admin from the environment settings.
     *
     * @return a service that sends the admin token
     */
    protected ToolshopService asAdmin() {
        return loggedInAs(registeredAdmin());
    }

    /**
     * Logs in as the customer from the environment settings.
     *
     * @return a service that sends the customer token
     */
    protected ToolshopService asCustomer() {
        return loggedInAs(registeredCustomer());
    }

    private ToolshopService loggedInAs(LoginRequestDto credentials) {
        var token = toolshop.users().login(credentials).getAccessToken();
        return toolshop.withToken(token);
    }
}
