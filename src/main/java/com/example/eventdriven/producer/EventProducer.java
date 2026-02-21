package com.example.eventdriven.producer;

import com.example.eventdriven.model.UserEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class EventProducer {

    private static final Logger logger = LoggerFactory.getLogger(EventProducer.class);

    private final KafkaTemplate<String, UserEvent> kafkaTemplate;
    
    @Value("${app.kafka.topic.user-activity}")
    private String topicName;

    public EventProducer(KafkaTemplate<String, UserEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishEvent(UserEvent event) {
        logger.info("Publishing event to topic '{}': {}", topicName, event);
        CompletableFuture<SendResult<String, UserEvent>> future = kafkaTemplate.send(topicName, event.getEventId(), event);
        
        future.whenComplete((result, ex) -> {
            if (ex == null) {
                logger.info("Successfully sent event with ID: {} with offset: {}", event.getEventId(), result.getRecordMetadata().offset());
            } else {
                logger.error("Failed to send event with ID: {}", event.getEventId(), ex);
            }
        });
    }
}
