package tn.episo.refuge.adoption.dto;

import java.time.Instant;

import tn.episo.refuge.adoption.entity.AdoptionStatus;

public record AdoptionResponse(
        Long id,
        Long animalId,
        Long refugeId,
        String demandeurUsername,
        String demandeurEmail,
        String telephone,
        String motivation,
        AdoptionStatus statut,
        Instant dateDemande,
        Instant dateDecision) {
}
