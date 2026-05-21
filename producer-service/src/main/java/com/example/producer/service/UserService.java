package com.example.producer.service;

import com.example.producer.model.dto.OutboxEvent;
import com.example.producer.model.dto.User;
import com.example.producer.model.request.CreateUserRequest;
import com.example.producer.repository.OutboxEventRepository;
import com.example.producer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final OutboxEventRepository outboxEventRepository;

    @Transactional
    public Boolean createUser (CreateUserRequest request) {
        User user = new User();
        user.setAge(request.age());
        user.setName(request.name());
        user.setId(UUID.randomUUID());

        userRepository.save(user);

        UUID eventId = UUID.randomUUID();

        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setId(UUID.randomUUID());
        outboxEvent.setAggregateType("USER");
        outboxEvent.setAggregateId(user.getId());
        outboxEvent.setEventType("USER_CREATED");
        outboxEvent.setPayload("""
                {
                  "eventId": "%s",
                  "userId": "%s",
                  "name": "%s",
                  "age": %d
                }
                """.formatted(
                eventId,
                user.getId(),
                user.getName(),
                user.getAge()
        ));
        outboxEvent.setPublished(false);
        outboxEvent.setCreatedAt(LocalDateTime.now());

        outboxEventRepository.save(outboxEvent);

        return true;
    }
}
