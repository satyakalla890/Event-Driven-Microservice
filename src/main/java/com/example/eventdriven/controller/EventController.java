package com.example.eventdriven.controller;

import com.example.eventdriven.model.UserEvent;
import com.example.eventdriven.producer.EventProducer;
import com.example.eventdriven.service.EventService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventProducer eventProducer;
    private final EventService eventService;

    public EventController(EventProducer eventProducer, EventService eventService) {
        this.eventProducer = eventProducer;
        this.eventService = eventService;
    }

    @PostMapping("/generate")
    public ResponseEntity<Map<String, String>> generateEvent(@RequestBody UserEvent requestEvent) {
        if (requestEvent.getUserId() == null || requestEvent.getUserId().isEmpty() ||
                requestEvent.getEventType() == null || requestEvent.getEventType().isEmpty()) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "userId and eventType are required");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        String eventId = UUID.randomUUID().toString();
        String timestamp = DateTimeFormatter.ISO_INSTANT.format(Instant.now().atOffset(ZoneOffset.UTC));

        UserEvent event = UserEvent.builder()
                .eventId(eventId)
                .userId(requestEvent.getUserId())
                .eventType(requestEvent.getEventType())
                .timestamp(timestamp)
                .payload(requestEvent.getPayload())
                .build();

        try {
            eventProducer.publishEvent(event);
            Map<String, String> response = new HashMap<>();
            response.put("eventId", eventId);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to publish event");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/processed")
    public ResponseEntity<List<UserEvent>> getProcessedEvents() {
        return ResponseEntity.ok(eventService.getProcessedEvents());
    }
}
