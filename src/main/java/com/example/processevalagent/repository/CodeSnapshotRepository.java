package com.example.processevalagent.repository;

import com.example.processevalagent.model.CodeSnapshot;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CodeSnapshotRepository extends JpaRepository<CodeSnapshot, Long> {
    List<CodeSnapshot> findBySessionIdOrderByTimestampAsc(Long sessionId);

    List<CodeSnapshot> findBySessionIdAndTimestampAfterOrderByTimestampAsc(Long sessionId, LocalDateTime timestamp);
}
