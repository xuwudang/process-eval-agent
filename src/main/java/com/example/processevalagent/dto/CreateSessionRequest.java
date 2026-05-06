package com.example.processevalagent.dto;

import jakarta.validation.constraints.NotNull;

public class CreateSessionRequest {

    @NotNull
    private Long userId;

    @NotNull
    private Long problemId;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getProblemId() {
        return problemId;
    }

    public void setProblemId(Long problemId) {
        this.problemId = problemId;
    }
}
