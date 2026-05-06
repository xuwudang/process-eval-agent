package com.example.processevalagent.controller;

import com.example.processevalagent.dto.ClassOverviewResponse;
import com.example.processevalagent.dto.FinalEvaluationResponse;
import com.example.processevalagent.dto.HistoryResponse;
import com.example.processevalagent.dto.RealtimeEvaluationResponse;
import com.example.processevalagent.dto.SessionIdRequest;
import com.example.processevalagent.dto.TimelineResponse;
import com.example.processevalagent.service.EvaluationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/evaluation")
public class EvaluationController {

    private final EvaluationService evaluationService;

    public EvaluationController(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @PostMapping("/realtime")
    public RealtimeEvaluationResponse realtime(@Valid @RequestBody SessionIdRequest request) {
        return evaluationService.getRealtimeEvaluation(request.getSessionId());
    }

    @PostMapping("/final")
    public FinalEvaluationResponse finalReport(@Valid @RequestBody SessionIdRequest request) {
        return evaluationService.generateFinalReport(request.getSessionId());
    }

    @GetMapping("/report/{reportId}")
    public FinalEvaluationResponse report(@PathVariable Long reportId) {
        return evaluationService.getReport(reportId);
    }

    @GetMapping("/history/{userId}")
    public HistoryResponse history(@PathVariable Long userId,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size) {
        return evaluationService.getHistory(userId, page, size);
    }

    @GetMapping("/session/{sessionId}/timeline")
    public TimelineResponse timeline(@PathVariable Long sessionId) {
        return evaluationService.getTimeline(sessionId);
    }

    @GetMapping("/class/{classId}/overview")
    public ClassOverviewResponse classOverview(@PathVariable Long classId) {
        return evaluationService.getClassOverview(classId);
    }
}
