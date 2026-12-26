package tn.episo.refuge.adoption.event;

/**
 * Message publié sur RabbitMQ. Les noms de champs JSON doivent rester identiques
 * côté notification-service, car les deux services n'ont pas de classe partagée.
 */
public record AdoptionDecisionEvent(
        Long adoptionId,
        Long animalId,
        String animalNom,
        String demandeurEmail,
        String decision) {
}
