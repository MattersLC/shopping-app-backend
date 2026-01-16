package com.orlandroid.shopping.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "shopping_lists")
@Getter @Setter @NoArgsConstructor
public class ListEntity {
    @Id
    private UUID id;

    private String name;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "invitation_code", unique = true)
    private String invitationCode;

    @Version
    private Long version;
}
