package io.github.abshpak.grpc.db;

import io.qameta.allure.Step;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.support.DataAccessUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.Optional;

/**
 * Reads products directly from the database of the catalog service.
 */
@RequiredArgsConstructor
public class CatalogProductsDao {

    private static final String FIND_BY_ID_SQL = """
            SELECT id, name, description, price_currency_code, price_units, price_nanos
            FROM catalog.products
            WHERE id = ?
            """;

    private static final RowMapper<CatalogProductEntity> ROW_MAPPER = (rs, rowNum) -> new CatalogProductEntity(
            rs.getString("id"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getString("price_currency_code"),
            rs.getLong("price_units"),
            rs.getInt("price_nanos"));

    private final JdbcTemplate jdbcTemplate;

    /**
     * Finds a product by id.
     *
     * @return the product, or an empty {@link Optional} if there is no such id
     */
    @Step("[db] Найти товар по id = {id}")
    public Optional<CatalogProductEntity> findById(String id) {
        var rows = jdbcTemplate.query(FIND_BY_ID_SQL, ROW_MAPPER, id);
        return Optional.ofNullable(DataAccessUtils.singleResult(rows));
    }
}
