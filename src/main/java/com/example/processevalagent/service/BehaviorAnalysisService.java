package com.example.processevalagent.service;

import com.example.processevalagent.dto.DiffSummaryDto;
import com.example.processevalagent.model.CodeSnapshot;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class BehaviorAnalysisService {

    public List<DiffSummaryDto> summarizeDiffs(List<CodeSnapshot> snapshots) {
        List<DiffSummaryDto> summaries = new ArrayList<>();
        for (int i = 1; i < snapshots.size(); i++) {
            CodeSnapshot before = snapshots.get(i - 1);
            CodeSnapshot after = snapshots.get(i);
            List<String> beforeLines = lines(before.getContent());
            List<String> afterLines = lines(after.getContent());
            int added = Math.max(afterLines.size() - beforeLines.size(), 0);
            int removed = Math.max(beforeLines.size() - afterLines.size(), 0);
            DiffSummaryDto summary = new DiffSummaryDto();
            summary.setFromSnapshotId(before.getId());
            summary.setToSnapshotId(after.getId());
            summary.setAddedLines(added);
            summary.setRemovedLines(removed);
            summaries.add(summary);
        }
        return summaries;
    }

    private List<String> lines(String content) {
        if (content == null || content.isEmpty()) {
            return List.of();
        }
        return List.of(content.split("\\R", -1));
    }
}


