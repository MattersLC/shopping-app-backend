package com.orlandroid.shopping.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "users")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserJpaEntity {

    @Id
    private UUID id;
    private String name;
    private String lastName;
    @Column(unique = true)
    private String email;
    private String password;
    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;
}
