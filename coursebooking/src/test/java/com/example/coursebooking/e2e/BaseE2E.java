package com.example.coursebooking.e2e;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.TestPropertySource;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EmbeddedKafka(partitions = 2, topics = {"course-booking", "course-booking-response", "course-booking.DLT"})
@TestPropertySource(properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer",
        "spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JsonSerializer",
        "spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer",
        "spring.kafka.consumer.value-deserializer=org.springframework.kafka.support.serializer.JsonDeserializer",
        "spring.kafka.consumer.properties.spring.json.trusted.packages=*",
        "spring.main.allow-circular-references=true"
})
public abstract class BaseE2E {
    protected static final Duration KAFKA_TIMEOUT = Duration.ofSeconds(10);

    @Autowired
    protected EmbeddedKafkaBroker embeddedKafka;

    /**
     * Crée des HttpHeaders avec Content-Type: application/json
     */
    protected HttpHeaders jsonHeaders() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }

    /**
     * Crée un consumer Kafka pour un type de message donné
     */
    protected <T> Consumer<String, T> buildConsumer(String groupId, Class<T> valueType) {
        Map<String, Object> props = KafkaTestUtils.consumerProps(groupId, "true", embeddedKafka);
        props.put("auto.offset.reset", "earliest");

        JsonDeserializer<T> valueDeserializer = new JsonDeserializer<>(valueType, false);
        valueDeserializer.addTrustedPackages("*");

        return new DefaultKafkaConsumerFactory<>(
                props,
                new StringDeserializer(),
                valueDeserializer
        ).createConsumer();
    }

    /**
     * Vide un topic de tous ses messages résiduels
     */
    protected <T> void drainTopic(Consumer<String, T> consumer) {
        ConsumerRecords<String, T> records;
        do {
            records = consumer.poll(Duration.ofMillis(100));
        } while (!records.isEmpty());
    }

    /**
     * Attend et récupère un message spécifique dans un topic Kafka
     *
     * @param consumer    Le consumer Kafka
     * @param expectedId  L'ID attendu du message
     * @param idExtractor Fonction pour extraire l'ID du message
     * @param timeout     Timeout d'attente
     * @return Le message trouvé
     * @throws AssertionError si le message n'est pas trouvé dans le délai
     */
    protected <T> T waitForSpecificMessage(
            Consumer<String, T> consumer,
            UUID expectedId,
            Function<T, UUID> idExtractor,
            Duration timeout) {

        long deadline = System.currentTimeMillis() + timeout.toMillis();

        while (System.currentTimeMillis() < deadline) {
            ConsumerRecords<String, T> records = consumer.poll(Duration.ofMillis(500));

            for (ConsumerRecord<String, T> record : records) {
                if (record.value() != null &&
                        idExtractor.apply(record.value()).equals(expectedId)) {
                    return record.value();
                }
                // Ignorer les messages qui ne correspondent pas (autres tests)
            }
        }

        throw new AssertionError(
                "Timeout waiting for message with id=" + expectedId +
                        " after " + timeout.toSeconds() + "s"
        );
    }

    /**
     * Variante de waitForSpecificMessage qui retourne aussi le ConsumerRecord
     * (utile pour accéder aux headers Kafka, comme dans le test DLT)
     */
    protected <T> ConsumerRecord<String, T> waitForSpecificRecord(
            Consumer<String, T> consumer,
            UUID expectedId,
            Function<T, UUID> idExtractor,
            Duration timeout) {

        long deadline = System.currentTimeMillis() + timeout.toMillis();

        while (System.currentTimeMillis() < deadline) {
            ConsumerRecords<String, T> records = consumer.poll(Duration.ofMillis(500));

            for (ConsumerRecord<String, T> record : records) {
                if (record.value() != null &&
                        idExtractor.apply(record.value()).equals(expectedId)) {
                    return record;
                }
            }
        }

        throw new AssertionError(
                "Timeout waiting for record with id=" + expectedId +
                        " after " + timeout.toSeconds() + "s"
        );
    }

}