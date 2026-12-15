package org.tasktracker.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.tasktracker.dto.request.LoginRequest;
import org.tasktracker.dto.response.LoginResponse;
import org.tasktracker.dto.request.RegistrationRequest;
import org.tasktracker.repository.RefreshTokenRepository;
import org.tasktracker.service.JWTService;
import org.tasktracker.service.RefreshTokenService;
import org.tasktracker.service.AuthService;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private JWTService jwtService;

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@Valid @RequestBody  RegistrationRequest request) {
        authService.registerUser(request);
        return ResponseEntity.ok("User Registered Successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(@Valid @RequestBody LoginRequest request){
        LoginResponse isAuthenticated = authService.login(request);
        return ResponseEntity.ok(isAuthenticated);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<LoginResponse> refreshToken(@RequestParam String refreshToken) {
        LoginResponse response = refreshTokenService.refreshAccessToken(refreshToken);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logoutUser(@RequestParam String refreshToken) {
        authService.logout(refreshToken);
        return ResponseEntity.ok("User logged out successfully");
    }
}