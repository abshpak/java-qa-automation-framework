package io.github.abshpak.api.db.repositories;

import io.github.abshpak.api.db.DbSettings;
import io.github.abshpak.api.db.JdbcTemplates;
import io.github.abshpak.api.db.dao.ProductsDao;

public class ToolshopRepository {

    private final ProductsDao products;

    public ToolshopRepository(DbSettings settings) {
        this.products = new ProductsDao(JdbcTemplates.create(settings));
    }

    public ProductsDao products() {
        return products;
    }
}
