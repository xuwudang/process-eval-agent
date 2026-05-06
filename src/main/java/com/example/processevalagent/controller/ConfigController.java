package com.example.processevalagent.controller;

import com.example.processevalagent.dto.DimensionUpdateRequest;
import com.example.processevalagent.dto.PromptTemplateUpdateRequest;
import com.example.processevalagent.model.EvaluationDimension;
import com.example.processevalagent.model.PromptTemplate;
import com.example.processevalagent.repository.EvaluationDimensionRepository;
import com.example.processevalagent.service.PromptTemplateService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/config")
public class ConfigController {

    private final EvaluationDimensionRepository dimensionRepository;
    private final PromptTemplateService promptTemplateService;

    public ConfigController(EvaluationDimensionRepository dimensionRepository,
                            PromptTemplateService promptTemplateService) {
        this.dimensionRepository = dimensionRepository;
        this.promptTemplateService = promptTemplateService;
    }

    @GetMapping("/dimensions")
    public List<EvaluationDimension> dimensions() {
        return dimensionRepository.findAll();
    }

    @PutMapping("/dimensions/{code}")
    public EvaluationDimension updateDimension(@PathVariable String code,
                                               @RequestBody DimensionUpdateRequest request) {
        EvaluationDimension dimension = dimensionRepository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("维度不存在"));
        if (request.getWeight() != null) {
            dimension.setWeight(request.getWeight());
        }
        if (request.getEnabled() != null) {
            dimension.setEnabled(request.getEnabled());
        }
        if (request.getSortOrder() != null) {
            dimension.setSortOrder(request.getSortOrder());
        }
        if (request.getDescription() != null) {
            dimension.setDescription(request.getDescription());
        }
        dimension.setUpdatedAt(LocalDateTime.now());
        return dimensionRepository.save(dimension);
    }

    @GetMapping("/prompts")
    public List<PromptTemplate> prompts() {
        return promptTemplateService.getAllEnabledTemplates();
    }

    @GetMapping("/prompts/{dimensionCode}")
    public PromptTemplate prompt(@PathVariable String dimensionCode) {
        return promptTemplateService.getLatestTemplateByDimension(dimensionCode)
                .orElseThrow(() -> new IllegalArgumentException("Prompt 模板不存在"));
    }

    @PostMapping("/prompts")
    public PromptTemplate createPrompt(@RequestBody PromptTemplate template) {
        return promptTemplateService.createTemplate(template);
    }

    @PutMapping("/prompts/{id}")
    public PromptTemplate updatePrompt(@PathVariable Long id,
                                       @RequestBody PromptTemplateUpdateRequest request) {
        PromptTemplate template = new PromptTemplate();
        template.setName(request.getName());
        template.setVersion(request.getVersion());
        template.setSystemPrompt(request.getSystemPrompt());
        template.setUserPromptTemplate(request.getUserPromptTemplate());
        template.setModelName(request.getModelName());
        template.setTemperature(request.getTemperature());
        template.setMaxTokens(request.getMaxTokens());
        template.setResponseSchema(request.getResponseSchema());
        template.setEnabled(request.getEnabled());
        
        return promptTemplateService.updateTemplate(id, template);
    }
}
