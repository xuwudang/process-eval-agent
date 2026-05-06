package com.example.processevalagent.service;

import com.example.processevalagent.dto.CreateSessionRequest;
import com.example.processevalagent.dto.CreateSessionResponse;
import com.example.processevalagent.dto.SubmitSessionResponse;
import com.example.processevalagent.model.CodingSession;
import com.example.processevalagent.model.Problem;
import com.example.processevalagent.model.enums.SessionStatus;
import com.example.processevalagent.repository.CodingSessionRepository;
import com.example.processevalagent.repository.ProblemRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

@Service
public class SessionService {

    private final CodingSessionRepository sessionRepository;
    private final ProblemRepository problemRepository;
    private final EvaluationService evaluationService;

    public SessionService(CodingSessionRepository sessionRepository,
                          ProblemRepository problemRepository,
                          EvaluationService evaluationService) {
        this.sessionRepository = sessionRepository;
        this.problemRepository = problemRepository;
        this.evaluationService = evaluationService;
    }

    public CreateSessionResponse createSession(CreateSessionRequest request) {
        Problem problem = problemRepository.findById(request.getProblemId())
                .orElseThrow(() -> new IllegalArgumentException("Problem not found"));

        CodingSession session = new CodingSession();
        session.setUserId(request.getUserId());
        session.setProblemId(problem.getId());
        session.setStartTime(LocalDateTime.now());
        session.setStatus(SessionStatus.IN_PROGRESS);
        sessionRepository.save(session);

        CreateSessionResponse response = new CreateSessionResponse();
        response.setSessionId(session.getId());
        response.setProblemId(problem.getId());
        response.setProblemTitle(problem.getTitle());
        response.setStarterCode(problem.getStarterCode());
        return response;
    }

    public SubmitSessionResponse submitSession(Long sessionId) {
        CodingSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        session.setStatus(SessionStatus.SUBMITTED);
        session.setEndTime(LocalDateTime.now());
        sessionRepository.save(session);

        evaluationService.generateFinalReport(sessionId);

        SubmitSessionResponse response = new SubmitSessionResponse();
        response.setSessionId(sessionId);
        response.setStatus(session.getStatus().name());
        response.setReportTriggered(true);
        return response;
    }
}

