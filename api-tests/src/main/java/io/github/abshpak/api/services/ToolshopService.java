package io.github.abshpak.api.services;

import io.github.abshpak.api.clients.BrandsApiClient;
import io.github.abshpak.api.clients.ProductsApiClient;
import io.github.abshpak.api.clients.UsersApiClient;
import io.github.abshpak.api.db.DbSettings;
import io.github.abshpak.api.db.repositories.ToolshopRepository;
import io.github.abshpak.api.raw.BrandsApiRaw;
import io.github.abshpak.api.raw.ProductsApiRaw;
import io.github.abshpak.api.raw.UsersApiRaw;
import io.github.abshpak.api.spec.ApiSettings;
import io.github.abshpak.api.spec.ToolshopSpecProvider;
import io.github.abshpak.core.config.ProjectConfig;
import org.aeonbits.owner.ConfigFactory;

public class ToolshopService {

    private final ProjectConfig config;
    private final ToolshopSpecProvider spec;
    private final ProductsApiClient products;
    private final UsersApiClient users;
    private final BrandsApiClient brands;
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
    }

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

    public ToolshopRepository db() {
        if (db == null) {
            db = new ToolshopRepository(DbSettings.from(config));
        }
        return db;
    }
}
