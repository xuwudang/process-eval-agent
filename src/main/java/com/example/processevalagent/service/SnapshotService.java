package com.example.processevalagent.service;

import com.example.processevalagent.dto.SnapshotRequest;
import com.example.processevalagent.dto.SnapshotResponse;
import com.example.processevalagent.model.CodeSnapshot;
import com.example.processevalagent.repository.CodeSnapshotRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SnapshotService {

    private final CodeSnapshotRepository snapshotRepository;
    private final EvaluationService evaluationService;
    private final RealtimeScorePublisher realtimeScorePublisher;

    public SnapshotService(CodeSnapshotRepository snapshotRepository,
                           EvaluationService evaluationService,
                           RealtimeScorePublisher realtimeScorePublisher) {
        this.snapshotRepository = snapshotRepository;
        this.evaluationService = evaluationService;
        this.realtimeScorePublisher = realtimeScorePublisher;
    }

    public SnapshotResponse saveSnapshot(SnapshotRequest request) {
        CodeSnapshot snapshot = new CodeSnapshot();
        snapshot.setSessionId(request.getSessionId());
        snapshot.setFilePath(request.getFilePath());
        snapshot.setContent(request.getContent());
        snapshot.setContentHash(hash(request.getContent()));
        snapshot.setCursorLine(request.getCursorLine());
        snapshot.setCursorColumn(request.getCursorColumn());
        snapshot.setTimestamp(LocalDateTime.now());
        snapshotRepository.save(snapshot);

        // 只保存代码，不再自动调用实时评估（用户需要时手动调用实时评估接口）
        // var realtime = evaluationService.getRealtimeEvaluation(request.getSessionId());
        // realtimeScorePublisher.publish(request.getSessionId(), realtime);

        SnapshotResponse response = new SnapshotResponse();
        response.setSnapshotId(snapshot.getId());
        response.setTimestamp(snapshot.getTimestamp());
        return response;
    }

    /**
     * 获取会话的所有快照历史
     */
    public List<SnapshotResponse> getSnapshotsBySession(Long sessionId) {
        List<CodeSnapshot> snapshots = snapshotRepository.findBySessionIdOrderByTimestampAsc(sessionId);
        return snapshots.stream().map(snapshot -> {
            SnapshotResponse response = new SnapshotResponse();
            response.setSnapshotId(snapshot.getId());
            response.setTimestamp(snapshot.getTimestamp());
            return response;
        }).toList();
    }

    private String hash(String content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte b : hash) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (Exception ex) {
            return "";
        }
    }
}

