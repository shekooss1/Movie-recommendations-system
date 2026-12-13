package com.movieapp.controller;

import com.movieapp.auth.CurrentUser;
import com.movieapp.dto.*;
import com.movieapp.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) { this.auth = auth; }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return auth.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return auth.login(request);
    }

    @PostMapping("/logout")
    public void logout(@RequestHeader("Authorization") String header) {
        auth.logout(header.substring(7));
    }

    @GetMapping("/me")
    public UserDto me(HttpServletRequest request) {
        return auth.me(CurrentUser.id(request));
    }
}
