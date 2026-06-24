package com.port.laayounebadge.repository;

import com.port.laayounebadge.entity.AccessLog;
import com.port.laayounebadge.enums.TypeAcces;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AccessLogRepository extends JpaRepository<AccessLog, Long> {
    List<AccessLog> findByPersonnelIdOrderByDateHeureDesc(Long personnelId);
    List<AccessLog> findAllByOrderByDateHeureDesc();
    List<AccessLog> findByDateHeureBetweenOrderByDateHeureDesc(LocalDateTime start, LocalDateTime end);
}