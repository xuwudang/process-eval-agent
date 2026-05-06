package com.example.processevalagent.service;

import com.example.processevalagent.dto.EventRequest;
import com.example.processevalagent.dto.EventResponse;
import com.example.processevalagent.model.BehaviorEvent;
import com.example.processevalagent.repository.BehaviorEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

@Service
public class EventService {

    private final BehaviorEventRepository eventRepository;
    private final ObjectMapper objectMapper;

    public EventService(BehaviorEventRepository eventRepository, ObjectMapper objectMapper) {
        this.eventRepository = eventRepository;
        this.objectMapper = objectMapper;
    }

    public EventResponse saveEvent(EventRequest request) {
        BehaviorEvent event = new BehaviorEvent();
        event.setSessionId(request.getSessionId());
        event.setEventType(request.getEventType());
        event.setEventData(toJson(request));
        event.setTimestamp(LocalDateTime.now());
        eventRepository.save(event);

        EventResponse response = new EventResponse();
        response.setEventId(event.getId());
        response.setTimestamp(event.getTimestamp());
        return response;
    }

    private String toJson(EventRequest request) {
        try {
            return objectMapper.writeValueAsString(request.getEventData());
        } catch (JsonProcessingException ex) {
            return "{}";
        }
    }
}

