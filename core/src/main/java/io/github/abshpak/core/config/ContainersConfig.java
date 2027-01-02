package io.github.abshpak.core.config;

import org.aeonbits.owner.Config;

@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
        "system:properties",
        "classpath:containers.properties"
})
public interface ContainersConfig extends Config {

    String MARIADB_IMAGE_KEY = "containers.mariadb.image";
    String WIREMOCK_IMAGE_KEY = "containers.wiremock.image";
    String POSTGRES_IMAGE_KEY = "containers.postgres.image";
    String PRODUCT_CATALOG_IMAGE_KEY = "containers.product-catalog.image";
    String KAFKA_IMAGE_KEY = "containers.kafka.image";
    String ACCOUNTING_IMAGE_KEY = "containers.accounting.image";

    @Key(MARIADB_IMAGE_KEY)
    String mariadbImage();

    @Key(WIREMOCK_IMAGE_KEY)
    String wiremockImage();

    @Key(POSTGRES_IMAGE_KEY)
    String postgresImage();

    @Key(PRODUCT_CATALOG_IMAGE_KEY)
    String productCatalogImage();

    @Key(KAFKA_IMAGE_KEY)
    String kafkaImage();

    @Key(ACCOUNTING_IMAGE_KEY)
    String accountingImage();
}
