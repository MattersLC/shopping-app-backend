package com.orlandroid.shopping.application.port.in;

import com.orlandroid.shopping.domain.User;

public record LoginResult(String token, User user) {
}
