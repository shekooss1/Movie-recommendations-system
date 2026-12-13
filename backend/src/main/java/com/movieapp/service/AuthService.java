package com.movieapp.service;

import com.movieapp.dto.*;
import com.movieapp.entity.*;
import com.movieapp.exception.*;
import com.movieapp.repository.*;
import java.util.Optional;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users;
    private final SessionRepository sessions;
    private final PasswordEncoder encoder;

    public AuthService(UserRepository users, SessionRepository sessions, PasswordEncoder encoder) {
        this.users = users;
        this.sessions = sessions;
        this.encoder = encoder;
    }

    public AuthResponse register(RegisterRequest r) {
        if (users.existsByUsername(r.username())) {
            throw new UsernameTakenException("Username already exists");
        }
        User user = users.save(new User(r.username(), encoder.encode(r.password()),
                r.genderI(), r.ageI(), r.occI()));
        return startSession(user);
    }

    public AuthResponse login(LoginRequest r) {
        User user = users.findByUsername(r.username())
                .filter(u -> encoder.matches(r.password(), u.getPasswordHash()))
                .orElseThrow(() -> new InvalidCredentialsException("Wrong username or password"));
        return startSession(user);
    }

    public void logout(String token) { sessions.deleteById(token); }

    public UserDto me(Long userId) {
        return users.findById(userId).map(UserDto::from)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    public Optional<Long> findUserId(String token) {
        return sessions.findById(token).map(Session::getUserId);
    }

    private AuthResponse startSession(User user) {
        String token = UUID.randomUUID().toString();
        sessions.save(new Session(token, user.getId()));
        return new AuthResponse(token, UserDto.from(user));
    }
}
