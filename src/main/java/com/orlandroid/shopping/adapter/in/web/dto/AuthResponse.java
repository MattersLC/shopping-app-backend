package com.orlandroid.shopping.adapter.in.web.dto;

import com.orlandroid.shopping.domain.User;

public record AuthResponse(String token, User user) {}
