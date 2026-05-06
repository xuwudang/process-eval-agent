package com.example.processevalagent.repository;

import com.example.processevalagent.model.EvaluationReport;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvaluationReportRepository extends JpaRepository<EvaluationReport, Long> {
    List<EvaluationReport> findByUserIdOrderByCreatedAtDesc(Long userId);
}
