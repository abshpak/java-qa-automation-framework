package io.github.abshpak.kafka.db;

import io.qameta.allure.Step;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.support.DataAccessUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.Optional;

/**
 * Reads stored orders directly from the database of the accounting service.
 */
@RequiredArgsConstructor
public class AccountingDao {

    private static final String FIND_ITEMS_SQL = """
            SELECT order_id, product_id, quantity, item_cost_currency_code, item_cost_units, item_cost_nanos
            FROM accounting.orderitem
            WHERE order_id = ?
            """;

    private static final String FIND_SHIPPING_SQL = """
            SELECT order_id, shipping_tracking_id,
                   shipping_cost_currency_code, shipping_cost_units, shipping_cost_nanos,
                   street_address, city, state, country, zip_code
            FROM accounting.shipping
            WHERE order_id = ?
            """;

    private static final RowMapper<OrderItemEntity> ITEM_MAPPER = (rs, rowNum) -> new OrderItemEntity(
            rs.getString("order_id"),
            rs.getString("product_id"),
            rs.getInt("quantity"),
            rs.getString("item_cost_currency_code"),
            rs.getLong("item_cost_units"),
            rs.getInt("item_cost_nanos"));

    private static final RowMapper<ShippingEntity> SHIPPING_MAPPER = (rs, rowNum) -> new ShippingEntity(
            rs.getString("order_id"),
            rs.getString("shipping_tracking_id"),
            rs.getString("shipping_cost_currency_code"),
            rs.getLong("shipping_cost_units"),
            rs.getInt("shipping_cost_nanos"),
            rs.getString("street_address"),
            rs.getString("city"),
            rs.getString("state"),
            rs.getString("country"),
            rs.getString("zip_code"));

    private final JdbcTemplate jdbcTemplate;

    @Step("[db] Найти товары заказа {orderId}")
    public List<OrderItemEntity> findItems(String orderId) {
        return jdbcTemplate.query(FIND_ITEMS_SQL, ITEM_MAPPER, orderId);
    }

    @Step("[db] Найти доставку заказа {orderId}")
    public Optional<ShippingEntity> findShipping(String orderId) {
        var rows = jdbcTemplate.query(FIND_SHIPPING_SQL, SHIPPING_MAPPER, orderId);
        return Optional.ofNullable(DataAccessUtils.singleResult(rows));
    }
}
