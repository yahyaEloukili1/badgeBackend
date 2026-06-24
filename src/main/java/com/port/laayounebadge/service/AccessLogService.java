package com.port.laayounebadge.service;

import com.port.laayounebadge.dto.AccessLogRequest;
import com.port.laayounebadge.dto.AccessLogResponse;
import com.port.laayounebadge.entity.AccessLog;
import com.port.laayounebadge.entity.Badge;
import com.port.laayounebadge.entity.Personnel;
import com.port.laayounebadge.enums.BadgeStatus;
import com.port.laayounebadge.enums.TypeAcces;
import com.port.laayounebadge.enums.Zone;
import com.port.laayounebadge.repository.AccessLogRepository;
import com.port.laayounebadge.repository.BadgeRepository;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccessLogService {

    private final AccessLogRepository accessLogRepository;
    private final BadgeRepository badgeRepository;
    private final TokenSignatureService tokenSignatureService;

    public AccessLogResponse scan(AccessLogRequest request) {

        // 1. Validate token
        if (request.getQrToken() == null || request.getQrToken().isBlank()) {
            return AccessLogResponse.builder()
                    .valid(false)
                    .message("Token QR manquant")
                    .build();
        }

        // 2. Validate JWT signature
        Claims claims;
        try {
            claims = tokenSignatureService.validateAndExtract(request.getQrToken());
        } catch (IllegalArgumentException e) {
            return AccessLogResponse.builder()
                    .valid(false)
                    .message("Badge invalide ou modifié")
                    .build();
        }

        // 3. Get badge
        Long badgeId = tokenSignatureService.extractBadgeId(claims);
        Optional<Badge> badgeOpt = badgeRepository.findById(badgeId);
        if (badgeOpt.isEmpty()) {
            return AccessLogResponse.builder()
                    .valid(false)
                    .message("Badge inexistant")
                    .build();
        }
        Badge badge = badgeOpt.get();

        // 4. Check badge status
        if (badge.getStatus() != BadgeStatus.ACTIVE) {
            return AccessLogResponse.builder()
                    .valid(false)
                    .message("Badge " + badge.getStatus().name().toLowerCase())
                    .build();
        }

        // 5. Check personnel
        Personnel personnel = badge.getPersonnel();
        if (personnel == null || !personnel.getActive()) {
            return AccessLogResponse.builder()
                    .valid(false)
                    .message("Personnel inactif ou introuvable")
                    .build();
        }

        // 6. Validate token data against DB
        String cinToken = tokenSignatureService.extractCin(claims);
        String nomToken = tokenSignatureService.extractNomComplet(claims);
        String numOrdreToken = tokenSignatureService.extractNumOrdre(claims);
        Zone zoneToken = tokenSignatureService.extractZone(claims);

        if (!cinToken.equals(personnel.getCin())
                || !nomToken.equals(personnel.getNomComplet())
                || !numOrdreToken.equals(personnel.getNumOrdre())
                || zoneToken != personnel.getZone()) {
            return AccessLogResponse.builder()
                    .valid(false)
                    .message("Données du badge invalides")
                    .build();
        }

        // 7. Save access log
        AccessLog log = AccessLog.builder()
                .personnel(personnel)
                .badge(badge)
                .typeAcces(request.getTypeAcces())
                .zone(personnel.getZone())
                .dateHeure(LocalDateTime.now())
                .motifAutre(request.getMotifAutre())
                .build();

        accessLogRepository.save(log);

        return AccessLogResponse.builder()
                .valid(true)
                .message("Accès enregistré")
                .personnelId(personnel.getId())
                .nomComplet(personnel.getNomComplet())
                .cin(personnel.getCin())
                .fonction(personnel.getFonction())
                .zone(personnel.getZone())
                .numOrdre(personnel.getNumOrdre())
                .typeAcces(request.getTypeAcces())
                .motifAutre(request.getMotifAutre())
                .dateHeure(LocalDateTime.now())
                .build();
    }

    public List<AccessLogResponse> getAll() {
        return accessLogRepository.findAllByOrderByDateHeureDesc()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<AccessLogResponse> getByPersonnel(Long personnelId) {
        return accessLogRepository.findByPersonnelIdOrderByDateHeureDesc(personnelId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private AccessLogResponse toResponse(AccessLog a) {
        return AccessLogResponse.builder()
                .id(a.getId())
                .personnelId(a.getPersonnel().getId())
                .nomComplet(a.getPersonnel().getNomComplet())
                .cin(a.getPersonnel().getCin())
                .fonction(a.getPersonnel().getFonction())
                .zone(a.getZone())
                .numOrdre(a.getPersonnel().getNumOrdre())
                .typeAcces(a.getTypeAcces())
                .motifAutre(a.getMotifAutre())
                .dateHeure(a.getDateHeure())
                .valid(true)
                .build();
    }
}