package com.example.producer.service;

import com.example.producer.model.dto.OutboxEvent;
import com.example.producer.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OutboxPublisher {

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    private static final List<String> TOPICS = List.of(
            "user-events",
            "audit-events",
            "notification-events",
            "analytics-events");

    @Transactional
    @Scheduled(fixedDelay = 5000)
    public void publishEvents() {
        List<OutboxEvent> events = outboxEventRepository.findTop10ByPublishedFalseOrderByCreatedAtAsc();

        for(OutboxEvent event : events) {
            publishEvent(event);
        }
    }
    private void publishEvent(OutboxEvent event) {
        try {
            for (String topic : TOPICS) {
                kafkaTemplate.send(
                                topic,
                                event.getAggregateId().toString(),
                                event.getPayload())
                        .get();
            }
            event.setPublished(true);
            event.setPublishedAt(LocalDateTime.now());

            outboxEventRepository.save(event);
        } catch (Exception e) {
            throw new RuntimeException("Не удалось отправить outbox event: " + event.getId(), e);
        }
    }
}
