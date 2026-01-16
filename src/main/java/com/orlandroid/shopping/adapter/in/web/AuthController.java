package com.orlandroid.shopping.adapter.in.web;

import com.orlandroid.shopping.adapter.in.web.dto.AuthResponse;
import com.orlandroid.shopping.adapter.in.web.dto.LoginRequest;
import com.orlandroid.shopping.adapter.in.web.dto.RegisterRequest;
import com.orlandroid.shopping.application.port.in.LoginUserUseCase;
import com.orlandroid.shopping.application.port.in.RegisterUserUseCase;
import com.orlandroid.shopping.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUserUseCase loginUserUseCase;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        User user = User.builder()
                .name(request.name())
                .lastName(request.lastName())
                .email(request.email())
                .password(request.password())
                .build();
        
        registerUserUseCase.register(user);
        
        var loginResult = loginUserUseCase.login(request.email(), request.password());
        return ResponseEntity.ok(new AuthResponse(loginResult.token(), loginResult.user()));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        var loginResult = loginUserUseCase.login(request.email(), request.password());
        return ResponseEntity.ok(new AuthResponse(loginResult.token(), loginResult.user()));
    }
}
