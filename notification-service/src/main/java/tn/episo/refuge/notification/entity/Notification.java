package tn.episo.refuge.notification.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Notification persistée. Le service ne se contente pas d'afficher le message :
 * il enregistre la notification et tente l'envoi d'un e-mail.
 */
@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "destinataire_email", nullable = false, length = 120)
    private String destinataireEmail;

    @Column(nullable = false, length = 180)
    private String sujet;

    @Column(nullable = false, length = 1000)
    private String contenu;

    @Column(nullable = false, length = 40)
    private String type;

    @Column(name = "statut_email", nullable = false, length = 20)
    private String statutEmail;

    @Column(name = "date_creation", nullable = false)
    private Instant dateCreation = Instant.now();

    public Long getId() {
        return id;
    }

    public String getDestinataireEmail() {
        return destinataireEmail;
    }

    public void setDestinataireEmail(String destinataireEmail) {
        this.destinataireEmail = destinataireEmail;
    }

    public String getSujet() {
        return sujet;
    }

    public void setSujet(String sujet) {
        this.sujet = sujet;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getStatutEmail() {
        return statutEmail;
    }

    public void setStatutEmail(String statutEmail) {
        this.statutEmail = statutEmail;
    }

    public Instant getDateCreation() {
        return dateCreation;
    }
}
