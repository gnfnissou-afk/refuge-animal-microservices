package tn.episo.refuge.animal.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO utilisé entre la couche présentation (contrôleur) et la couche métier.
 * L'entité JPA ne traverse jamais cette frontière.
 */
public record AnimalRequest(
        @NotBlank String nom,
        @NotBlank String espece,
        String race,
        @NotNull @Min(0) Integer age,
        @NotBlank String sexe,
        @NotNull Long refugeId,
        String description) {
}
