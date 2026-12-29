CREATE SCHEMA catalog;

CREATE TABLE catalog.products
(
    id                  TEXT PRIMARY KEY,
    name                TEXT   NOT NULL,
    description         TEXT,
    picture             TEXT,
    price_currency_code TEXT   NOT NULL,
    price_units         BIGINT NOT NULL,
    price_nanos         INT    NOT NULL,
    categories          TEXT
);

INSERT INTO catalog.products (id, name, description, picture, price_currency_code, price_units, price_nanos, categories)
VALUES ('telescope-id', 'Test Telescope', 'Shows distant planets', 'telescope.jpg', 'USD', 101, 960000000,
        'telescopes'),
       ('binoculars-id', 'Test Binoculars', 'Good for hiking', 'binoculars.jpg', 'USD', 209, 950000000, 'binoculars'),
       ('flashlight-id', 'Test Flashlight', 'Red light for night walks', 'flashlight.jpg', 'USD', 57, 80000000,
        'accessories,flashlights');
