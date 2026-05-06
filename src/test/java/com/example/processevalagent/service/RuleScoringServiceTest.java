package com.example.processevalagent.service;

import com.example.processevalagent.model.CodeSnapshot;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class RuleScoringServiceTest {

    @Test
    void scoresShouldBeInRange() {
        RuleScoringService service = new RuleScoringService();
        CodeSnapshot snapshot = new CodeSnapshot();
        snapshot.setContent("function add(a, b) {\n  return a + b;\n}\n");
        snapshot.setTimestamp(LocalDateTime.now());

        RuleScoreResult result = service.score(List.of(snapshot), List.of());
        result.getDimensionScores().forEach((key, value) -> {
            Assertions.assertTrue(value.getScore() >= 0);
            Assertions.assertTrue(value.getScore() <= 100);
        });
    }
}

