package com.port.laayounebadge.dto;

import com.port.laayounebadge.enums.TypeAcces;
import com.port.laayounebadge.enums.Zone;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AccessLogRequest {

    @NotBlank(message = "Le token QR est obligatoire")
    private String qrToken;

    @NotNull(message = "Le type d'accès est obligatoire")
    private TypeAcces typeAcces;

    private String motifAutre;
}