package io.github.abshpak.api.clients.support;

import io.github.abshpak.api.clients.ProductsApiClient;
import io.github.abshpak.api.raw.ProductsApiRaw;
import io.github.abshpak.api.spec.ApiSettings;
import io.github.abshpak.api.spec.ToolshopSpecProvider;

import java.time.Duration;

/**
 * Products API client pointed at a stub server instead of the Toolshop stand.
 */
public final class ProductsClients {

    private ProductsClients() {
    }

    public static ProductsApiClient forStub(String baseUrl, Duration timeout) {
        var settings = new ApiSettings(baseUrl, timeout);
        return new ProductsApiClient(new ProductsApiRaw(new ToolshopSpecProvider(settings)));
    }
}
