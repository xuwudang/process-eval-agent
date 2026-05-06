package com.example.processevalagent.repository;

import com.example.processevalagent.model.BehaviorEvent;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BehaviorEventRepository extends JpaRepository<BehaviorEvent, Long> {
    List<BehaviorEvent> findBySessionIdOrderByTimestampAsc(Long sessionId);
}
