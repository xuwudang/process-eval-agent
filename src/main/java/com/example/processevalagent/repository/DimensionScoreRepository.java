package com.example.processevalagent.repository;

import com.example.processevalagent.model.DimensionScore;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DimensionScoreRepository extends JpaRepository<DimensionScore, Long> {
    List<DimensionScore> findByReportId(Long reportId);
}
