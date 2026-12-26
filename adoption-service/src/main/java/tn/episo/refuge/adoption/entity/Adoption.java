package tn.episo.refuge.adoption.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Demande d'adoption. animalId et refugeId sont des références logiques
 * vers des entités gérées par d'autres micro-services.
 */
@Entity
@Table(name = "adoptions")
public class Adoption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "animal_id", nullable = false)
    private Long animalId;

    @Column(name = "refuge_id", nullable = false)
    private Long refugeId;

    @Column(name = "demandeur_username", nullable = false, length = 60)
    private String demandeurUsername;

    @Column(name = "demandeur_email", nullable = false, length = 120)
    private String demandeurEmail;

    @Column(nullable = false, length = 30)
    private String telephone;

    @Column(nullable = false, length = 500)
    private String motivation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AdoptionStatus statut;

    @Column(name = "date_demande", nullable = false)
    private Instant dateDemande = Instant.now();

    @Column(name = "date_decision")
    private Instant dateDecision;

    public Long getId() {
        return id;
    }

    public Long getAnimalId() {
        return animalId;
    }

    public void setAnimalId(Long animalId) {
        this.animalId = animalId;
    }

    public Long getRefugeId() {
        return refugeId;
    }

    public void setRefugeId(Long refugeId) {
        this.refugeId = refugeId;
    }

    public String getDemandeurUsername() {
        return demandeurUsername;
    }

    public void setDemandeurUsername(String demandeurUsername) {
        this.demandeurUsername = demandeurUsername;
    }

    public String getDemandeurEmail() {
        return demandeurEmail;
    }

    public void setDemandeurEmail(String demandeurEmail) {
        this.demandeurEmail = demandeurEmail;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getMotivation() {
        return motivation;
    }

    public void setMotivation(String motivation) {
        this.motivation = motivation;
    }

    public AdoptionStatus getStatut() {
        return statut;
    }

    public void setStatut(AdoptionStatus statut) {
        this.statut = statut;
    }

    public Instant getDateDemande() {
        return dateDemande;
    }

    public Instant getDateDecision() {
        return dateDecision;
    }

    public void setDateDecision(Instant dateDecision) {
        this.dateDecision = dateDecision;
    }
}
