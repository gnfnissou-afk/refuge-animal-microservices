package tn.episo.refuge.auth.dto;

/** DTO de sortie renvoyé après une inscription ou une connexion réussie. */
public record AuthResponse(
        String token,
        String tokenType,
        String username,
        String role,
        long expiresInMs) {
}
