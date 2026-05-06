package com.example.processevalagent.repository;

import com.example.processevalagent.model.CodingSession;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CodingSessionRepository extends JpaRepository<CodingSession, Long> {
    List<CodingSession> findByUserId(Long userId);
}
