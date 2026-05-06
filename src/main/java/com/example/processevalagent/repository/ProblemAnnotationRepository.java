package com.example.processevalagent.repository;

import com.example.processevalagent.model.ProblemAnnotation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemAnnotationRepository extends JpaRepository<ProblemAnnotation, Long> {
    List<ProblemAnnotation> findByReportId(Long reportId);
}
