package com.alif.cardspend.user.seed;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.alif.cardspend.user.entity.User;
import com.alif.cardspend.user.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class UserSeeder implements ApplicationRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public UserSeeder(UserRepository users, PasswordEncoder encoder,
            @Value("${app.seed-user.email:}") String email,
            @Value("${app.seed-user.password:}") String password) {
        this.users = users;
        this.encoder = encoder;
        this.email = email;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank()) {
            log.warn("APP_USER_EMAIL or APP_USER_PASSWORD is not set, no user seeded");
            return;
        }
        if (users.existsByEmail(User.normaliseEmail(email))) {
            return;
        }
        users.save(new User(email, encoder.encode(password)));
        log.info("Seeded user {}", User.normaliseEmail(email));
    }
}
