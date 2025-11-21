package com.example.coursebooking.infrastructure.adapter.config;

import com.example.coursebooking.domain.exception.CourseDoesNotExistException;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;



@Configuration
public class KafkaErrorHandlingConfig {

    /**
     * Publie dans <topic>.DLT sur la même partition que le record d'origine.
     * Spring ajoutera automatiquement les headers DLT (original topic, partition, offset, exception, etc.).
     */
    @Bean
    DeadLetterPublishingRecoverer deadLetterPublishingRecoverer(KafkaTemplate<Object, Object> template) {
        return new DeadLetterPublishingRecoverer(
                template,
                (record, ex) -> new TopicPartition(record.topic() + ".DLT", record.partition())
        );
    }

    /**
     * - Pas de retry pour CourseDoesNotExistException (poison pill métier : course inexistant).
     * - Backoff exponentiel (3 tentatives) pour les autres exceptions (réseaux, etc.).
     */
    @Bean
    DefaultErrorHandler kafkaDefaultErrorHandler(DeadLetterPublishingRecoverer dltRecoverer) {
        var backoff = new ExponentialBackOffWithMaxRetries(3);
        backoff.setInitialInterval(200L);
        backoff.setMultiplier(2.0);
        backoff.setMaxInterval(2_000L);

        var handler = new DefaultErrorHandler(dltRecoverer, backoff);
        handler.addNotRetryableExceptions(CourseDoesNotExistException.class);
        return handler;
    }
}