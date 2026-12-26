package tn.episo.refuge.notification.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.episo.refuge.notification.dto.NotificationResponse;
import tn.episo.refuge.notification.entity.Notification;
import tn.episo.refuge.notification.event.AdoptionDecisionEvent;
import tn.episo.refuge.notification.repository.NotificationRepository;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notifications;
    private final JavaMailSender mailSender;
    private final String from;

    public NotificationService(
            NotificationRepository notifications,
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String from) {
        this.notifications = notifications;
        this.mailSender = mailSender;
        this.from = from;
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> findAll() {
        return notifications.findAll().stream().map(this::toResponse).toList();
    }

    /**
     * Traitement du message consommé.
     * 1. On construit un texte métier.
     * 2. On tente l'envoi SMTP vers Mailpit.
     * 3. On enregistre la notification, y compris si l'e-mail échoue, pour garder une trace.
     */
    @Transactional
    public void handleDecision(AdoptionDecisionEvent event) {
        boolean approved = "APPROUVEE".equals(event.decision());
        String sujet = approved
                ? "Votre demande d'adoption est acceptée"
                : "Votre demande d'adoption est refusée";
        String decisionLabel = approved ? "approuvée" : "refusée";
        String contenu = "Bonjour, la demande n°" + event.adoptionId()
                + " concernant " + event.animalNom()
                + " a été " + decisionLabel + ".";

        String statutEmail = "ENVOYE";
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(event.demandeurEmail());
            message.setSubject(sujet);
            message.setText(contenu);
            mailSender.send(message);
        } catch (Exception ex) {
            statutEmail = "ECHEC";
            log.warn("E-mail non envoyé pour la demande {} : {}", event.adoptionId(), ex.getMessage());
        }

        Notification notification = new Notification();
        notification.setDestinataireEmail(event.demandeurEmail());
        notification.setSujet(sujet);
        notification.setContenu(contenu);
        notification.setType("ADOPTION_" + event.decision());
        notification.setStatutEmail(statutEmail);
        notifications.save(notification);
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(notification.getId(), notification.getDestinataireEmail(),
                notification.getSujet(), notification.getContenu(), notification.getType(),
                notification.getStatutEmail(), notification.getDateCreation());
    }
}
