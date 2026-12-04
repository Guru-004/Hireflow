package com.guru.hireflow.dto;

public class LoginResponse {

    private String token;
    private UserResponse user;
    /*
    token → the JWT we'll generate after successful login.
    user → the user's safe information (ID, name, email).
    */

    public LoginResponse(String token, UserResponse user) {
        this.token = token;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public UserResponse getUser() {
        return user;
    }
}
