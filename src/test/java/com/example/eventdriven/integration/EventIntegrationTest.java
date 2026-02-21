package com.example.eventdriven.integration;

import com.example.eventdriven.model.UserEvent;
import com.example.eventdriven.service.EventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EmbeddedKafka(partitions = 1, brokerProperties = { "listeners=PLAINTEXT://localhost:9092", "port=9092" })
@DirtiesContext
@ActiveProfiles("test")
class EventIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private EventService eventService;

    @BeforeEach
    void setUp() {
        eventService.clearProcessedEvents();
    }

    @Test
    void testEndToEndEventFlow() throws InterruptedException {
        // 1. Publish Event
        UserEvent requestEvent = UserEvent.builder()
                .userId("test-user")
                .eventType("LOGIN")
                .build();

        ResponseEntity<Map> response = restTemplate.postForEntity("/events/generate", requestEvent, Map.class);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());

        Map<String, String> body = response.getBody();
        assertNotNull(body);
        String eventId = body.get("eventId");
        assertNotNull(eventId);

        // 2. Wait for consumer to process message
        await().atMost(10, TimeUnit.SECONDS).until(() -> eventService.getProcessedEvents().size() == 1);

        // 3. Verify consumer has message
        ResponseEntity<UserEvent[]> processedEventsResponse = restTemplate.getForEntity("/events/processed",
                UserEvent[].class);
        assertEquals(HttpStatus.OK, processedEventsResponse.getStatusCode());

        UserEvent[] processedEvents = processedEventsResponse.getBody();
        assertNotNull(processedEvents);
        assertEquals(1, processedEvents.length);
        assertEquals(eventId, processedEvents[0].getEventId());
        assertEquals("test-user", processedEvents[0].getUserId());
        assertEquals("LOGIN", processedEvents[0].getEventType());
    }
}
