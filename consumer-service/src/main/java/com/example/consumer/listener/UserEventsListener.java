package com.example.consumer.listener;

import com.example.consumer.model.dto.InboxEvent;
import com.example.consumer.model.dto.Notification;
import com.example.consumer.model.dto.UserCreatedEvent;
import com.example.consumer.repository.InboxEventRepository;
import com.example.consumer.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventsListener {

    private final ObjectMapper objectMapper;
    private final InboxEventRepository inboxEventRepository;
    private final NotificationRepository notificationRepository;

    @KafkaListener(topics = {
            "user-events",
            "audit-events",
            "notification-events",
            "analytics-events"})
    @Transactional
    public void listen(String message) {
        UserCreatedEvent event = readEvent(message);

        if (inboxEventRepository.existsById(event.eventId())) {
            log.info("Дубликат был пропущен: " + message);
            return;
        }

        Notification notification = new Notification();
        notification.setId(UUID.randomUUID());
        notification.setUserId(event.userId());
        notification.setText("Пользователь " + event.name() + " был создан");
        notification.setCreatedAt(LocalDateTime.now());

        notificationRepository.save(notification);

        InboxEvent inboxEvent = new InboxEvent();
        inboxEvent.setEventId(event.eventId());
        inboxEvent.setEventType("USER_CREATED");
        inboxEvent.setProcessedAt(LocalDateTime.now());

        inboxEventRepository.save(inboxEvent);

        log.info(
                "Создано и обработано событие. eventId={}, userId={}, name={}, age={}",
                event.eventId(),
                event.userId(),
                event.name(),
                event.age()
        );
    }

    private UserCreatedEvent readEvent(String message) {
        return objectMapper.readValue(message, UserCreatedEvent.class);
    }
}
