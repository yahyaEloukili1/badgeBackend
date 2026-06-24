package com.port.laayounebadge.dto;

import com.port.laayounebadge.enums.Zone;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VerificationResponse {
    private Boolean valid;
    private String message;
    private String nomComplet;
    private String cin;
    private String fonction;
    private Zone zoneAutorisee;
}
