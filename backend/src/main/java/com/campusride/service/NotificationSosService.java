package com.campusride.service;

import com.campusride.dto.ActionDtos.*;
import com.campusride.model.*;
import com.campusride.repository.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class NotificationSosService {

    private final NotificationRepository notificationRepository;
    private final SosAlertRepository sosAlertRepository;
    private final StudentRepository studentRepository;
    private final DriverRepository driverRepository;
    private final AdministratorRepository administratorRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public NotificationSosService(
            NotificationRepository notificationRepository,
            SosAlertRepository sosAlertRepository,
            StudentRepository studentRepository,
            DriverRepository driverRepository,
            AdministratorRepository administratorRepository,
            SimpMessagingTemplate messagingTemplate) {
        this.notificationRepository = notificationRepository;
        this.sosAlertRepository = sosAlertRepository;
        this.studentRepository = studentRepository;
        this.driverRepository = driverRepository;
        this.administratorRepository = administratorRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public Notification createAndBroadcast(
            String title,
            String message,
            Notification.NotificationType type,
            Notification.TargetRole targetRole,
            String senderName,
            String senderRole,
            Bus bus) {
        Notification n = new Notification();
        n.setTitle(title);
        n.setMessage(message);
        n.setType(type);
        n.setTargetRole(targetRole);
        n.setSenderName(senderName);
        n.setSenderRole(senderRole);
        n.setBus(bus);
        Notification saved = notificationRepository.save(n);

        messagingTemplate.convertAndSend("/topic/notifications", Map.of(
                "id", saved.getId(),
                "title", saved.getTitle(),
                "message", saved.getMessage(),
                "type", saved.getType().name(),
                "targetRole", saved.getTargetRole().name(),
                "senderName", saved.getSenderName() != null ? saved.getSenderName() : "System",
                "createdAt", saved.getCreatedAt().toString()
        ));
        return saved;
    }

    public List<Notification> getNotificationsForRole(Role role) {
        if (role == Role.ADMIN) {
            return notificationRepository.findTop30ByOrderByCreatedAtDesc();
        }
        Notification.TargetRole target = role == Role.DRIVER
                ? Notification.TargetRole.DRIVER
                : Notification.TargetRole.STUDENT;
        return notificationRepository.findTop30ByTargetRoleInOrderByCreatedAtDesc(
                List.of(Notification.TargetRole.ALL, target));
    }

    @Transactional
    public SosAlert triggerSos(String email, Role role, SosRequest req) {
        String name = email;
        Bus bus = null;

        if (role == Role.STUDENT) {
            Student s = studentRepository.findByEmailIgnoreCase(email).orElse(null);
            if (s != null) {
                name = s.getFullName();
                bus = s.getAssignedBus();
            }
        } else if (role == Role.DRIVER) {
            Driver d = driverRepository.findByEmailIgnoreCase(email).orElse(null);
            if (d != null) {
                name = d.getFullName();
                bus = d.getAssignedBus();
            }
        } else {
            Administrator a = administratorRepository.findByEmailIgnoreCase(email).orElse(null);
            if (a != null) {
                name = a.getFullName();
            }
        }

        SosAlert alert = new SosAlert();
        alert.setReporterEmail(email);
        alert.setReporterName(name);
        alert.setReporterRole(role);
        alert.setBus(bus);
        alert.setLatitude(req.getLatitude());
        alert.setLongitude(req.getLongitude());
        alert.setMessage(req.getMessage());
        alert.setStatus(SosAlert.SosStatus.ACTIVE);

        SosAlert saved = sosAlertRepository.save(alert);

        createAndBroadcast(
                "EMERGENCY SOS ALERT",
                name + " (" + role.name() + ") triggered an SOS alert"
                        + (bus != null ? " on " + bus.getBusNumber() : "") + ".",
                Notification.NotificationType.SOS,
                Notification.TargetRole.ADMIN,
                name,
                role.name(),
                bus);

        messagingTemplate.convertAndSend("/topic/sos", Map.of(
                "id", saved.getId(),
                "reporterName", saved.getReporterName(),
                "reporterRole", saved.getReporterRole().name(),
                "busNumber", bus != null ? bus.getBusNumber() : "N/A",
                "latitude", saved.getLatitude() != null ? saved.getLatitude() : 18.4485,
                "longitude", saved.getLongitude() != null ? saved.getLongitude() : 73.8242,
                "message", saved.getMessage() != null ? saved.getMessage() : "SOS Alert",
                "status", saved.getStatus().name(),
                "createdAt", saved.getCreatedAt().toString()
        ));

        return saved;
    }

    public List<SosAlert> getAllSosAlerts() {
        return sosAlertRepository.findByOrderByCreatedAtDesc();
    }

    @Transactional
    public SosAlert updateSosStatus(Long id, SosAlert.SosStatus status) {
        SosAlert alert = sosAlertRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("SOS Alert not found."));
        alert.setStatus(status);
        if (status == SosAlert.SosStatus.RESOLVED) {
            alert.setResolvedAt(Instant.now());
        }
        return sosAlertRepository.save(alert);
    }
}
