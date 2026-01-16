package com.orlandroid.shopping.application.port.in;

import com.orlandroid.shopping.domain.User;

public interface RegisterUserUseCase {
    User register(User user);
}
