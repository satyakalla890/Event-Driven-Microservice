package com.example.eventdriven.consumer;

import com.example.eventdriven.model.UserEvent;
import com.example.eventdriven.service.EventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class EventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(EventConsumer.class);

    private final EventService eventService;

    public EventConsumer(EventService eventService) {
        this.eventService = eventService;
    }

    @KafkaListener(topics = "${app.kafka.topic.user-activity}", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(UserEvent event) {
        try {
            logger.info("Received message from Kafka: {}", event);
            eventService.processEvent(event);
        } catch (Exception e) {
            logger.error("Error processing event: {}", event.getEventId(), e);
            // Graceful handling of consumer failures
        }
    }
}
