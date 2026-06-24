package com.port.laayounebadge.dto;

import com.port.laayounebadge.enums.TypeAcces;
import com.port.laayounebadge.enums.Zone;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AccessLogResponse {
    private Long id;
    private Long personnelId;
    private String nomComplet;
    private String cin;
    private String fonction;
    private Zone zone;
    private String numOrdre;
    private TypeAcces typeAcces;
    private String motifAutre;
    private LocalDateTime dateHeure;
    private Boolean valid;
    private String message;
}