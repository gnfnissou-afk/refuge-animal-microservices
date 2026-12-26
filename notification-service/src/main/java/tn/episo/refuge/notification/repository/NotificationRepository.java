package tn.episo.refuge.notification.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.episo.refuge.notification.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
}
