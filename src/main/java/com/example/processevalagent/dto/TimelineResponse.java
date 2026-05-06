package com.example.processevalagent.dto;

import java.util.List;

public class TimelineResponse {

    private List<SnapshotSummaryDto> snapshots;
    private List<BehaviorEventDto> behaviorTimeline;
    private List<DiffSummaryDto> diffSequence;

    public List<SnapshotSummaryDto> getSnapshots() {
        return snapshots;
    }

    public void setSnapshots(List<SnapshotSummaryDto> snapshots) {
        this.snapshots = snapshots;
    }

    public List<BehaviorEventDto> getBehaviorTimeline() {
        return behaviorTimeline;
    }

    public void setBehaviorTimeline(List<BehaviorEventDto> behaviorTimeline) {
        this.behaviorTimeline = behaviorTimeline;
    }

    public List<DiffSummaryDto> getDiffSequence() {
        return diffSequence;
    }

    public void setDiffSequence(List<DiffSummaryDto> diffSequence) {
        this.diffSequence = diffSequence;
    }
}
