package com.port.laayounebadge.dto;

import com.port.laayounebadge.enums.Zone;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerificationRequest {

    @NotBlank(message = "Le token QR est obligatoire")
    private String qrToken;

    // Zone optionnelle - si non fournie, on vérifie juste la validité du badge
    private Zone zoneControlee;
}
