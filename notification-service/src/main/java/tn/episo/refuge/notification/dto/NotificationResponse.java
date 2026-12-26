package tn.episo.refuge.notification.dto;

import java.time.Instant;

public record NotificationResponse(
        Long id,
        String destinataireEmail,
        String sujet,
        String contenu,
        String type,
        String statutEmail,
        Instant dateCreation) {
}
