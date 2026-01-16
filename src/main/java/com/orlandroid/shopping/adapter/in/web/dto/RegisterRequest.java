package com.orlandroid.shopping.adapter.in.web.dto;

public record RegisterRequest(
    String name,
    String lastName,
    String email,
    String password) {}
