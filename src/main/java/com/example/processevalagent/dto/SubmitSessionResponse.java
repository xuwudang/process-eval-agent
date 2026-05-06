package com.example.processevalagent.dto;

public class SubmitSessionResponse {

    private Long sessionId;
    private String status;
    private boolean reportTriggered;

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isReportTriggered() {
        return reportTriggered;
    }

    public void setReportTriggered(boolean reportTriggered) {
        this.reportTriggered = reportTriggered;
    }
}
