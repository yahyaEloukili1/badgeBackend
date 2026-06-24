package com.port.laayounebadge.dto;

import com.port.laayounebadge.enums.Zone;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PersonnelResponse {
    private Long id;
    private String nomComplet;
    private String cin;
    private String fonction;
    private Zone zone;
    private String photoPath;
    private String numOrdre;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
