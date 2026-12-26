package tn.episo.refuge.animal.dto;

import jakarta.validation.constraints.NotNull;
import tn.episo.refuge.animal.entity.AnimalStatus;

public record AnimalStatusRequest(@NotNull AnimalStatus statut) {
}
