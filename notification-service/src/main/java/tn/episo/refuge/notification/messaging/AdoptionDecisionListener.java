package tn.episo.refuge.notification.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import tn.episo.refuge.notification.event.AdoptionDecisionEvent;
import tn.episo.refuge.notification.service.NotificationService;

/**
 * Consommateur RabbitMQ.
 * adoption-service publie ; ce listener reçoit le message dès qu'il est disponible dans la file,
 * sans que l'administrateur ait à attendre l'envoi de l'e-mail.
 */
@Component
public class AdoptionDecisionListener {

    private final NotificationService notificationService;

    public AdoptionDecisionListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(queues = "${app.rabbit.queue}")
    public void onDecision(AdoptionDecisionEvent event) {
        notificationService.handleDecision(event);
    }
}
