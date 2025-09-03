package com.applaud.fitbite.controller;

import com.applaud.fitbite.dto.PasswordResetDto;
import com.applaud.fitbite.exceptions.AuthenticationException;
import com.applaud.fitbite.exceptions.ResourceNotFoundException;
import com.applaud.fitbite.exceptions.ServiceException;
import com.applaud.fitbite.services.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

@Controller
@RequestMapping("/")
public class PasswordController {
    private final AuthService authService;

    public PasswordController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody PasswordResetDto passwordResetDto) {
        try {
            authService.initiatePasswordReset(passwordResetDto.getEmail());
            return ResponseEntity.ok("Password reset link sent to your email.");
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (ServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("/reset-password")
    public String showResetPasswordPage(@RequestParam("token") String token, Model model) {
        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(
            @RequestParam("token") String token,
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword,
            Model model) {

        model.addAttribute("token", token);

        // Validate passwords match
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match!");
            return "reset-password";
        }

        try {
            authService.resetPasswordWithValidation(token, newPassword);
            model.addAttribute("success", "Password reset successfully!");
        } catch (AuthenticationException e) {
            model.addAttribute("error", e.getMessage()); // Capture password validation error
        } catch (ResourceNotFoundException e) {
            model.addAttribute("error", e.getMessage()); // token not found
        } catch (ServiceException e) {
            model.addAttribute("error", "Internal server error. Please try again.");
        }

        return "reset-password";
    }



}
