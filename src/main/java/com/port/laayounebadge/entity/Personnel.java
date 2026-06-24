package com.port.laayounebadge.entity;

import com.port.laayounebadge.enums.Zone;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "personnels")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Personnel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom complet est obligatoire")
    @Column(nullable = false)
    private String nomComplet;

    @NotBlank(message = "Le CIN est obligatoire")
    @Column(nullable = false, unique = true)
    private String cin;

    @NotBlank(message = "La fonction est obligatoire")
    @Column(nullable = false)
    private String fonction;

    @NotNull(message = "La zone est obligatoire")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Zone zone;

    @Column(name = "photo_path")
    private String photoPath;

    @NotBlank(message = "Le numéro d'ordre est obligatoire")
    @Column(nullable = false, unique = true)
    private String numOrdre;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "personnel", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Badge> badges;
}
