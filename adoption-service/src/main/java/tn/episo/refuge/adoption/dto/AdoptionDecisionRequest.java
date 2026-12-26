package tn.episo.refuge.adoption.dto;

import jakarta.validation.constraints.NotNull;
import tn.episo.refuge.adoption.entity.AdoptionStatus;

public record AdoptionDecisionRequest(@NotNull AdoptionStatus statut) {
}
