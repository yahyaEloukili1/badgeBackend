package com.port.laayounebadge.dto;

import com.port.laayounebadge.enums.Zone;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PersonnelRequest {

    @NotBlank(message = "Le nom complet est obligatoire")
    private String nomComplet;

    @NotBlank(message = "Le CIN est obligatoire")
    private String cin;

    @NotBlank(message = "La fonction est obligatoire")
    private String fonction;

    @NotNull(message = "La zone est obligatoire")
    private Zone zone;

    @NotBlank(message = "Le numéro d'ordre est obligatoire")
    private String numOrdre;
}
