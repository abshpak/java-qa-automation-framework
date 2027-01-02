package io.github.abshpak.kafka.containers;

import io.github.abshpak.core.config.ContainersConfig;
import org.aeonbits.owner.ConfigFactory;
import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.lifecycle.Startable;
import org.testcontainers.lifecycle.Startables;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.util.List;
import java.util.Map;

/**
 * Disposable environment: the accounting service with its own Kafka and PostgreSQL.
 * <p>
 * The service reads orders from Kafka and stores them in the database. It has no API,
 * so tests send messages to the topic and check the result in the database.
 */
public class AccountingStand implements Startable {

    public static final String ORDERS_TOPIC = "orders";

    private static final String KAFKA_INTERNAL_ADDRESS = "kafka:19092";
    private static final String DB_ALIAS = "accounting-db";
    private static final String DB_SCRIPT = "db/accounting.sql";
    private static final String DB_CONNECTION_TEMPLATE = "Host=%s;Username=%s;Password=%s;Database=%s";
    private static final String SERVICE_STARTED_LOG = ".*Application started.*";
    private static final String NO_EXPORTER = "none";
    private static final int PARTITIONS = 1;
    private static final short REPLICATION_FACTOR = 1;

    private final Network network = Network.newNetwork();
    private final PostgreSQLContainer database;
    private final KafkaContainer kafka;
    private final GenericContainer<?> accounting;

    public AccountingStand() {
        var config = ConfigFactory.create(ContainersConfig.class);
        this.database = new PostgreSQLContainer(config.postgresImage())
                .withNetwork(network)
                .withNetworkAliases(DB_ALIAS)
                .withInitScript(DB_SCRIPT);
        this.kafka = new KafkaContainer(config.kafkaImage())
                .withNetwork(network)
                .withListener(KAFKA_INTERNAL_ADDRESS);
        this.accounting = new GenericContainer<>(DockerImageName.parse(config.accountingImage()))
                .withNetwork(network)
                .withEnv("KAFKA_ADDR", KAFKA_INTERNAL_ADDRESS)
                .withEnv("DB_CONNECTION_STRING", connectionString())
                // There is no telemetry collector in the stand
                .withEnv("OTEL_TRACES_EXPORTER", NO_EXPORTER)
                .withEnv("OTEL_METRICS_EXPORTER", NO_EXPORTER)
                .withEnv("OTEL_LOGS_EXPORTER", NO_EXPORTER)
                .waitingFor(Wait.forLogMessage(SERVICE_STARTED_LOG, 1));
    }

    @Override
    public void start() {
        Startables.deepStart(database, kafka).join();
        // The topic must exist before the service subscribes, otherwise it may notice the topic much later
        createOrdersTopic();
        accounting.start();
    }

    @Override
    public void stop() {
        accounting.stop();
        kafka.stop();
        database.stop();
        network.close();
    }

    public String bootstrapServers() {
        return kafka.getBootstrapServers();
    }

    /**
     * Direct access to the database of the service, the only place where its results are visible.
     */
    public JdbcTemplate jdbcTemplate() {
        return new JdbcTemplate(new DriverManagerDataSource(
                database.getJdbcUrl(), database.getUsername(), database.getPassword()));
    }

    private void createOrdersTopic() {
        try (var admin = Admin.create(Map.of(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers()))) {
            admin.createTopics(List.of(new NewTopic(ORDERS_TOPIC, PARTITIONS, REPLICATION_FACTOR)))
                    .all()
                    .toCompletionStage()
                    .toCompletableFuture()
                    .join();
        }
    }

    private String connectionString() {
        return DB_CONNECTION_TEMPLATE.formatted(
                DB_ALIAS, database.getUsername(), database.getPassword(), database.getDatabaseName());
    }
}
