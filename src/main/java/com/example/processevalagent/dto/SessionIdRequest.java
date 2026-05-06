package com.example.processevalagent.dto;

import jakarta.validation.constraints.NotNull;

public class SessionIdRequest {

    @NotNull
    private Long sessionId;

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }
}
