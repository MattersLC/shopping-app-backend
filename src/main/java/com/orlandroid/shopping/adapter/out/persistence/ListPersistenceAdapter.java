package com.orlandroid.shopping.adapter.out.persistence;

import com.orlandroid.shopping.adapter.out.persistence.entity.ItemEntity;
import com.orlandroid.shopping.adapter.out.persistence.entity.ListEntity;
import com.orlandroid.shopping.adapter.out.persistence.entity.ListMemberEntity;
import com.orlandroid.shopping.adapter.out.persistence.mapper.ListMapper;
import com.orlandroid.shopping.domain.ShoppingList;
import com.orlandroid.shopping.domain.port.out.ListRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class ListPersistenceAdapter implements ListRepositoryPort {

    private final ListJpaRepository listRepository;
    private final ListMemberJpaRepository memberRepository;
    private final ItemJpaRepository itemRepository;
    private final com.orlandroid.shopping.adapter.out.persistence.UserJpaRepository userJpaRepository;
    private final ListMapper mapper;

    @Override
    public ShoppingList save(ShoppingList list) {
        // Save List
        ListEntity listEntity = mapper.toEntity(list);
        listRepository.save(listEntity);

        // Save Members (simple replace or merge strategy? For MVP we can just save all)
        // Ideally we should detect changes, but let's just save all for now.
        // Actually, deleting old members that are not in the new list is tricky without querying.
        // But for MVP, we assume we only add members.
        // To be safe: delete all by listId and re-insert is heavy but safe. 
        // Better: upsert.
        List<ListMemberEntity> memberEntities = list.getMembers().stream()
                .map(m -> mapper.toEntity(m, list.getId()))
                .collect(Collectors.toList());
        memberRepository.saveAll(memberEntities);

        // Save Items
        // Similar strategy. Ideally, we track new/modified items.
        // Since we have IDs, we can saveAll.
        List<ItemEntity> itemEntities = list.getItems().stream()
                .map(i -> mapper.toEntity(i, list.getId()))
                .collect(Collectors.toList());
        itemRepository.saveAll(itemEntities);

        return list;
    }

    @Override
    public Optional<ShoppingList> findById(UUID id) {
        return listRepository.findById(id).map(this::mapEntityToDomain);
    }
    
    @Override
    public Optional<ShoppingList> findByInvitationCode(String code) {
        return listRepository.findByInvitationCode(code).map(this::mapEntityToDomain);
    }

    private ShoppingList mapEntityToDomain(ListEntity entity) {
        List<ListMemberEntity> members = memberRepository.findByListId(entity.getId());
        List<ItemEntity> items = itemRepository.findByListId(entity.getId());
        java.util.Map<String, com.orlandroid.shopping.domain.User> userMap = fetchUsersForMembers(members);
        return mapper.toDomain(entity, members, items, userMap);
    }

    @Override
    public List<ShoppingList> findAllByUserId(String userId) {
        List<ListMemberEntity> memberships = memberRepository.findByUserId(userId);
        return memberships.stream()
                .map(m -> listRepository.findById(m.getListId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(this::mapEntityToDomain)
                .collect(Collectors.toList());
    }

    private java.util.Map<String, com.orlandroid.shopping.domain.User> fetchUsersForMembers(List<ListMemberEntity> members) {
        java.util.Map<String, com.orlandroid.shopping.domain.User> userMap = new java.util.HashMap<>();
        for (ListMemberEntity member : members) {
            String email = member.getUserId();
            userJpaRepository.findByEmail(email).ifPresent(userEntity -> 
                userMap.put(email, com.orlandroid.shopping.domain.User.builder()
                        .id(userEntity.getId())
                        .name(userEntity.getName())
                        .lastName(userEntity.getLastName())
                        .email(userEntity.getEmail())
                        .password(userEntity.getPassword()) // Not really needed but mapper fills it
                        .build())
            );
        }
        return userMap;
    }
}
