package tn.episo.refuge.animal.entity;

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
 * Entité Animal. refugeId référence un refuge d'un autre micro-service :
 * il n'y a pas de clé étrangère SQL entre deux bases distinctes.
 */
@Entity
@Table(name = "animals")
public class Animal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nom;

    @Column(nullable = false, length = 40)
    private String espece;

    @Column(length = 80)
    private String race;

    @Column(nullable = false)
    private Integer age;

    @Column(nullable = false, length = 10)
    private String sexe;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AnimalStatus statut;

    @Column(name = "refuge_id", nullable = false)
    private Long refugeId;

    @Column(length = 400)
    private String description;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEspece() {
        return espece;
    }

    public void setEspece(String espece) {
        this.espece = espece;
    }

    public String getRace() {
        return race;
    }

    public void setRace(String race) {
        this.race = race;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getSexe() {
        return sexe;
    }

    public void setSexe(String sexe) {
        this.sexe = sexe;
    }

    public AnimalStatus getStatut() {
        return statut;
    }

    public void setStatut(AnimalStatus statut) {
        this.statut = statut;
    }

    public Long getRefugeId() {
        return refugeId;
    }

    public void setRefugeId(Long refugeId) {
        this.refugeId = refugeId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
