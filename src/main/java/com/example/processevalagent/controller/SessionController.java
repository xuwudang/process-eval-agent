package com.example.processevalagent.controller;

import com.example.processevalagent.dto.CreateSessionRequest;
import com.example.processevalagent.dto.CreateSessionResponse;
import com.example.processevalagent.dto.SubmitSessionResponse;
import com.example.processevalagent.service.SessionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sessions")
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping
    public CreateSessionResponse createSession(@Valid @RequestBody CreateSessionRequest request) {
        return sessionService.createSession(request);
    }

    @PatchMapping("/{sessionId}/submit")
    public SubmitSessionResponse submitSession(@PathVariable Long sessionId) {
        return sessionService.submitSession(sessionId);
    }
}
