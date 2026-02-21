package com.example.eventdriven.service;

import com.example.eventdriven.model.UserEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventServiceTest {

    private EventService eventService;

    @BeforeEach
    void setUp() {
        eventService = new EventService();
    }

    @Test
    void testProcessEvent_Success() {
        UserEvent event = createEvent("user1", "LOGIN");
        eventService.processEvent(event);

        List<UserEvent> processed = eventService.getProcessedEvents();
        assertEquals(1, processed.size());
        assertEquals(event.getEventId(), processed.get(0).getEventId());
    }

    @Test
    void testProcessEvent_Idempotency() {
        UserEvent event = createEvent("user1", "LOGIN");

        // Process same event twice
        eventService.processEvent(event);
        eventService.processEvent(event);

        List<UserEvent> processed = eventService.getProcessedEvents();
        assertEquals(1, processed.size(), "Idempotency failed: processed same event twice");
    }

    @Test
    void testProcessEvent_NullEvent() {
        eventService.processEvent(null);
        assertTrue(eventService.getProcessedEvents().isEmpty());
    }

    private UserEvent createEvent(String userId, String eventType) {
        return UserEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .userId(userId)
                .eventType(eventType)
                .timestamp("2023-10-27T10:00:00Z")
                .build();
    }
}
