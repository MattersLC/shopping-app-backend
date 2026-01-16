package com.orlandroid.shopping.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Data; // Add this
import lombok.AllArgsConstructor; // Add this
import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "list_members")
@IdClass(ListMemberEntity.ListMemberId.class)
@Getter @Setter @NoArgsConstructor
public class ListMemberEntity {

    @Id
    @Column(name = "list_id")
    private UUID listId;

    @Id
    @Column(name = "user_id")
    private String userId;

    private String role; // OWNER, MEMBER

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class ListMemberId implements Serializable {
        private UUID listId;
        private String userId;
    }
}
