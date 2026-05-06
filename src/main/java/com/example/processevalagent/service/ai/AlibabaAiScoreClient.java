package com.example.processevalagent.service.ai;

import com.example.processevalagent.model.enums.DimensionCode;
import java.util.Optional;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "process-eval.ai", name = "enabled", havingValue = "true")
public class AlibabaAiScoreClient implements AiScoreClient {

    private final ChatClient chatClient;

    public AlibabaAiScoreClient(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @Override
    public Optional<Double> scoreDimension(DimensionCode dimensionCode, String prompt) {
        try {
            System.out.println("[AI Score] Calling AI for dimension: " + dimensionCode);
            
            String response = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
            
            System.out.println("[AI Score] Raw response: " + response);
            
            if (response == null || response.isEmpty()) {
                System.out.println("[AI Score] Empty response");
                return Optional.empty();
            }
            
            // 尝试从响应中提取分数
            Double score = extractScore(response);
            if (score != null) {
                System.out.println("[AI Score] Extracted score: " + score);
                return Optional.of(Math.max(0, Math.min(100, score)));
            }
            
            System.out.println("[AI Score] Failed to extract score");
            return Optional.empty();
        } catch (Exception ex) {
            System.err.println("[AI Score] Error: " + ex.getMessage());
            ex.printStackTrace();
            return Optional.empty();
        }
    }

    private Double extractScore(String response) {
        if (response == null || response.isEmpty()) {
            return null;
        }
        
        // 1. 尝试匹配 JSON 格式的分数
        String[] jsonPatterns = {
            "\"score\"\\s*:\\s*(\\d+\\.?\\d*)",
            "\"overall_score\"\\s*:\\s*(\\d+\\.?\\d*)",
            "\"total_score\"\\s*:\\s*(\\d+\\.?\\d*)"
        };
        
        for (String pattern : jsonPatterns) {
            java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher m = p.matcher(response);
            if (m.find()) {
                try {
                    double score = Double.parseDouble(m.group(1));
                    System.out.println("[AI Score] Found JSON score: " + score);
                    return score;
                } catch (NumberFormatException e) {
                    continue;
                }
            }
        }
        
        // 2. 尝试匹配中文格式的分数（如："评分：85" 或 "得分：75.5"）
        String[] chinesePatterns = {
            "评分[：:]\\s*(\\d+\\.?\\d*)",
            "得分[：:]\\s*(\\d+\\.?\\d*)",
            "分数[：:]\\s*(\\d+\\.?\\d*)"
        };
        
        for (String pattern : chinesePatterns) {
            java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher m = p.matcher(response);
            if (m.find()) {
                try {
                    double score = Double.parseDouble(m.group(1));
                    System.out.println("[AI Score] Found Chinese format score: " + score);
                    return score;
                } catch (NumberFormatException e) {
                    continue;
                }
            }
        }
        
        // 3. 如果没有找到明确格式，尝试提取所有数字并取第一个合理的分数
        java.util.regex.Pattern simplePattern = java.util.regex.Pattern.compile("(\\d{2,3}(?:\\.\\d+)?)");
        java.util.regex.Matcher matcher = simplePattern.matcher(response);
        while (matcher.find()) {
            try {
                double score = Double.parseDouble(matcher.group(1));
                if (score >= 0 && score <= 100) {
                    System.out.println("[AI Score] Found simple number score: " + score);
                    return score;
                }
            } catch (NumberFormatException e) {
                // ignore
            }
        }
        
        System.out.println("[AI Score] No valid score found in response");
        return null;
    }
}


