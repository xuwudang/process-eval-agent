package com.example.processevalagent.service;

import com.example.processevalagent.dto.ProblemDto;
import com.example.processevalagent.model.enums.DimensionCode;
import java.util.List;
import java.util.Map;

public class RuleScoreResult {

    private final Map<DimensionCode, ScoreDetails> dimensionScores;
    private final List<ProblemDto> problems;

    public RuleScoreResult(Map<DimensionCode, ScoreDetails> dimensionScores, List<ProblemDto> problems) {
        this.dimensionScores = dimensionScores;
        this.problems = problems;
    }

    public Map<DimensionCode, ScoreDetails> getDimensionScores() {
        return dimensionScores;
    }

    public List<ProblemDto> getProblems() {
        return problems;
    }
}

