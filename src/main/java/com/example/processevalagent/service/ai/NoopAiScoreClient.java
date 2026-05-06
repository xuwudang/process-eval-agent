package com.example.processevalagent.service.ai;

import com.example.processevalagent.model.enums.DimensionCode;
import java.util.Optional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "process-eval.ai", name = "enabled", havingValue = "false", matchIfMissing = true)
public class NoopAiScoreClient implements AiScoreClient {

    @Override
    public Optional<Double> scoreDimension(DimensionCode dimensionCode, String prompt) {
        return Optional.empty();
    }
}

