package com.campusride.repository;

import com.campusride.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findTop30ByTargetRoleInOrderByCreatedAtDesc(List<Notification.TargetRole> roles);
    List<Notification> findTop30ByOrderByCreatedAtDesc();
}
