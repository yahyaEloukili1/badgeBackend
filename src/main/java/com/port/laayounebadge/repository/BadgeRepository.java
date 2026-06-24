package com.port.laayounebadge.repository;

import com.port.laayounebadge.entity.Badge;
import com.port.laayounebadge.enums.BadgeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BadgeRepository extends JpaRepository<Badge, Long> {
    List<Badge> findByPersonnelId(Long personnelId);
    Optional<Badge> findByPersonnelIdAndStatus(Long personnelId, BadgeStatus status);
    List<Badge> findByPersonnelIdAndStatusNot(Long personnelId, BadgeStatus status);
    List<Badge> findByStatus(BadgeStatus status);
}
