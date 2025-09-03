package com.applaud.fitbite.controller;


import com.applaud.fitbite.dto.LoginUserDto;
import com.applaud.fitbite.dto.RegisterUserDto;
import com.applaud.fitbite.model.User;
import com.applaud.fitbite.responses.GenericResponse;
import com.applaud.fitbite.responses.LoginResponse;
import com.applaud.fitbite.services.AuthService;
import com.applaud.fitbite.services.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RequestMapping("/auth")
@RestController
public class AuthController {
    private final JwtService jwtService;

    private final AuthService authService;

    public AuthController(JwtService jwtService, AuthService authService) {
        this.jwtService = jwtService;
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<GenericResponse> register(@Valid @RequestBody RegisterUserDto registerUserDto) {
        authService.signup(registerUserDto);
        return ResponseEntity.ok(GenericResponse.success("Verification link sent to email. Please check your inbox.", null));
    }

    @GetMapping("/verify-signup")
    public ResponseEntity<GenericResponse> verifySignup(@RequestParam String token) {
        authService.verifySignup(token);
        return ResponseEntity.ok(GenericResponse.success("Account verified successfully", null));
    }


    @PostMapping("/login")
    public ResponseEntity<LoginResponse> authenticate(@RequestBody LoginUserDto loginUserDto){
        User authenticatedUser = authService.authenticate(loginUserDto);
        String jwtToken = jwtService.generateToken(authenticatedUser);
        LoginResponse loginResponse = new LoginResponse(jwtToken, jwtService.getExpirationTime(), authenticatedUser.getId());
        return ResponseEntity.status(HttpStatus.OK).body(loginResponse);
    }
}