package com.example.processevalagent.service;

import java.util.Map;

public class ScoreDetails {

    private double score;
    private Map<String, Double> indicators;
    private String comment;

    public ScoreDetails(double score, Map<String, Double> indicators, String comment) {
        this.score = score;
        this.indicators = indicators;
        this.comment = comment;
    }

    public double getScore() {
        return score;
    }

    public Map<String, Double> getIndicators() {
        return indicators;
    }

    public String getComment() {
        return comment;
    }
}
