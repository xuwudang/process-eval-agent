package com.example.processevalagent.dto;

import java.util.Map;

public class DimensionScoreDto {

    private String code;
    private String name;
    private double weight;
    private double score;
    private Map<String, Double> indicators;
    private String comment;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public Map<String, Double> getIndicators() {
        return indicators;
    }

    public void setIndicators(Map<String, Double> indicators) {
        this.indicators = indicators;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
