package com.example.processevalagent.dto;

import java.util.List;

public class FinalEvaluationResponse {

    private Long reportId;
    private double totalScore;
    private List<DimensionScoreDto> dimensions;
    private List<ProblemDto> problems;
    private String feedbackSummary;

    public Long getReportId() {
        return reportId;
    }

    public void setReportId(Long reportId) {
        this.reportId = reportId;
    }

    public double getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(double totalScore) {
        this.totalScore = totalScore;
    }

    public List<DimensionScoreDto> getDimensions() {
        return dimensions;
    }

    public void setDimensions(List<DimensionScoreDto> dimensions) {
        this.dimensions = dimensions;
    }

    public List<ProblemDto> getProblems() {
        return problems;
    }

    public void setProblems(List<ProblemDto> problems) {
        this.problems = problems;
    }

    public String getFeedbackSummary() {
        return feedbackSummary;
    }

    public void setFeedbackSummary(String feedbackSummary) {
        this.feedbackSummary = feedbackSummary;
    }
}
