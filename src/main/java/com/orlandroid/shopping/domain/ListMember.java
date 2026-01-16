package com.orlandroid.shopping.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ListMember {
    private java.util.UUID id;
    private String name;
    private String lastName;
    private String email;
    private Role role;

    public enum Role {
        OWNER,
        EDITOR,
        VIEWER,
        MEMBER
    }
}
