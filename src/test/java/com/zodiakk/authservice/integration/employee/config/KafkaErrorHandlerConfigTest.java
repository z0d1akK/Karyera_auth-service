package com.zodiakk.authservice.integration.employee.config;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.MessageListenerContainer;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KafkaErrorHandlerConfigTest {

    @Test
    @DisplayName("domain IllegalStateException is sent to DLT without retrying")
    void illegalStateIsNotRetried() {
        @SuppressWarnings("unchecked")
        KafkaTemplate<String, String> template = mock(KafkaTemplate.class);
        when(template.send(anyString(), anyInt(), any(), any()))
                .thenReturn(CompletableFuture.completedFuture(null));

        DefaultErrorHandler handler = new KafkaErrorHandlerConfig().kafkaErrorHandler(template);
        AtomicInteger retries = new AtomicInteger();
        handler.setRetryListeners((record, exception, deliveryAttempt) -> retries.incrementAndGet());

        ConsumerRecord<String, String> record = new ConsumerRecord<>("employee-account-events", 0, 1L, "key", "value");
        @SuppressWarnings("unchecked")
        Consumer<String, String> consumer = mock(Consumer.class);

        handler.handleRemaining(
                new IllegalStateException("unlink failed"),
                List.of(record),
                consumer,
                mock(MessageListenerContainer.class)
        );

        assertThat(retries.get()).isLessThanOrEqualTo(1);
        verify(template, times(1)).send(any(ProducerRecord.class));
    }
}
