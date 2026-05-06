package com.example.processevalagent.repository;

import com.example.processevalagent.model.EvaluationDimension;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvaluationDimensionRepository extends JpaRepository<EvaluationDimension, Long> {
    Optional<EvaluationDimension> findByCode(String code);

    List<EvaluationDimension> findByEnabledTrueOrderBySortOrderAsc();
}
