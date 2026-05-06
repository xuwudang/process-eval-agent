package com.example.processevalagent.service;

import com.example.processevalagent.dto.CreateSessionRequest;
import com.example.processevalagent.dto.SnapshotRequest;
import com.example.processevalagent.repository.ProblemRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class EvaluationServiceTest {

    @Autowired
    private SessionService sessionService;

    @Autowired
    private SnapshotService snapshotService;

    @Autowired
    private EvaluationService evaluationService;

    @Autowired
    private ProblemRepository problemRepository;

    @Test
    void realtimeEvaluationReturnsScore() {
        Long problemId = problemRepository.findAll().get(0).getId();
        CreateSessionRequest request = new CreateSessionRequest();
        request.setUserId(1L);
        request.setProblemId(problemId);
        Long sessionId = sessionService.createSession(request).getSessionId();

        SnapshotRequest snapshotRequest = new SnapshotRequest();
        snapshotRequest.setSessionId(sessionId);
        snapshotRequest.setFilePath("index.js");
        snapshotRequest.setContent("const value = 1;\nfunction run(){\n  return value;\n}\n");
        snapshotService.saveSnapshot(snapshotRequest);

        double score = evaluationService.getRealtimeEvaluation(sessionId).getCurrentScore();
        Assertions.assertTrue(score >= 0);
    }
}

