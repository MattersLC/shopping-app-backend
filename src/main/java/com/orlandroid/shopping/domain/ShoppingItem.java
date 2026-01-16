package com.orlandroid.shopping.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ShoppingItem {

    private UUID id;
    private String title;
    private Integer quantity;
    private String notes;
    private Status status;
    private String preferredStoreLabel;
    private String preferredStoreKey;
    private String preferredBuyerUserId;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
    private LocalDateTime boughtAt;
    private String boughtBy;

    public enum Status {
        PENDING,
        BOUGHT,
        CANCELLED
    }

    public void markAsBought(String userId, LocalDateTime at) {
        this.status = Status.BOUGHT;
        this.boughtBy = userId;
        this.boughtAt = at;
        this.updatedBy = userId;
        this.updatedAt = at;
    }

    public void markAsPending(String userId, LocalDateTime at) {
        this.status = Status.PENDING;
        this.boughtBy = null;
        this.boughtAt = null;
        this.updatedBy = userId;
        this.updatedAt = at;
    }

    public void updateDetails(String title, Integer quantity, String notes, String preferredStoreLabel, String preferredStoreKey, String preferredBuyerUserId, String user, LocalDateTime at) {
        this.title = title;
        this.quantity = quantity;
        this.notes = notes;
        this.preferredStoreLabel = preferredStoreLabel;
        this.preferredStoreKey = preferredStoreKey;
        this.preferredBuyerUserId = preferredBuyerUserId;
        this.updatedBy = user;
        this.updatedAt = at;
    }
}
