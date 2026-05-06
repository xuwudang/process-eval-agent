package com.example.processevalagent.service;

import com.example.processevalagent.dto.RealtimeEvaluationResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class RealtimeScorePublisher {

    private final SimpMessagingTemplate messagingTemplate;
    private final boolean enabled;

    public RealtimeScorePublisher(SimpMessagingTemplate messagingTemplate,
                                  @Value("${process-eval.realtime.push-enabled:true}") boolean enabled) {
        this.messagingTemplate = messagingTemplate;
        this.enabled = enabled;
    }

    public void publish(Long sessionId, RealtimeEvaluationResponse response) {
        if (!enabled) {
            return;
        }
        messagingTemplate.convertAndSend("/topic/sessions/" + sessionId + "/score", response);
    }
}

