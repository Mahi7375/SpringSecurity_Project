package com.spring.SecurityDemo.config;

import com.spring.SecurityDemo.entity.User;
import com.spring.SecurityDemo.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitialized {
    @Bean
    public CommandLineRunner seedUsers(UserRepository userRepository,
                                       PasswordEncoder passwordEncoder) {
        return args -> {

            if (!userRepository.existsByUsername("user1")) {
                userRepository.save(new User(
                        "user1",
                        passwordEncoder.encode("password1"),
                        "USER"
                ));
            }

            if (!userRepository.existsByUsername("admin")) {
                userRepository.save(new User(
                        "admin",
                        passwordEncoder.encode("adminpass"),
                        "ADMIN"
                ));
            }
        };
    }


}
