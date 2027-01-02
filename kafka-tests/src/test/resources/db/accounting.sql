CREATE SCHEMA accounting;

CREATE TABLE accounting."order"
(
    order_id TEXT PRIMARY KEY
);

CREATE TABLE accounting.shipping
(
    shipping_tracking_id        TEXT PRIMARY KEY,
    shipping_cost_currency_code TEXT   NOT NULL,
    shipping_cost_units         BIGINT NOT NULL,
    shipping_cost_nanos         INT    NOT NULL,
    street_address              TEXT,
    city                        TEXT,
    state                       TEXT,
    country                     TEXT,
    zip_code                    TEXT,
    order_id                    TEXT   NOT NULL REFERENCES accounting."order" (order_id)
);

CREATE TABLE accounting.orderitem
(
    item_cost_currency_code TEXT   NOT NULL,
    item_cost_units         BIGINT NOT NULL,
    item_cost_nanos         INT    NOT NULL,
    product_id              TEXT   NOT NULL,
    quantity                INT    NOT NULL,
    order_id                TEXT   NOT NULL REFERENCES accounting."order" (order_id),
    PRIMARY KEY (order_id, product_id)
);
