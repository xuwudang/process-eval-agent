package com.example.processevalagent.config;

import com.example.processevalagent.model.EvaluationDimension;
import com.example.processevalagent.model.Problem;
import com.example.processevalagent.model.enums.DimensionCode;
import com.example.processevalagent.repository.EvaluationDimensionRepository;
import com.example.processevalagent.repository.ProblemRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SeedDataConfig {

    @Bean
    public ApplicationRunner seedData(EvaluationDimensionRepository dimensionRepository,
                                      ProblemRepository problemRepository) {
        return args -> {
            if (dimensionRepository.count() == 0) {
                List<EvaluationDimension> dimensions = List.of(
                        createDimension(DimensionCode.CODE_STANDARDS, "Code Standards", 0.20, 1,
                                "Naming, indentation, comments, formatting, semantic HTML"),
                        createDimension(DimensionCode.LOGICAL_COMPLETENESS, "Logical Completeness", 0.25, 2,
                                "Requirement coverage, boundary handling, control flow, outputs"),
                        createDimension(DimensionCode.DEBUGGING, "Debugging", 0.20, 3,
                                "Error discovery, localization, fix rationality, tooling"),
                        createDimension(DimensionCode.CODING_EFFICIENCY, "Coding Efficiency", 0.15, 4,
                                "Active time, output rate, rhythm, reuse"),
                        createDimension(DimensionCode.ITERATION_OPTIMIZATION, "Iteration & Optimization", 0.20, 5,
                                "Refactor, readability, modularity, final quality")
                );
                dimensionRepository.saveAll(dimensions);
            }

            if (problemRepository.count() == 0) {
                Problem problem = new Problem();
                problem.setTitle("Build a simple todo list");
                problem.setDescription("Create a todo list with add/remove actions.");
                problem.setDifficulty("Easy");
                problem.setLanguage("JavaScript");
                problem.setStarterCode("// TODO: implement todo list\n");
                problem.setTestCases("[]");
                problem.setCreatedAt(LocalDateTime.now());
                problemRepository.save(problem);
            }
        };
    }

    private EvaluationDimension createDimension(DimensionCode code, String name, double weight, int order, String description) {
        EvaluationDimension dimension = new EvaluationDimension();
        dimension.setCode(code.name());
        dimension.setName(name);
        dimension.setWeight(weight);
        dimension.setEnabled(true);
        dimension.setSortOrder(order);
        dimension.setDescription(description);
        dimension.setCreatedAt(LocalDateTime.now());
        return dimension;
    }
}
