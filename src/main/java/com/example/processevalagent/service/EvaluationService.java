package com.example.processevalagent.service;

import com.example.processevalagent.dto.BehaviorEventDto;
import com.example.processevalagent.dto.ClassOverviewResponse;
import com.example.processevalagent.dto.DimensionScoreDto;
import com.example.processevalagent.dto.DiffSummaryDto;
import com.example.processevalagent.dto.FinalEvaluationResponse;
import com.example.processevalagent.dto.HistoryResponse;
import com.example.processevalagent.dto.ProblemDto;
import com.example.processevalagent.dto.RealtimeEvaluationResponse;
import com.example.processevalagent.dto.ReportSummaryDto;
import com.example.processevalagent.dto.SnapshotSummaryDto;
import com.example.processevalagent.dto.TimelineResponse;
import com.example.processevalagent.model.BehaviorEvent;
import com.example.processevalagent.model.CodeSnapshot;
import com.example.processevalagent.model.CodingSession;
import com.example.processevalagent.model.DimensionScore;
import com.example.processevalagent.model.EvaluationDimension;
import com.example.processevalagent.model.EvaluationReport;
import com.example.processevalagent.model.ProblemAnnotation;
import com.example.processevalagent.model.enums.DimensionCode;
import com.example.processevalagent.model.enums.Severity;
import com.example.processevalagent.model.enums.SessionStatus;
import com.example.processevalagent.repository.BehaviorEventRepository;
import com.example.processevalagent.repository.CodeSnapshotRepository;
import com.example.processevalagent.repository.CodingSessionRepository;
import com.example.processevalagent.repository.DimensionScoreRepository;
import com.example.processevalagent.repository.EvaluationDimensionRepository;
import com.example.processevalagent.repository.EvaluationReportRepository;
import com.example.processevalagent.repository.ProblemAnnotationRepository;
import com.example.processevalagent.service.ai.AiScoreClient;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class EvaluationService {

    private final CodeSnapshotRepository snapshotRepository;
    private final BehaviorEventRepository eventRepository;
    private final EvaluationDimensionRepository dimensionRepository;
    private final EvaluationReportRepository reportRepository;
    private final DimensionScoreRepository dimensionScoreRepository;
    private final ProblemAnnotationRepository annotationRepository;
    private final CodingSessionRepository sessionRepository;
    private final RuleScoringService ruleScoringService;
    private final BehaviorAnalysisService behaviorAnalysisService;
    private final AiScoreClient aiScoreClient;
    private final PromptTemplateService promptTemplateService;
    private final ObjectMapper objectMapper;

    public EvaluationService(CodeSnapshotRepository snapshotRepository,
                             BehaviorEventRepository eventRepository,
                             EvaluationDimensionRepository dimensionRepository,
                             EvaluationReportRepository reportRepository,
                             DimensionScoreRepository dimensionScoreRepository,
                             ProblemAnnotationRepository annotationRepository,
                             CodingSessionRepository sessionRepository,
                             RuleScoringService ruleScoringService,
                             BehaviorAnalysisService behaviorAnalysisService,
                             AiScoreClient aiScoreClient,
                             PromptTemplateService promptTemplateService,
                             ObjectMapper objectMapper) {
        this.snapshotRepository = snapshotRepository;
        this.eventRepository = eventRepository;
        this.dimensionRepository = dimensionRepository;
        this.reportRepository = reportRepository;
        this.dimensionScoreRepository = dimensionScoreRepository;
        this.annotationRepository = annotationRepository;
        this.sessionRepository = sessionRepository;
        this.ruleScoringService = ruleScoringService;
        this.behaviorAnalysisService = behaviorAnalysisService;
        this.aiScoreClient = aiScoreClient;
        this.promptTemplateService = promptTemplateService;
        this.objectMapper = objectMapper;
    }

    public RealtimeEvaluationResponse getRealtimeEvaluation(Long sessionId) {
        List<CodeSnapshot> snapshots = snapshotRepository.findBySessionIdOrderByTimestampAsc(sessionId);
        List<BehaviorEvent> events = eventRepository.findBySessionIdOrderByTimestampAsc(sessionId);
        RuleScoreResult ruleScoreResult = ruleScoringService.score(snapshots, events);

        List<EvaluationDimension> dimensions = loadDimensions();
        Map<DimensionCode, ScoreDetails> detailsMap = ruleScoreResult.getDimensionScores();

        List<DimensionScoreDto> scores = new ArrayList<>();
        double weightedTotal = 0;
        double weightSum = 0;

        for (EvaluationDimension dimension : dimensions) {
            DimensionCode code = DimensionCode.valueOf(dimension.getCode());
            ScoreDetails details = detailsMap.get(code);
            double baseScore = details != null ? details.getScore() : 70;
            
            System.out.println("[Evaluation] Dimension: " + code + ", Base Score (Rule): " + baseScore);
            
            double score = applyAiScore(code, baseScore, snapshots);
            
            System.out.println("[Evaluation] Dimension: " + code + ", Final Score (After AI): " + score);

            DimensionScoreDto dto = new DimensionScoreDto();
            dto.setCode(code.name());
            dto.setName(dimension.getName());
            dto.setWeight(Optional.ofNullable(dimension.getWeight()).orElse(0.2));
            dto.setScore(score);
            dto.setIndicators(details != null ? details.getIndicators() : Map.of());
            dto.setComment(details != null ? details.getComment() : "");
            scores.add(dto);

            weightedTotal += score * dto.getWeight();
            weightSum += dto.getWeight();
        }

        RealtimeEvaluationResponse response = new RealtimeEvaluationResponse();
        response.setDimensionScores(scores);
        response.setLatestProblems(ruleScoreResult.getProblems());
        response.setCurrentScore(weightSum == 0 ? 0 : weightedTotal / weightSum);
        response.setFeedbackSummary(buildSummary(response));
        return response;
    }

    public FinalEvaluationResponse generateFinalReport(Long sessionId) {
        // 获取快照和事件
        List<CodeSnapshot> snapshots = snapshotRepository.findBySessionIdOrderByTimestampAsc(sessionId);
        List<BehaviorEvent> events = eventRepository.findBySessionIdOrderByTimestampAsc(sessionId);
        
        // 只使用规则评分，不再调用AI
        RuleScoreResult ruleScoreResult = ruleScoringService.score(snapshots, events);
        List<EvaluationDimension> dimensions = loadDimensions();
        Map<DimensionCode, ScoreDetails> detailsMap = ruleScoreResult.getDimensionScores();

        List<DimensionScoreDto> scores = new ArrayList<>();
        double weightedTotal = 0;
        double weightSum = 0;

        for (EvaluationDimension dimension : dimensions) {
            DimensionCode code = DimensionCode.valueOf(dimension.getCode());
            ScoreDetails details = detailsMap.get(code);
            double score = details != null ? details.getScore() : 70;

            DimensionScoreDto dto = new DimensionScoreDto();
            dto.setCode(code.name());
            dto.setName(dimension.getName());
            dto.setWeight(Optional.ofNullable(dimension.getWeight()).orElse(0.2));
            dto.setScore(score);
            dto.setIndicators(details != null ? details.getIndicators() : Map.of());
            dto.setComment(details != null ? details.getComment() : "");
            scores.add(dto);

            weightedTotal += score * dto.getWeight();
            weightSum += dto.getWeight();
        }

        RealtimeEvaluationResponse realtime = new RealtimeEvaluationResponse();
        realtime.setDimensionScores(scores);
        realtime.setLatestProblems(ruleScoreResult.getProblems());
        realtime.setCurrentScore(weightSum == 0 ? 0 : weightedTotal / weightSum);
        realtime.setFeedbackSummary(buildSummary(realtime));
        
        CodingSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        EvaluationReport report = new EvaluationReport();
        report.setSessionId(sessionId);
        report.setUserId(session.getUserId());
        report.setTotalScore(realtime.getCurrentScore());
        report.setDimensionScores(writeJson(realtime.getDimensionScores()));
        report.setFeedbackSummary(realtime.getFeedbackSummary());
        report.setCreatedAt(LocalDateTime.now());
        reportRepository.save(report);

        persistDimensionScores(report.getId(), realtime.getDimensionScores());
        persistProblems(report.getId(), realtime.getLatestProblems());

        session.setStatus(SessionStatus.EVALUATED);
        sessionRepository.save(session);

        FinalEvaluationResponse response = new FinalEvaluationResponse();
        response.setReportId(report.getId());
        response.setTotalScore(realtime.getCurrentScore());
        response.setDimensions(realtime.getDimensionScores());
        response.setProblems(realtime.getLatestProblems());
        response.setFeedbackSummary(report.getFeedbackSummary());
        return response;
    }

    public FinalEvaluationResponse getReport(Long reportId) {
        EvaluationReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Report not found"));
        FinalEvaluationResponse response = new FinalEvaluationResponse();
        response.setReportId(report.getId());
        response.setTotalScore(Optional.ofNullable(report.getTotalScore()).orElse(0.0));
        response.setDimensions(readDimensionScores(report.getDimensionScores()));
        response.setProblems(annotationRepository.findByReportId(reportId).stream().map(this::mapProblem).toList());
        response.setFeedbackSummary(report.getFeedbackSummary());
        return response;
    }

    public HistoryResponse getHistory(Long userId, int page, int size) {
        List<EvaluationReport> reports = reportRepository.findByUserIdOrderByCreatedAtDesc(userId);
        int fromIndex = Math.min(page * size, reports.size());
        int toIndex = Math.min(fromIndex + size, reports.size());
        List<EvaluationReport> pageReports = reports.subList(fromIndex, toIndex);

        List<ReportSummaryDto> records = pageReports.stream().map(this::mapSummary).toList();
        List<Double> trend = reports.stream().sorted(Comparator.comparing(EvaluationReport::getCreatedAt))
                .map(report -> Optional.ofNullable(report.getTotalScore()).orElse(0.0)).toList();

        HistoryResponse response = new HistoryResponse();
        response.setRecords(records);
        response.setTotal(reports.size());
        response.setTrendData(trend);
        response.setRadarData(aggregateRadarData(reports));
        return response;
    }

    public TimelineResponse getTimeline(Long sessionId) {
        List<CodeSnapshot> snapshots = snapshotRepository.findBySessionIdOrderByTimestampAsc(sessionId);
        List<BehaviorEvent> events = eventRepository.findBySessionIdOrderByTimestampAsc(sessionId);
        List<DiffSummaryDto> diffs = behaviorAnalysisService.summarizeDiffs(snapshots);

        TimelineResponse response = new TimelineResponse();
        response.setSnapshots(snapshots.stream().map(this::mapSnapshot).toList());
        response.setBehaviorTimeline(events.stream().map(this::mapEvent).toList());
        response.setDiffSequence(diffs);
        return response;
    }

    public ClassOverviewResponse getClassOverview(Long classId) {
        List<EvaluationReport> reports = reportRepository.findAll();
        ClassOverviewResponse response = new ClassOverviewResponse();
        if (reports.isEmpty()) {
            response.setAverageScore(0);
            response.setDimensionAverages(List.of());
            response.setRankings(List.of());
            response.setRadarData(Map.of());
            return response;
        }

        double avgScore = reports.stream().mapToDouble(r -> Optional.ofNullable(r.getTotalScore()).orElse(0.0)).average().orElse(0);
        response.setAverageScore(avgScore);
        response.setDimensionAverages(aggregateDimensionAverages(reports));
        response.setRankings(reports.stream().sorted(Comparator.comparing(EvaluationReport::getTotalScore).reversed())
                .limit(10)
                .map(this::mapSummary)
                .toList());
        response.setRadarData(aggregateRadarData(reports));
        return response;
    }

    private void persistDimensionScores(Long reportId, List<DimensionScoreDto> scores) {
        for (DimensionScoreDto dto : scores) {
            DimensionScore score = new DimensionScore();
            score.setReportId(reportId);
            score.setDimensionCode(dto.getCode());
            score.setWeight(dto.getWeight());
            score.setScore(dto.getScore());
            score.setMaxScore(100.0);
            score.setIndicatorScores(writeJson(dto.getIndicators()));
            score.setAiComment(dto.getComment());
            score.setCreatedAt(LocalDateTime.now());
            dimensionScoreRepository.save(score);
        }
    }

    private void persistProblems(Long reportId, List<ProblemDto> problems) {
        if (problems == null) {
            return;
        }
        for (ProblemDto problem : problems) {
            ProblemAnnotation annotation = new ProblemAnnotation();
            annotation.setReportId(reportId);
            annotation.setFilePath(problem.getFile());
            annotation.setLineStart(problem.getLineStart());
            annotation.setLineEnd(problem.getLineEnd());
            annotation.setDimensionCode(problem.getDimension());
            String severity = problem.getSeverity() == null ? Severity.GENERAL.name() : problem.getSeverity();
            annotation.setSeverity(Severity.valueOf(severity));
            annotation.setDescription(problem.getMessage());
            annotation.setSuggestion(problem.getSuggestion());
            annotation.setCreatedAt(LocalDateTime.now());
            annotationRepository.save(annotation);
        }
    }

    private List<EvaluationDimension> loadDimensions() {
        List<EvaluationDimension> dimensions = dimensionRepository.findByEnabledTrueOrderBySortOrderAsc();
        if (!dimensions.isEmpty()) {
            return dimensions;
        }
        List<EvaluationDimension> defaults = new ArrayList<>();
        defaults.add(defaultDimension(DimensionCode.CODE_STANDARDS, "Code Standards", 0.2, 1));
        defaults.add(defaultDimension(DimensionCode.LOGICAL_COMPLETENESS, "Logical Completeness", 0.25, 2));
        defaults.add(defaultDimension(DimensionCode.DEBUGGING, "Debugging", 0.2, 3));
        defaults.add(defaultDimension(DimensionCode.CODING_EFFICIENCY, "Coding Efficiency", 0.15, 4));
        defaults.add(defaultDimension(DimensionCode.ITERATION_OPTIMIZATION, "Iteration & Optimization", 0.2, 5));
        return defaults;
    }

    private EvaluationDimension defaultDimension(DimensionCode code, String name, double weight, int order) {
        EvaluationDimension dimension = new EvaluationDimension();
        dimension.setCode(code.name());
        dimension.setName(name);
        dimension.setWeight(weight);
        dimension.setEnabled(true);
        dimension.setSortOrder(order);
        return dimension;
    }

    private double applyAiScore(DimensionCode code, double baseScore, List<CodeSnapshot> snapshots) {
        // 使用 PromptTemplateService 构建提示词
        String latestCode = latestCode(snapshots);
        String prompt = promptTemplateService.buildScoringPrompt(
                code.name(), 
                latestCode, 
                null, // problemDescription can be fetched from session if needed
                null  // behaviorSummary can be generated from events
        );
        
        return aiScoreClient.scoreDimension(code, prompt).orElse(baseScore);
    }

    private String latestCode(List<CodeSnapshot> snapshots) {
        if (snapshots.isEmpty()) {
            return "";
        }
        return snapshots.get(snapshots.size() - 1).getContent();
    }

    private String buildSummary(RealtimeEvaluationResponse response) {
        StringBuilder summary = new StringBuilder();
        summary.append("📊 评估报告\n\n");
        
        double totalScore = response.getCurrentScore();
        if (totalScore >= 90) {
            summary.append("总体评价：优秀！您的代码质量非常高。\n\n");
        } else if (totalScore >= 80) {
            summary.append("总体评价：良好！您的代码质量不错，还有提升空间。\n\n");
        } else if (totalScore >= 70) {
            summary.append("总体评价：中等。您的代码基本符合要求，但需要改进。\n\n");
        } else if (totalScore >= 60) {
            summary.append("总体评价：及格。您的代码存在较多问题，需要认真改进。\n\n");
        } else {
            summary.append("总体评价：不及格。您的代码存在严重问题，需要大幅改进。\n\n");
        }
        
        // 如果有问题列表，添加问题总结
        if (response.getLatestProblems() != null && !response.getLatestProblems().isEmpty()) {
            summary.append("【发现的问题】\n");
            summary.append(String.format("共发现 %d 个问题：\n", response.getLatestProblems().size()));
            for (int i = 0; i < Math.min(response.getLatestProblems().size(), 5); i++) {
                var problem = response.getLatestProblems().get(i);
                summary.append(String.format("%d. %s\n", i + 1, problem.getMessage()));
            }
            if (response.getLatestProblems().size() > 5) {
                summary.append(String.format("...还有 %d 个问题\n", response.getLatestProblems().size() - 5));
            }
            summary.append("\n");
        }
        
        summary.append("💪 继续努力，相信您会越做越好！");
        
        return summary.toString();
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            return "[]";
        }
    }

    private List<DimensionScoreDto> readDimensionScores(String json) {
        if (json == null || json.isEmpty()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<DimensionScoreDto>>() {
            });
        } catch (JsonProcessingException ex) {
            return List.of();
        }
    }

    private ReportSummaryDto mapSummary(EvaluationReport report) {
        ReportSummaryDto summary = new ReportSummaryDto();
        summary.setReportId(report.getId());
        summary.setSessionId(report.getSessionId());
        summary.setTotalScore(Optional.ofNullable(report.getTotalScore()).orElse(0.0));
        summary.setCreatedAt(report.getCreatedAt());
        return summary;
    }

    private SnapshotSummaryDto mapSnapshot(CodeSnapshot snapshot) {
        SnapshotSummaryDto dto = new SnapshotSummaryDto();
        dto.setId(snapshot.getId());
        dto.setFilePath(snapshot.getFilePath());
        dto.setContentHash(snapshot.getContentHash());
        dto.setTimestamp(snapshot.getTimestamp());
        return dto;
    }

    private BehaviorEventDto mapEvent(BehaviorEvent event) {
        BehaviorEventDto dto = new BehaviorEventDto();
        dto.setId(event.getId());
        dto.setEventType(event.getEventType().name());
        dto.setEventData(event.getEventData());
        dto.setTimestamp(event.getTimestamp());
        return dto;
    }

    private ProblemDto mapProblem(ProblemAnnotation annotation) {
        ProblemDto dto = new ProblemDto();
        dto.setFile(annotation.getFilePath());
        dto.setLineStart(annotation.getLineStart());
        dto.setLineEnd(annotation.getLineEnd());
        dto.setDimension(annotation.getDimensionCode());
        dto.setSeverity(annotation.getSeverity().name());
        dto.setMessage(annotation.getDescription());
        dto.setSuggestion(annotation.getSuggestion());
        return dto;
    }

    private Map<String, Double> aggregateRadarData(List<EvaluationReport> reports) {
        Map<String, List<Double>> buckets = new LinkedHashMap<>();
        for (EvaluationReport report : reports) {
            for (DimensionScoreDto dto : readDimensionScores(report.getDimensionScores())) {
                buckets.computeIfAbsent(dto.getCode(), key -> new ArrayList<>()).add(dto.getScore());
            }
        }
        Map<String, Double> radar = new LinkedHashMap<>();
        for (Map.Entry<String, List<Double>> entry : buckets.entrySet()) {
            radar.put(entry.getKey(), entry.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0));
        }
        return radar;
    }

    private List<DimensionScoreDto> aggregateDimensionAverages(List<EvaluationReport> reports) {
        Map<String, List<Double>> buckets = new LinkedHashMap<>();
        for (EvaluationReport report : reports) {
            for (DimensionScoreDto dto : readDimensionScores(report.getDimensionScores())) {
                buckets.computeIfAbsent(dto.getCode(), key -> new ArrayList<>()).add(dto.getScore());
            }
        }
        return buckets.entrySet().stream().map(entry -> {
            DimensionScoreDto dto = new DimensionScoreDto();
            dto.setCode(entry.getKey());
            dto.setName(entry.getKey());
            dto.setWeight(0);
            dto.setScore(entry.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0));
            dto.setIndicators(Map.of());
            dto.setComment("Average");
            return dto;
        }).collect(Collectors.toList());
    }
}


