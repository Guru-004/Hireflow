package com.guru.hireflow.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.security.core.Authentication;

@RestController
public class TestController {

    @GetMapping("/api/test/protected")
    public String protectedTest(Authentication authentication) {
        return "Authenticated as: " + authentication.getName();
    }
}
