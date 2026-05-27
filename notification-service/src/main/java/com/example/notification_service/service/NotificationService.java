package com.example.notification_service.service;

import com.example.notification_service.entity.NotificationLog;
import com.example.notification_service.repository.NotificationRepository;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationRepository notificationRepository;

    // This method automatically runs whenever a message hits the notificationTopic
    @KafkaListener(topics = "notificationTopic", groupId = "notificationGroup")
    public void consumeOrderNotification(String message) {

        // 1. Log to the console (Simulating sending an email/SMS)
        log.info("🔔 NEW NOTIFICATION RECEIVED: {}", message);
        log.info("📧 Sending email to customer...");

        // 2. Save it to our database for history
        NotificationLog notificationLog = new NotificationLog();
        notificationLog.setMessage(message);
        notificationLog.setTimestamp(LocalDateTime.now());

        notificationRepository.save(notificationLog);
    }
}
