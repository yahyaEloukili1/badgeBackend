package com.port.laayounebadge.service;

import com.port.laayounebadge.config.AppProperties;
import com.port.laayounebadge.entity.Badge;
import com.port.laayounebadge.enums.Zone;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class TokenSignatureService {

    private final AppProperties appProperties;

    private Key getSigningKey() {
        byte[] keyBytes = appProperties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8);
        // Pad key if necessary to 256 bits minimum
        if (keyBytes.length < 32) {
            byte[] padded = new byte[32];
            System.arraycopy(keyBytes, 0, padded, 0, keyBytes.length);
            keyBytes = padded;
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(Badge badge) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("badgeId", badge.getId());
        claims.put("personnelId", badge.getPersonnel().getId());
        claims.put("cin", badge.getPersonnel().getCin());
        claims.put("nomComplet", badge.getPersonnel().getNomComplet());
        claims.put("zone", badge.getPersonnel().getZone().name());
        claims.put("numOrdre", badge.getPersonnel().getNumOrdre());
        claims.put("dateCreation", badge.getDateCreation().toString());
        claims.put("dateExpiration", badge.getDateExpiration().toString());

        Date expiration = Date.from(badge.getDateExpiration()
                .atZone(ZoneId.systemDefault()).toInstant());

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(new Date())
                .setExpiration(expiration)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims validateAndExtract(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            throw new IllegalArgumentException("Token expiré");
        } catch (JwtException e) {
            throw new IllegalArgumentException("Token invalide ou signature incorrecte: " + e.getMessage());
        }
    }

    public Long extractBadgeId(Claims claims) {
        return ((Number) claims.get("badgeId")).longValue();
    }

    public Long extractPersonnelId(Claims claims) {
        return ((Number) claims.get("personnelId")).longValue();
    }

    public String extractCin(Claims claims) {
        return (String) claims.get("cin");
    }

    public String extractNomComplet(Claims claims) {
        return (String) claims.get("nomComplet");
    }

    public Zone extractZone(Claims claims) {
        return Zone.valueOf((String) claims.get("zone"));
    }

    public String extractNumOrdre(Claims claims) {
        return (String) claims.get("numOrdre");
    }
}
