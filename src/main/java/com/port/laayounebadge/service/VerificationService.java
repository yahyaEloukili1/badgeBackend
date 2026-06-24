package com.port.laayounebadge.service;

import com.port.laayounebadge.dto.VerificationRequest;
import com.port.laayounebadge.dto.VerificationResponse;
import com.port.laayounebadge.entity.Badge;
import com.port.laayounebadge.entity.Personnel;
import com.port.laayounebadge.enums.BadgeStatus;
import com.port.laayounebadge.enums.Zone;
import com.port.laayounebadge.repository.BadgeRepository;
import com.port.laayounebadge.repository.PersonnelRepository;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class VerificationService {

    private final TokenSignatureService tokenSignatureService;
    private final BadgeRepository badgeRepository;
    private final PersonnelRepository personnelRepository;

    public VerificationResponse scan(VerificationRequest request) {

        // 1. Token présent
        if (request.getQrToken() == null || request.getQrToken().isBlank()) {
            return refused("Token QR manquant");
        }

        // 2 & 3. Token lisible + signature valide
        Claims claims;
        try {
            claims = tokenSignatureService.validateAndExtract(request.getQrToken());
        } catch (IllegalArgumentException e) {
            return refused("Signature invalide ou token modifié");
        }

        // 4. Token non expiré (géré par JWT)

        // 5. Badge existe en base
        Long badgeId = tokenSignatureService.extractBadgeId(claims);
        Optional<Badge> badgeOpt = badgeRepository.findById(badgeId);
        if (badgeOpt.isEmpty()) {
            return refused("Badge inexistant");
        }
        Badge badge = badgeOpt.get();

        // 6. Badge ACTIVE
        if (badge.getStatus() != BadgeStatus.ACTIVE) {
            return refused("Badge " + badge.getStatus().name().toLowerCase());
        }

        // 7. Personnel existe
        Personnel personnel = badge.getPersonnel();
        if (personnel == null) {
            return refused("Personnel introuvable");
        }

        // 8. Personnel actif
        if (!personnel.getActive()) {
            return refused("Personnel désactivé");
        }

        // 9. Données du token correspondent à la base
        String cinToken      = tokenSignatureService.extractCin(claims);
        String nomToken      = tokenSignatureService.extractNomComplet(claims);
        String numOrdreToken = tokenSignatureService.extractNumOrdre(claims);
        Zone   zoneToken     = tokenSignatureService.extractZone(claims);

        if (!cinToken.equals(personnel.getCin())
         || !nomToken.equals(personnel.getNomComplet())
         || !numOrdreToken.equals(personnel.getNumOrdre())
         || zoneToken != personnel.getZone()) {
            return refused("Données du badge ne correspondent pas");
        }

        // 10. Si une zone est fournie, on la vérifie — sinon on autorise
        if (request.getZoneControlee() != null
                && request.getZoneControlee() != personnel.getZone()) {
            return refused("Zone non autorisée pour ce badge");
        }

        // ✅ Accès autorisé
        return VerificationResponse.builder()
                .valid(true)
                .message("Accès autorisé")
                .nomComplet(personnel.getNomComplet())
                .cin(personnel.getCin())
                .fonction(personnel.getFonction())
                .zoneAutorisee(personnel.getZone())
                .build();
    }

    private VerificationResponse refused(String reason) {
        log.warn("Accès refusé: {}", reason);
        return VerificationResponse.builder()
                .valid(false)
                .message("Badge invalide, expiré, modifié, révoqué ou non autorisé")
                .build();
    }
}
