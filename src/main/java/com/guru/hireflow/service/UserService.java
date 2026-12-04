package com.guru.hireflow.service;

import com.guru.hireflow.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.guru.hireflow.entity.User;
import com.guru.hireflow.dto.UserResponse;
import com.guru.hireflow.exception.EmailAlreadyExistsException;
import com.guru.hireflow.exception.InvalidCredentialsException;

import com.guru.hireflow.service.JwtService;
import com.guru.hireflow.dto.LoginResponse;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    public UserService(UserRepository userRepository,
                   PasswordEncoder passwordEncoder,
                   JwtService jwtService) {

    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
}

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    public UserResponse registerUser(String name, String email, String password) {

    /*if (userRepository.existsByEmail(email)) {
        throw new RuntimeException("Email already registered");
    }*/

    email = email.trim().toLowerCase();
    if (userRepository.existsByEmail(email)) {
    throw new EmailAlreadyExistsException("Email already registered");
}

    User user = new User();
    user.setName(name);
    user.setEmail(email);
    user.setPasswordHash(passwordEncoder.encode(password));

    User savedUser = userRepository.save(user);

    return new UserResponse(
        savedUser.getId(),
        savedUser.getName(),
        savedUser.getEmail()
);
}

public LoginResponse loginUser(String email, String password) {

    email = email.trim().toLowerCase();

    User user = userRepository.findByEmail(email);

    if (user == null) {
        throw new InvalidCredentialsException("Invalid email or password");
    }

    if (!passwordEncoder.matches(password, user.getPasswordHash())) {
        throw new InvalidCredentialsException("Invalid email or password");
    }

    String token = jwtService.generateToken(user.getId(), user.getEmail());
    return new LoginResponse(token,new UserResponse( 
            user.getId(),
            user.getName(),
            user.getEmail()
    ));
}

}

/*
Frontend sends:
Name: Guru
Email: guru@gmail.com
Password: MyPassword123
          │
          ▼
     UserService
    registerUser()
          │
          ▼
 Check email exists?
          │
      No → Continue
          │
          ▼
   new User()
 Creates object in memory
          │
          ▼
   Set name and email
   Hash the password
          │
          ▼
 userRepository.save(user)
          │
          ▼
       MySQL
   Inserts new record
   Generates ID = 1
          │
          ▼
    savedUser returned
          │
          ▼
 new UserResponse(...)
          │
          ▼
 Returns safe data
 ID, Name, Email
*/
