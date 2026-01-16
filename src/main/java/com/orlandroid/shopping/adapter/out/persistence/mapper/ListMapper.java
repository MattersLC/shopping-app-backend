package com.orlandroid.shopping.adapter.out.persistence.mapper;

import com.orlandroid.shopping.adapter.out.persistence.entity.ItemEntity;
import com.orlandroid.shopping.adapter.out.persistence.entity.ListEntity;
import com.orlandroid.shopping.adapter.out.persistence.entity.ListMemberEntity;
import com.orlandroid.shopping.domain.ListMember;
import com.orlandroid.shopping.domain.ShoppingItem;
import com.orlandroid.shopping.domain.ShoppingList;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.List;
import java.util.stream.Collectors;
import java.util.ArrayList;

@Component
public class ListMapper {

    public ShoppingList toDomain(ListEntity entity, List<ListMemberEntity> memberEntities, List<ItemEntity> itemEntities, java.util.Map<String, com.orlandroid.shopping.domain.User> userMap) {
        List<ListMember> members = memberEntities.stream()
                .map(m -> {
                    com.orlandroid.shopping.domain.User user = userMap.get(m.getUserId());
                    if (user == null) {
                         // Fallback or skip? If data consistency is good, this shouldn't happen.
                         // For now, let's handle graceful null or throw. 
                         // Given it's a view, maybe skip or return partial?
                         // Let's assume user exists. If not, we might have issues.
                         return null;
                    }
                    return ListMember.builder()
                        .id(user.getId())
                        .name(user.getName())
                        .lastName(user.getLastName())
                        .email(user.getEmail())
                        .role(ListMember.Role.valueOf(m.getRole()))
                        .build();
                })
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());

        ShoppingList list = ShoppingList.builder()
                .id(entity.getId())
                .name(entity.getName())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .updatedBy(entity.getUpdatedBy())
                .invitationCode(entity.getInvitationCode())
                .version(entity.getVersion())
                .members(members)
                .items(new ArrayList<>()) // Initialize list
                .build();

        itemEntities.stream()
                .map(this::toDomain)
                .forEach(list::addItem);
        
        return list;
    }

    public ShoppingItem toDomain(ItemEntity entity) {
        return ShoppingItem.builder()
            .id(entity.getId())
            .title(entity.getTitle())
            .quantity(entity.getQuantity())
            .notes(entity.getNotes())
            .status(ShoppingItem.Status.valueOf(entity.getStatus()))
            .preferredStoreLabel(entity.getPreferredStoreLabel())
            .preferredStoreKey(entity.getPreferredStoreKey())
            .preferredBuyerUserId(entity.getPreferredBuyerUserId())
            .createdAt(entity.getCreatedAt())
            .createdBy(entity.getCreatedBy())
            .updatedAt(entity.getUpdatedAt())
            .updatedBy(entity.getUpdatedBy())
            .boughtAt(entity.getBoughtAt())
            .boughtBy(entity.getBoughtBy())
            .build();
    }

    public ListEntity toEntity(ShoppingList domain) {
        ListEntity entity = new ListEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        entity.setUpdatedBy(domain.getUpdatedBy());
        entity.setInvitationCode(domain.getInvitationCode());
        entity.setVersion(domain.getVersion());
        return entity;
    }
    
    public ItemEntity toEntity(ShoppingItem domain, UUID listId) {
        ItemEntity entity = new ItemEntity();
        entity.setId(domain.getId());
        entity.setListId(listId);
        entity.setTitle(domain.getTitle());
        entity.setQuantity(domain.getQuantity());
        entity.setNotes(domain.getNotes());
        entity.setStatus(domain.getStatus().name());
        entity.setPreferredStoreLabel(domain.getPreferredStoreLabel());
        entity.setPreferredStoreKey(domain.getPreferredStoreKey());
        entity.setPreferredBuyerUserId(domain.getPreferredBuyerUserId());
        
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setCreatedBy(domain.getCreatedBy());
        entity.setUpdatedAt(domain.getUpdatedAt());
        entity.setUpdatedBy(domain.getUpdatedBy());
        entity.setBoughtAt(domain.getBoughtAt());
        entity.setBoughtBy(domain.getBoughtBy());
        return entity;
    }

    public ListMemberEntity toEntity(ListMember domain, UUID listId) {
        ListMemberEntity entity = new ListMemberEntity();
        entity.setListId(listId);
        entity.setUserId(domain.getEmail());
        entity.setRole(domain.getRole().name());
        return entity;
    }
}
