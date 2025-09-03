package com.applaud.fitbite.services;

import com.applaud.fitbite.exceptions.ResourceNotFoundException;
import com.applaud.fitbite.model.User;
import com.applaud.fitbite.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    public UserService(UserRepository userRepository, EmailService emailService) {
        this.userRepository = userRepository;
    }

    public List<User> allUsers() {
        List<User> users = new ArrayList<>();
        userRepository.findAll().forEach(users::add);
        return users;
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).get();
    }

    public User getUserByUsername(String username) {
        return userRepository.findUserByUsername(username).get();
    }



}
