package com.port.laayounebadge.service;

import com.port.laayounebadge.entity.Badge;
import com.port.laayounebadge.enums.BadgeStatus;
import com.port.laayounebadge.repository.BadgeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BadgeSchedulerService {

    private final BadgeRepository badgeRepository;

    /**
     * Vérifie chaque jour à minuit les badges expirés
     * et change leur statut automatiquement en EXPIRED
     */
    @Scheduled(cron = "0 0 0 * * *") // chaque jour à minuit
    public void checkExpiredBadges() {
        log.info("=== Vérification automatique des badges expirés ===");

        List<Badge> activeBadges = badgeRepository.findByStatus(BadgeStatus.ACTIVE);
        int count = 0;

        for (Badge badge : activeBadges) {
            if (badge.getDateExpiration() != null
                    && badge.getDateExpiration().isBefore(LocalDateTime.now())) {

                badge.setStatus(BadgeStatus.EXPIRED);
                badgeRepository.save(badge);
                count++;

                log.info("Badge #{} expiré → statut EXPIRED (Personnel: {})",
                        badge.getId(),
                        badge.getPersonnel().getNomComplet());
            }
        }

        if (count > 0) {
            log.info("{} badge(s) marqué(s) comme EXPIRED", count);
        } else {
            log.info("Aucun badge expiré trouvé");
        }
    }

    /**
     * Vérifie aussi toutes les heures (pour les tests)
     * Peut être désactivé en production
     */
    @Scheduled(cron = "0 0 * * * *") // chaque heure
    public void checkExpiredBadgesHourly() {
        List<Badge> activeBadges = badgeRepository.findByStatus(BadgeStatus.ACTIVE);
        for (Badge badge : activeBadges) {
            if (badge.getDateExpiration() != null
                    && badge.getDateExpiration().isBefore(LocalDateTime.now())) {
                badge.setStatus(BadgeStatus.EXPIRED);
                badgeRepository.save(badge);
                log.info("Badge #{} marqué EXPIRED automatiquement", badge.getId());
            }
        }
    }
}
