package com.example.consumer.model.dto;

import java.util.UUID;

public record UserCreatedEvent(UUID eventId, UUID userId, String name, Integer age) {
}
