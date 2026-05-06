package com.example.processevalagent.dto;

import java.util.List;
import java.util.Map;

public class ClassOverviewResponse {

    private double averageScore;
    private List<DimensionScoreDto> dimensionAverages;
    private List<ReportSummaryDto> rankings;
    private Map<String, Double> radarData;

    public double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(double averageScore) {
        this.averageScore = averageScore;
    }

    public List<DimensionScoreDto> getDimensionAverages() {
        return dimensionAverages;
    }

    public void setDimensionAverages(List<DimensionScoreDto> dimensionAverages) {
        this.dimensionAverages = dimensionAverages;
    }

    public List<ReportSummaryDto> getRankings() {
        return rankings;
    }

    public void setRankings(List<ReportSummaryDto> rankings) {
        this.rankings = rankings;
    }

    public Map<String, Double> getRadarData() {
        return radarData;
    }

    public void setRadarData(Map<String, Double> radarData) {
        this.radarData = radarData;
    }
}
