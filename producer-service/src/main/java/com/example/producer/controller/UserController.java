package com.example.producer.controller;

import com.example.producer.model.request.CreateUserRequest;
import com.example.producer.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public Boolean createUser(@Valid @RequestBody CreateUserRequest request) {
        return userService.createUser(request);
    }
}
