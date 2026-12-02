package io.github.abshpak.api.db;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/**
 * The single place where the framework creates JDBC connections.
 * Change the connection strategy here, for example to add a connection pool.
 */
public final class JdbcTemplates {

    private JdbcTemplates() {
    }

    public static JdbcTemplate create(DbSettings settings) {
        var dataSource = new DriverManagerDataSource(settings.url(), settings.username(), settings.password());
        return new JdbcTemplate(dataSource);
    }
}
