package com.example.eventdriven.producer;

import com.example.eventdriven.model.UserEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventProducerTest {

    @Mock
    private KafkaTemplate<String, UserEvent> kafkaTemplate;

    private EventProducer eventProducer;

    @Captor
    private ArgumentCaptor<UserEvent> eventCaptor;

    @BeforeEach
    void setUp() {
        eventProducer = new EventProducer(kafkaTemplate);
        ReflectionTestUtils.setField(eventProducer, "topicName", "test-topic");
    }

    @Test
    void testPublishEvent_Success() {
        UserEvent event = UserEvent.builder()
                .eventId("test-id")
                .userId("test-user")
                .eventType("LOGIN")
                .build();

        CompletableFuture<SendResult<String, UserEvent>> future = new CompletableFuture<>();
        when(kafkaTemplate.send(eq("test-topic"), eq("test-id"), any(UserEvent.class))).thenReturn(future);

        eventProducer.publishEvent(event);

        verify(kafkaTemplate).send(eq("test-topic"), eq("test-id"), eventCaptor.capture());
        assertEquals("test-user", eventCaptor.getValue().getUserId());
    }
}
