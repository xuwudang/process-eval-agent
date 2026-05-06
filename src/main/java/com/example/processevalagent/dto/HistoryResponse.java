package com.example.processevalagent.dto;

import java.util.List;
import java.util.Map;

public class HistoryResponse {

    private List<ReportSummaryDto> records;
    private int total;
    private List<Double> trendData;
    private Map<String, Double> radarData;

    public List<ReportSummaryDto> getRecords() {
        return records;
    }

    public void setRecords(List<ReportSummaryDto> records) {
        this.records = records;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public List<Double> getTrendData() {
        return trendData;
    }

    public void setTrendData(List<Double> trendData) {
        this.trendData = trendData;
    }

    public Map<String, Double> getRadarData() {
        return radarData;
    }

    public void setRadarData(Map<String, Double> radarData) {
        this.radarData = radarData;
    }
}
