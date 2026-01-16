package com.orlandroid.shopping.application.service;

import com.orlandroid.shopping.application.port.in.LoginUserUseCase;
import com.orlandroid.shopping.application.port.in.RegisterUserUseCase;
import com.orlandroid.shopping.application.port.out.UserRepositoryPort;
import com.orlandroid.shopping.domain.User;
import com.orlandroid.shopping.domain.exception.UserNotFoundException;
import com.orlandroid.shopping.infrastructure.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService implements RegisterUserUseCase, LoginUserUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    @Override
    public User register(User user) {
        if (userRepositoryPort.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        user.setId(UUID.randomUUID());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        return userRepositoryPort.save(user);
    }

    @Override
    public com.orlandroid.shopping.application.port.in.LoginResult login(String email, String password) {
        User user = userRepositoryPort.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        String token = jwtProvider.generateToken(user);
        return new com.orlandroid.shopping.application.port.in.LoginResult(token, user);
    }
}
