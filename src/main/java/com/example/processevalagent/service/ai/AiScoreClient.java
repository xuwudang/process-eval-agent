package com.example.processevalagent.service.ai;

import com.example.processevalagent.model.enums.DimensionCode;
import java.util.Optional;

public interface AiScoreClient {

    Optional<Double> scoreDimension(DimensionCode dimensionCode, String prompt);
}

