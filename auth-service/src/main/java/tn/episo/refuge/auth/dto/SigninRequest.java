package tn.episo.refuge.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record SigninRequest(
        @NotBlank String username,
        @NotBlank String password) {
}
