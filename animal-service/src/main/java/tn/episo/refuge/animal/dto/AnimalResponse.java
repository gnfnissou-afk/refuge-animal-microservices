package tn.episo.refuge.animal.dto;

import java.time.Instant;

import tn.episo.refuge.animal.entity.AnimalStatus;

public record AnimalResponse(
        Long id,
        String nom,
        String espece,
        String race,
        Integer age,
        String sexe,
        AnimalStatus statut,
        Long refugeId,
        String description,
        Instant createdAt) {
}
