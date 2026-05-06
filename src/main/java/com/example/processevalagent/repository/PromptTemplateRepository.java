package com.example.processevalagent.repository;

import com.example.processevalagent.model.PromptTemplate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PromptTemplateRepository extends JpaRepository<PromptTemplate, Long> {
    Optional<PromptTemplate> findByDimensionCodeAndEnabledTrue(String dimensionCode);
    
    List<PromptTemplate> findByEnabledTrueOrderByDimensionCodeAsc();
    
    List<PromptTemplate> findByDimensionCodeAndEnabledTrueOrderByVersionDesc(String dimensionCode);
    
    List<PromptTemplate> findByDimensionCodeOrderByVersionDesc(String dimensionCode);
}
