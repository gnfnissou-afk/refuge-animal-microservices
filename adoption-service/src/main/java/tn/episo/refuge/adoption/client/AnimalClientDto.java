package tn.episo.refuge.adoption.client;

/** Vue minimale de l'animal, suffisante pour vérifier son existence et son statut. */
public record AnimalClientDto(Long id, String nom, String statut, Long refugeId) {
}
