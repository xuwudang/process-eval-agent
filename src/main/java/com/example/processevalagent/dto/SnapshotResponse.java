package com.example.processevalagent.dto;

import java.time.LocalDateTime;

public class SnapshotResponse {

    private Long snapshotId;
    private LocalDateTime timestamp;

    public Long getSnapshotId() {
        return snapshotId;
    }

    public void setSnapshotId(Long snapshotId) {
        this.snapshotId = snapshotId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
