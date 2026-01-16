package com.orlandroid.shopping.application.port.out;

import com.orlandroid.shopping.domain.User;

import java.util.Optional;

public interface UserRepositoryPort {
    User save(User user);
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
