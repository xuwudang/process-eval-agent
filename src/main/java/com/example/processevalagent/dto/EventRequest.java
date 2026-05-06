package com.example.processevalagent.dto;

import com.example.processevalagent.model.enums.EventType;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

public class EventRequest {

    @NotNull
    private Long sessionId;

    @NotNull
    private EventType eventType;

    private Map<String, Object> eventData;

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public EventType getEventType() {
        return eventType;
    }

    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }

    public Map<String, Object> getEventData() {
        return eventData;
    }

    public void setEventData(Map<String, Object> eventData) {
        this.eventData = eventData;
    }
}
