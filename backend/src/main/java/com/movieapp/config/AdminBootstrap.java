package com.movieapp.config;

import com.movieapp.entity.User;
import com.movieapp.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Creates the admin account from ADMIN_USERNAME / ADMIN_PASSWORD. Does nothing if they are empty. */
@Component
public class AdminBootstrap implements CommandLineRunner {
    private final UserRepository users;
    private final SessionRepository sessions;
    private final PasswordEncoder encoder;
    private final String username;
    private final String password;

    public AdminBootstrap(UserRepository users, SessionRepository sessions, PasswordEncoder encoder,
                          @Value("${admin.username:}") String username,
                          @Value("${admin.password:}") String password) {
        this.users = users;
        this.sessions = sessions;
        this.encoder = encoder;
        this.username = username;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (username.isBlank() || password.length() < 8) return;
        String hash = encoder.encode(password);
        User user = users.findByUsername(username)
                .orElseGet(() -> users.save(new User(username, hash, 0, 0, 0)));
        if (!"ADMIN".equals(user.getRole())) sessions.deleteByUserId(user.getId());  // drop old logins
        user.makeAdmin(hash);
    }
}
