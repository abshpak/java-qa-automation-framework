package io.github.abshpak.api.db.repositories;

import io.github.abshpak.api.db.DbSettings;
import io.github.abshpak.api.db.JdbcTemplates;
import io.github.abshpak.api.db.dao.DownloadsDao;
import io.github.abshpak.api.db.dao.ProductsDao;

public class ToolshopRepository {

    private final ProductsDao products;
    private final DownloadsDao downloads;

    public ToolshopRepository(DbSettings settings) {
        var jdbcTemplate = JdbcTemplates.create(settings);
        this.products = new ProductsDao(jdbcTemplate);
        this.downloads = new DownloadsDao(jdbcTemplate);
    }

    public ProductsDao products() {
        return products;
    }

    public DownloadsDao downloads() {
        return downloads;
    }
}
