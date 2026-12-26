package tn.episo.refuge.refuge.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** DTO d'entrée entre le contrôleur et le service métier. */
public record RefugeRequest(
        @NotBlank String nom,
        @NotBlank String ville,
        @NotBlank String adresse,
        @NotBlank String telephone,
        @NotNull @Min(1) Integer capacite) {
}
