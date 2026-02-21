package com.example.eventdriven.controller;

import com.example.eventdriven.model.UserEvent;
import com.example.eventdriven.producer.EventProducer;
import com.example.eventdriven.service.EventService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EventController.class)
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EventProducer eventProducer;

    @MockBean
    private EventService eventService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void generateEvent_Success() throws Exception {
        UserEvent requestEvent = UserEvent.builder()
                .userId("user123")
                .eventType("LOGIN")
                .build();

        doNothing().when(eventProducer).publishEvent(any(UserEvent.class));

        mockMvc.perform(post("/events/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestEvent)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.eventId").exists());
    }

    @Test
    void generateEvent_BadRequest_MissingUserId() throws Exception {
        UserEvent requestEvent = UserEvent.builder()
                .eventType("LOGIN")
                .build();

        mockMvc.perform(post("/events/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestEvent)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("userId and eventType are required"));
    }
}
