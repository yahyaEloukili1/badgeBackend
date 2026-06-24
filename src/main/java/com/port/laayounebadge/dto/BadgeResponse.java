package com.port.laayounebadge.dto;

import com.port.laayounebadge.enums.BadgeStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class BadgeResponse {
    private Long id;
    private Long personnelId;
    private String personnelNomComplet;
    private String personnelCin;
    private String personnelFonction;
    private String personnelNumOrdre;
    private String qrToken;
    private String qrCodePath;
    private BadgeStatus status;
    private LocalDateTime dateCreation;
    private LocalDateTime dateExpiration;
}
