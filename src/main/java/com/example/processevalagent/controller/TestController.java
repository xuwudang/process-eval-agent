package com.example.processevalagent.controller;

import com.example.processevalagent.service.ai.AiScoreClient;
import com.example.processevalagent.model.enums.DimensionCode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/test")
public class TestController {

    private final AiScoreClient aiScoreClient;

    public TestController(AiScoreClient aiScoreClient) {
        this.aiScoreClient = aiScoreClient;
    }

    @GetMapping("/ai-status")
    public Map<String, Object> testAiStatus() {
        Map<String, Object> result = new HashMap<>();
        
        // 检查 AI 客户端类型
        result.put("clientType", aiScoreClient.getClass().getSimpleName());
        result.put("isNoopClient", aiScoreClient.getClass().getSimpleName().contains("Noop"));
        
        // 测试 AI 评分
        String testPrompt = "请评价以下代码的规范性：\n```javascript\nconsole.log('hello');\n```";
        
        try {
            long startTime = System.currentTimeMillis();
            var scoreOpt = aiScoreClient.scoreDimension(DimensionCode.CODE_STANDARDS, testPrompt);
            long endTime = System.currentTimeMillis();
            
            result.put("testPrompt", testPrompt);
            result.put("scorePresent", scoreOpt.isPresent());
            result.put("score", scoreOpt.orElse(null));
            result.put("responseTime", (endTime - startTime) + "ms");
            result.put("status", "success");
            
            if (scoreOpt.isPresent()) {
                double score = scoreOpt.get();
                if (score >= 90) {
                    result.put("evaluation", "优秀");
                } else if (score >= 70) {
                    result.put("evaluation", "良好");
                } else if (score >= 60) {
                    result.put("evaluation", "及格");
                } else {
                    result.put("evaluation", "需要改进");
                }
            }
            
        } catch (Exception e) {
            result.put("status", "error");
            result.put("error", e.getMessage());
            result.put("errorType", e.getClass().getSimpleName());
        }
        
        return result;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "ok");
        result.put("timestamp", System.currentTimeMillis());
        return result;
    }
}
