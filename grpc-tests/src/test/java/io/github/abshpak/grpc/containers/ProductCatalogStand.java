package io.github.abshpak.grpc.containers;

import com.github.dockerjava.api.model.HealthCheck;
import io.github.abshpak.core.config.ContainersConfig;
import org.aeonbits.owner.ConfigFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.lifecycle.Startable;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.List;

/**
 * Disposable environment: the product catalog service with its own PostgreSQL database.
 * <p>
 * Both containers share a private Docker network, where the service finds the database by its alias.
 */
public class ProductCatalogStand implements Startable {

    private static final int GRPC_PORT = 3550;
    private static final String DB_ALIAS = "catalog-db";
    private static final String DB_SCRIPT = "db/catalog.sql";
    private static final String DB_CONNECTION_TEMPLATE = "postgres://%s:%s@%s/%s?sslmode=disable";
    private static final int HEALTH_CHECK_RETRIES = 30;

    private final Network network = Network.newNetwork();
    private final PostgreSQLContainer database;
    private final GenericContainer<?> catalog;

    public ProductCatalogStand() {
        var config = ConfigFactory.create(ContainersConfig.class);
        this.database = new PostgreSQLContainer(config.postgresImage())
                .withNetwork(network)
                .withNetworkAliases(DB_ALIAS)
                .withInitScript(DB_SCRIPT);
        this.catalog = new GenericContainer<>(DockerImageName.parse(config.productCatalogImage()))
                .withNetwork(network)
                .dependsOn(database)
                .withExposedPorts(GRPC_PORT)
                .withEnv("PRODUCT_CATALOG_PORT", String.valueOf(GRPC_PORT))
                .withEnv("DB_CONNECTION_STRING", connectionString())
                // The service reads feature flags; this provider lets it work without a flag server
                .withEnv("FLAGD_PROTOCOL", "ofrep")
                .withCreateContainerCmdModifier(command -> command.withHealthcheck(grpcHealthCheck()))
                .waitingFor(Wait.forHealthcheck());
    }

    @Override
    public void start() {
        catalog.start();
    }

    @Override
    public void stop() {
        catalog.stop();
        database.stop();
        network.close();
    }

    public String host() {
        return catalog.getHost();
    }

    public int port() {
        return catalog.getMappedPort(GRPC_PORT);
    }

    /**
     * Direct access to the database of the service, to compare its answers with the stored data.
     */
    public JdbcTemplate jdbcTemplate() {
        return new JdbcTemplate(new DriverManagerDataSource(
                database.getJdbcUrl(), database.getUsername(), database.getPassword()));
    }

    private String connectionString() {
        return DB_CONNECTION_TEMPLATE.formatted(
                database.getUsername(), database.getPassword(), DB_ALIAS, database.getDatabaseName());
    }

    // The image has no shell, so readiness is checked with the health probe it ships with
    private static HealthCheck grpcHealthCheck() {
        return new HealthCheck()
                .withTest(List.of("CMD", "/bin/grpc_health_probe", "-addr=:" + GRPC_PORT))
                .withInterval(Duration.ofSeconds(1).toNanos())
                .withRetries(HEALTH_CHECK_RETRIES);
    }
}
