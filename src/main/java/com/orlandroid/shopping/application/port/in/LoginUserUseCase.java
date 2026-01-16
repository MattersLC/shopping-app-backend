package com.orlandroid.shopping.application.port.in;

import com.orlandroid.shopping.domain.User;

public interface LoginUserUseCase {
    LoginResult login(String email, String password);
}
