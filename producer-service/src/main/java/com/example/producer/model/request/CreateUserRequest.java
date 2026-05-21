package com.example.producer.model.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateUserRequest(
        @NotBlank(message = "Имя не может быть пустым")
        String name,

        @NotNull(message = "Возраст не может быть пустым")
        @Min(value = 1, message = "Возраст не может быть меньше или равен 0")
        Integer age) {
}
