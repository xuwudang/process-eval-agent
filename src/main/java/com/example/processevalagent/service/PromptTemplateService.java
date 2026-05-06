package com.example.processevalagent.service;

import com.example.processevalagent.model.PromptTemplate;
import com.example.processevalagent.repository.PromptTemplateRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class PromptTemplateService {

    private final PromptTemplateRepository promptTemplateRepository;

    public PromptTemplateService(PromptTemplateRepository promptTemplateRepository) {
        this.promptTemplateRepository = promptTemplateRepository;
    }

    /**
     * 获取所有启用的 Prompt 模板
     */
    public List<PromptTemplate> getAllEnabledTemplates() {
        return promptTemplateRepository.findByEnabledTrueOrderByDimensionCodeAsc();
    }

    /**
     * 根据维度代码获取最新的 Prompt 模板
     */
    public Optional<PromptTemplate> getLatestTemplateByDimension(String dimensionCode) {
        List<PromptTemplate> templates = promptTemplateRepository.findByDimensionCodeAndEnabledTrueOrderByVersionDesc(dimensionCode);
        return templates.isEmpty() ? Optional.empty() : Optional.of(templates.get(0));
    }

    /**
     * 根据维度代码获取所有版本的模板
     */
    public List<PromptTemplate> getTemplatesByDimension(String dimensionCode) {
        return promptTemplateRepository.findByDimensionCodeOrderByVersionDesc(dimensionCode);
    }

    /**
     * 创建新的 Prompt 模板
     */
    public PromptTemplate createTemplate(PromptTemplate template) {
        template.setCreatedAt(LocalDateTime.now());
        template.setUpdatedAt(LocalDateTime.now());
        if (template.getEnabled() == null) {
            template.setEnabled(true);
        }
        if (template.getVersion() == null) {
            template.setVersion("1.0");
        }
        if (template.getModelName() == null) {
            template.setModelName("qwen-plus");
        }
        if (template.getTemperature() == null) {
            template.setTemperature(0.1);
        }
        if (template.getMaxTokens() == null) {
            template.setMaxTokens(2000);
        }
        return promptTemplateRepository.save(template);
    }

    /**
     * 更新 Prompt 模板
     */
    public PromptTemplate updateTemplate(Long id, PromptTemplate updatedTemplate) {
        PromptTemplate existing = promptTemplateRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Prompt template not found with id: " + id));
        
        existing.setName(updatedTemplate.getName());
        existing.setVersion(updatedTemplate.getVersion());
        existing.setSystemPrompt(updatedTemplate.getSystemPrompt());
        existing.setUserPromptTemplate(updatedTemplate.getUserPromptTemplate());
        existing.setModelName(updatedTemplate.getModelName());
        existing.setTemperature(updatedTemplate.getTemperature());
        existing.setMaxTokens(updatedTemplate.getMaxTokens());
        existing.setResponseSchema(updatedTemplate.getResponseSchema());
        existing.setEnabled(updatedTemplate.getEnabled());
        existing.setUpdatedAt(LocalDateTime.now());
        
        return promptTemplateRepository.save(existing);
    }

    /**
     * 删除 Prompt 模板（软删除，设置为禁用）
     */
    public void disableTemplate(Long id) {
        PromptTemplate template = promptTemplateRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Prompt template not found with id: " + id));
        template.setEnabled(false);
        template.setUpdatedAt(LocalDateTime.now());
        promptTemplateRepository.save(template);
    }

    /**
     * 构建评分提示词
     */
    public String buildScoringPrompt(String dimensionCode, String code, String problemDescription, String behaviorSummary) {
        Optional<PromptTemplate> templateOpt = getLatestTemplateByDimension(dimensionCode);
        
        if (templateOpt.isEmpty()) {
            // 如果没有找到模板，使用默认提示词
            System.out.println("[Prompt] No template found for " + dimensionCode + ", using default");
            return buildDefaultPrompt(dimensionCode, code, problemDescription);
        }
        
        PromptTemplate template = templateOpt.get();
        String userPrompt = template.getUserPromptTemplate();
        
        System.out.println("[Prompt] Original template for " + dimensionCode + ": " + userPrompt.substring(0, Math.min(100, userPrompt.length())));
        
        // 替换占位符
        userPrompt = userPrompt.replace("{problem_description}", problemDescription != null ? problemDescription : "");
        userPrompt = userPrompt.replace("{final_code}", code != null ? code : "");
        userPrompt = userPrompt.replace("{behavior_summary}", behaviorSummary != null ? behaviorSummary : "");
        userPrompt = userPrompt.replace("{language}", detectLanguage(code));
        
        String finalPrompt = template.getSystemPrompt() + "\n\n" + userPrompt;
        
        System.out.println("[Prompt] Final prompt length: " + finalPrompt.length());
        System.out.println("[Prompt] Code length in prompt: " + (code != null ? code.length() : 0));
        
        return finalPrompt;
    }

    /**
     * 构建默认提示词
     */
    private String buildDefaultPrompt(String dimensionCode, String code, String problemDescription) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一位资深 Web 前端编程教师，负责评价学生的代码质量。\n\n");
        prompt.append("## 评价维度: ").append(dimensionCode).append("\n\n");
        
        if (problemDescription != null && !problemDescription.isEmpty()) {
            prompt.append("## 题目要求\n").append(problemDescription).append("\n\n");
        }
        
        prompt.append("## 学生代码\n```\n").append(code != null ? code : "").append("\n```\n\n");
        prompt.append("请按照评价标准给出 0-100 的分数，并说明评分理由。\n");
        prompt.append("请以 JSON 格式返回，包含 score 和 comment 字段。\n");
        
        return prompt.toString();
    }

    /**
     * 检测代码语言
     */
    private String detectLanguage(String code) {
        if (code == null || code.isEmpty()) {
            return "javascript";
        }
        if (code.contains("<html") || code.contains("<div") || code.contains("<body")) {
            return "html";
        }
        if (code.contains("{") && code.contains(":") && !code.contains("function")) {
            return "css";
        }
        return "javascript";
    }
}
