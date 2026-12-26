package tn.episo.refuge.adoption.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AdoptionRequest(
        @NotNull Long animalId,
        @NotBlank @Email String demandeurEmail,
        @NotBlank String telephone,
        @NotBlank @Size(min = 10, max = 500) String motivation) {
}
