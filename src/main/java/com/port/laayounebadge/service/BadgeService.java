package com.port.laayounebadge.service;

import com.port.laayounebadge.config.AppProperties;
import com.port.laayounebadge.dto.BadgeResponse;
import com.port.laayounebadge.entity.Badge;
import com.port.laayounebadge.entity.Personnel;
import com.port.laayounebadge.enums.BadgeStatus;
import com.port.laayounebadge.exception.BadRequestException;
import com.port.laayounebadge.exception.ResourceNotFoundException;
import com.port.laayounebadge.repository.BadgeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BadgeService {

    private final BadgeRepository badgeRepository;
    private final PersonnelService personnelService;
    private final TokenSignatureService tokenSignatureService;
    private final QrCodeService qrCodeService;
    private final AppProperties appProperties;

    public BadgeResponse generate(Long personnelId) {
        Personnel personnel = personnelService.getPersonnelOrThrow(personnelId);

        if (!personnel.getActive()) {
            throw new BadRequestException("Impossible de générer un badge pour un personnel désactivé");
        }

        // Revoke existing active badge
        badgeRepository.findByPersonnelIdAndStatus(personnelId, BadgeStatus.ACTIVE)
                .ifPresent(existingBadge -> {
                    existingBadge.setStatus(BadgeStatus.REVOKED);
                    badgeRepository.save(existingBadge);
                });

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiration = now.plusDays(appProperties.getJwt().getExpirationDays());

        Badge badge = Badge.builder()
                .personnel(personnel)
                .status(BadgeStatus.ACTIVE)
                .dateCreation(now)
                .dateExpiration(expiration)
                .build();

        // Save first to get ID
        badge = badgeRepository.save(badge);

        // Generate JWT token
        String token = tokenSignatureService.generateToken(badge);
        badge.setQrToken(token);

        // Generate QR code image
        byte[] qrBytes = qrCodeService.generateQrCodeBytes(token, 300, 300);
        String qrPath = qrCodeService.saveQrCode(qrBytes, "badge_" + badge.getId());
        badge.setQrCodePath(qrPath);

        badge = badgeRepository.save(badge);

        return toResponse(badge);
    }

    public BadgeResponse findById(Long id) {
        return toResponse(getBadgeOrThrow(id));
    }

    public List<BadgeResponse> findByPersonnelId(Long personnelId) {
        personnelService.getPersonnelOrThrow(personnelId);
        return badgeRepository.findByPersonnelId(personnelId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public BadgeResponse revoke(Long id) {
        Badge badge = getBadgeOrThrow(id);
        if (badge.getStatus() != BadgeStatus.ACTIVE) {
            throw new BadRequestException("Seul un badge actif peut être révoqué");
        }
        badge.setStatus(BadgeStatus.REVOKED);
        return toResponse(badgeRepository.save(badge));
    }

    public BadgeResponse reactivate(Long id) {
        Badge badge = getBadgeOrThrow(id);
        if (badge.getStatus() == BadgeStatus.ACTIVE) {
            throw new BadRequestException("Ce badge est déjà actif");
        }
        if (!badge.getPersonnel().getActive()) {
            throw new BadRequestException("Impossible de réactiver un badge d'un personnel désactivé");
        }
        // Révoquer l'ancien badge actif s'il existe
        badgeRepository.findByPersonnelIdAndStatus(badge.getPersonnel().getId(), BadgeStatus.ACTIVE)
            .ifPresent(existing -> {
                existing.setStatus(BadgeStatus.REVOKED);
                badgeRepository.save(existing);
            });
        badge.setStatus(BadgeStatus.ACTIVE);
        return toResponse(badgeRepository.save(badge));
    }

    public BadgeResponse markLost(Long id) {
        Badge badge = getBadgeOrThrow(id);
        if (badge.getStatus() != BadgeStatus.ACTIVE) {
            throw new BadRequestException("Seul un badge actif peut être marqué comme perdu");
        }
        badge.setStatus(BadgeStatus.LOST);
        return toResponse(badgeRepository.save(badge));
    }

    public Badge getBadgeOrThrow(Long id) {
        return badgeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Badge introuvable avec l'id: " + id));
    }

    private BadgeResponse toResponse(Badge b) {
        return BadgeResponse.builder()
                .id(b.getId())
                .personnelId(b.getPersonnel().getId())
                .personnelNomComplet(b.getPersonnel().getNomComplet())
                .personnelCin(b.getPersonnel().getCin())
                .personnelFonction(b.getPersonnel().getFonction())
                .personnelNumOrdre(b.getPersonnel().getNumOrdre())
                .qrToken(b.getQrToken())
                .qrCodePath(b.getQrCodePath())
                .status(b.getStatus())
                .dateCreation(b.getDateCreation())
                .dateExpiration(b.getDateExpiration())
                .build();
    }
}
