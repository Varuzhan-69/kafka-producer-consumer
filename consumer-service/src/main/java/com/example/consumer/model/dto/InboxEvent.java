package com.example.consumer.model.dto;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "inbox_events")
@Getter
@Setter
public class InboxEvent {

    @Id
    private UUID eventId;

    private String eventType;

    private LocalDateTime processedAt;
}
