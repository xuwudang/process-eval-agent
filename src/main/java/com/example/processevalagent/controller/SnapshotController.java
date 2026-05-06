package com.example.processevalagent.controller;

import com.example.processevalagent.dto.SnapshotRequest;
import com.example.processevalagent.dto.SnapshotResponse;
import com.example.processevalagent.service.SnapshotService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/snapshots")
public class SnapshotController {

    private final SnapshotService snapshotService;

    public SnapshotController(SnapshotService snapshotService) {
        this.snapshotService = snapshotService;
    }

    @PostMapping
    public SnapshotResponse createSnapshot(@Valid @RequestBody SnapshotRequest request) {
        return snapshotService.saveSnapshot(request);
    }

    /**
     * 获取会话的所有快照历史
     */
    @GetMapping("/session/{sessionId}")
    public List<SnapshotResponse> getSnapshotsBySession(@PathVariable Long sessionId) {
        return snapshotService.getSnapshotsBySession(sessionId);
    }
}
