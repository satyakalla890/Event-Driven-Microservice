package com.example.eventdriven.service;

import com.example.eventdriven.model.UserEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EventService {

    private static final Logger logger = LoggerFactory.getLogger(EventService.class);

    // In-memory data structure for idempotency check and storage
    private final Map<String, UserEvent> processedEvents = new ConcurrentHashMap<>();

    public void processEvent(UserEvent event) {
        if (event == null || event.getEventId() == null) {
            logger.warn("Received malformed event: {}", event);
            return;
        }

        if (processedEvents.containsKey(event.getEventId())) {
            logger.info("Event with ID {} already processed. Skipping to ensure idempotency.", event.getEventId());
            return; // Idempotency: Ignore duplicate events
        }

        logger.info("Processing event - eventId: {}, userId: {}, eventType: {}", event.getEventId(), event.getUserId(), event.getEventType());
        
        // Store the event
        processedEvents.put(event.getEventId(), event);
    }

    public List<UserEvent> getProcessedEvents() {
        return new ArrayList<>(processedEvents.values());
    }
    
    public void clearProcessedEvents() {
        processedEvents.clear();
    }
}
