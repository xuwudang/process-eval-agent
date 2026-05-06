package com.example.processevalagent.dto;

import java.time.LocalDateTime;

public class EventResponse {

    private Long eventId;
    private LocalDateTime timestamp;

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
