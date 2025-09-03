package com.applaud.fitbite.controller;

import com.applaud.fitbite.model.User;
import com.applaud.fitbite.responses.GenericResponse;
import com.applaud.fitbite.services.AuthService;
import com.applaud.fitbite.services.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Controller for handling user-related requests
@RequestMapping("/users")
@RestController
public class UserController {
    private final UserService userService;
    private final AuthService authService;

    public UserController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @GetMapping("/me")
    public ResponseEntity<User> authenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();
        return ResponseEntity.ok(currentUser);

    }

    @GetMapping("/")
    public ResponseEntity<GenericResponse> allUsers() {
        List<User> users = userService.allUsers();
        return ResponseEntity.ok(GenericResponse.success("All users retrieved", users));
    }

    @GetMapping("/health")
    public ResponseEntity<String> apiHealth() {
        return ResponseEntity.status(HttpStatus.OK).body("I'm Healthy!");
    }


}
