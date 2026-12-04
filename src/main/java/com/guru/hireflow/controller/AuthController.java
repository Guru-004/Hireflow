package com.guru.hireflow.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import com.guru.hireflow.service.UserService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.ResponseEntity;

import com.guru.hireflow.dto.RegisterRequest;
import com.guru.hireflow.dto.UserResponse;

import jakarta.validation.Valid;

import com.guru.hireflow.dto.LoginRequest;
import com.guru.hireflow.dto.LoginResponse;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
    this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
        @Valid @RequestBody RegisterRequest request) {

        UserResponse response = userService.registerUser(
            request.getName(),
            request.getEmail(),
            request.getPassword()
    );

        return ResponseEntity.status(201).body(response);
}

@PostMapping("/login")
public ResponseEntity<LoginResponse> login(
        @Valid @RequestBody LoginRequest request) {

    LoginResponse response = userService.loginUser(
            request.getEmail(),
            request.getPassword()
    );

    return ResponseEntity.ok(response);
}

}

/*
@PostMapping("/register") → handles POST requests at /api/auth/register.

@RequestBody → converts incoming JSON into a RegisterRequest Java object.

@Valid → triggers the validation rules we added.

userService.registerUser(...) → sends the data to our business logic.

ResponseEntity<UserResponse> → allows us to control the HTTP response.

status(201) → returns 201 Created, meaning registration succeeded and a resource was created.

.body(response) → sends the safe user details back as JSON.
*/
