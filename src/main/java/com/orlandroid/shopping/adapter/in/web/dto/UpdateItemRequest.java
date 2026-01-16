package com.orlandroid.shopping.adapter.in.web.dto;

public record UpdateItemRequest(
    String title,
    Integer quantity,
    String notes,
    String preferredStoreLabel,
    String preferredStoreKey,
    String preferredBuyerUserId
) {}
