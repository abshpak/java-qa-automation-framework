package io.github.abshpak.api.services;

import io.github.abshpak.api.clients.BrandsApiClient;
import io.github.abshpak.api.clients.CartsApiClient;
import io.github.abshpak.api.clients.InvoicesApiClient;
import io.github.abshpak.api.clients.ProductsApiClient;
import io.github.abshpak.api.clients.UsersApiClient;
import io.github.abshpak.api.db.DbSettings;
import io.github.abshpak.api.db.repositories.ToolshopRepository;
import io.github.abshpak.api.raw.BrandsApiRaw;
import io.github.abshpak.api.raw.CartsApiRaw;
import io.github.abshpak.api.raw.InvoicesApiRaw;
import io.github.abshpak.api.raw.ProductsApiRaw;
import io.github.abshpak.api.raw.UsersApiRaw;
import io.github.abshpak.api.spec.ApiSettings;
import io.github.abshpak.api.spec.ToolshopSpecProvider;
import io.github.abshpak.core.config.ProjectConfig;
import org.aeonbits.owner.ConfigFactory;

/**
 * Entry point to the Toolshop API and database for tests.
 * <p>
 * An instance is immutable: {@link #withToken(String)} returns a new service
 * whose clients send the token, while the original stays anonymous.
 */
public class ToolshopService {

    private final ProjectConfig config;
    private final ToolshopSpecProvider spec;
    private final ProductsApiClient products;
    private final UsersApiClient users;
    private final BrandsApiClient brands;
    private final CartsApiClient carts;
    private final InvoicesApiClient invoices;
    private ToolshopRepository db;

    public ToolshopService() {
        this(ConfigFactory.create(ProjectConfig.class));
    }

    private ToolshopService(ProjectConfig config) {
        this(config, new ToolshopSpecProvider(ApiSettings.from(config)));
    }

    private ToolshopService(ProjectConfig config, ToolshopSpecProvider spec) {
        this.config = config;
        this.spec = spec;
        this.products = new ProductsApiClient(new ProductsApiRaw(spec));
        this.users = new UsersApiClient(new UsersApiRaw(spec));
        this.brands = new BrandsApiClient(new BrandsApiRaw(spec));
        this.carts = new CartsApiClient(new CartsApiRaw(spec));
        this.invoices = new InvoicesApiClient(new InvoicesApiRaw(spec));
    }

    /**
     * Returns a copy of this service whose API clients send
     * {@code Authorization: Bearer <token>} with every request.
     */
    public ToolshopService withToken(String token) {
        return new ToolshopService(config, spec.withToken(token));
    }

    public ProductsApiClient products() {
        return products;
    }

    public UsersApiClient users() {
        return users;
    }

    public BrandsApiClient brands() {
        return brands;
    }

    public CartsApiClient carts() {
        return carts;
    }

    public InvoicesApiClient invoices() {
        return invoices;
    }

    /**
     * Returns the repository for the Toolshop database. The connection is created
     * lazily on the first call, so environments without database access
     * (such as {@code public}) never try to connect.
     */
    public ToolshopRepository db() {
        if (db == null) {
            db = new ToolshopRepository(DbSettings.from(config));
        }
        return db;
    }
}
