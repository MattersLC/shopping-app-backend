package com.orlandroid.shopping.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ShoppingList {
    private UUID id;
    private String name;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String updatedBy;
    private String invitationCode;
    private Long version;
    @Builder.Default
    private List<ListMember> members = new ArrayList<>();
    @Builder.Default
    private List<ShoppingItem> items = new ArrayList<>();

    public void addItem(ShoppingItem item) {
        if (this.items == null) {
            this.items = new ArrayList<>();
        }
        this.items.add(item);
    }
    
    public void addMember(ListMember member) {
        if (this.members == null) {
            this.members = new ArrayList<>();
        }
        this.members.add(member);
    }

    public boolean isMember(String userId) {
        if (members == null) return false;
        return members.stream().anyMatch(m -> userId.equals(m.getEmail()));
    }
    public int getTotalItemsCount() {
        if (items == null) return 0;
        return items.size();
    }

    public int getCompletedItemsCount() {
        if (items == null) return 0;
        return (int) items.stream().filter(i -> i.getStatus() == ShoppingItem.Status.BOUGHT).count();
    }
}
