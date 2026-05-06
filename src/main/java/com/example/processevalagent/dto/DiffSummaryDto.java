package com.example.processevalagent.dto;

public class DiffSummaryDto {

    private Long fromSnapshotId;
    private Long toSnapshotId;
    private int addedLines;
    private int removedLines;

    public Long getFromSnapshotId() {
        return fromSnapshotId;
    }

    public void setFromSnapshotId(Long fromSnapshotId) {
        this.fromSnapshotId = fromSnapshotId;
    }

    public Long getToSnapshotId() {
        return toSnapshotId;
    }

    public void setToSnapshotId(Long toSnapshotId) {
        this.toSnapshotId = toSnapshotId;
    }

    public int getAddedLines() {
        return addedLines;
    }

    public void setAddedLines(int addedLines) {
        this.addedLines = addedLines;
    }

    public int getRemovedLines() {
        return removedLines;
    }

    public void setRemovedLines(int removedLines) {
        this.removedLines = removedLines;
    }
}
