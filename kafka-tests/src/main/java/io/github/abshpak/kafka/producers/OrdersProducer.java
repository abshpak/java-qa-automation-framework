package io.github.abshpak.kafka.producers;

import io.github.abshpak.kafka.contract.OrderResult;
import io.qameta.allure.Allure;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.apache.kafka.common.serialization.StringSerializer;

import java.util.Map;
import java.util.concurrent.ExecutionException;

import static io.qameta.allure.model.Parameter.Mode.HIDDEN;

/**
 * Sends orders to Kafka the way the checkout service of the shop does.
 */
public class OrdersProducer implements AutoCloseable {

    private final Producer<String, byte[]> producer;
    private final String topic;

    public OrdersProducer(String bootstrapServers, String topic) {
        Map<String, Object> config = Map.of(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        this.producer = new KafkaProducer<>(config, new StringSerializer(), new ByteArraySerializer());
        this.topic = topic;
    }

    @Step("[kafka] Отправить заказ")
    public void sendOrder(@Param(mode = HIDDEN) OrderResult order) {
        Allure.attachment("Заказ", order.toString());
        send(order.getOrderId(), order.toByteArray());
    }

    /**
     * Sends bytes as they are, without the contract, to check how the service handles broken messages.
     */
    @Step("[kafka] Отправить битое сообщение")
    public void sendBrokenMessage(@Param(mode = HIDDEN) byte[] message) {
        send(null, message);
    }

    @Override
    public void close() {
        producer.close();
    }

    private void send(String key, byte[] message) {
        try {
            // send() only puts the message into a local buffer, get() waits until Kafka confirms it
            producer.send(new ProducerRecord<>(topic, key, message)).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while sending a message to " + topic, e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Kafka did not accept a message for " + topic, e);
        }
    }
}
