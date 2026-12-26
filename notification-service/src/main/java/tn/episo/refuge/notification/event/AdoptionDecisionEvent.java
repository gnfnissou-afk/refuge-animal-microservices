package tn.episo.refuge.notification.event;

/** Même contrat JSON que l'événement publié par adoption-service. */
public record AdoptionDecisionEvent(
        Long adoptionId,
        Long animalId,
        String animalNom,
        String demandeurEmail,
        String decision) {
}
