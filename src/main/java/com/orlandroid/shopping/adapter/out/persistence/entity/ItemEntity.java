package com.orlandroid.shopping.adapter.out.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "list_items")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ItemEntity {
    @Id
    private UUID id;
    private UUID listId;
    private String title;
    private Integer quantity; // Changed to Integer
    private String notes;
    private String status;
    private String preferredStoreLabel;
    private String preferredStoreKey;
    private String preferredBuyerUserId;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
    private LocalDateTime boughtAt;
    private String boughtBy;
}
