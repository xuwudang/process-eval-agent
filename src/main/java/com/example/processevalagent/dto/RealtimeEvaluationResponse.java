package com.example.processevalagent.dto;

import java.util.List;

public class RealtimeEvaluationResponse {

    private double currentScore;
    private List<DimensionScoreDto> dimensionScores;
    private List<ProblemDto> latestProblems;
    private String feedbackSummary;

    public double getCurrentScore() {
        return currentScore;
    }

    public void setCurrentScore(double currentScore) {
        this.currentScore = currentScore;
    }

    public List<DimensionScoreDto> getDimensionScores() {
        return dimensionScores;
    }

    public void setDimensionScores(List<DimensionScoreDto> dimensionScores) {
        this.dimensionScores = dimensionScores;
    }

    public List<ProblemDto> getLatestProblems() {
        return latestProblems;
    }

    public void setLatestProblems(List<ProblemDto> latestProblems) {
        this.latestProblems = latestProblems;
    }

    public String getFeedbackSummary() {
        return feedbackSummary;
    }

    public void setFeedbackSummary(String feedbackSummary) {
        this.feedbackSummary = feedbackSummary;
    }
}
