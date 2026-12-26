package tn.episo.refuge.refuge.dto;

import java.time.Instant;

/** DTO de sortie : le contrôleur ne renvoie jamais l'entité JPA. */
public record RefugeResponse(
        Long id,
        String nom,
        String ville,
        String adresse,
        String telephone,
        Integer capacite,
        Instant createdAt) {
}
