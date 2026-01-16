package com.orlandroid.shopping.application.service;

import com.orlandroid.shopping.application.port.in.AddItemUseCase;
import com.orlandroid.shopping.application.port.in.CreateListUseCase;
import com.orlandroid.shopping.application.port.in.GetListUseCase;
import com.orlandroid.shopping.application.port.in.GetMyListsUseCase;
import com.orlandroid.shopping.application.port.in.ToggleItemStatusUseCase;
import com.orlandroid.shopping.domain.ListMember;
import com.orlandroid.shopping.domain.ShoppingItem;
import com.orlandroid.shopping.domain.ShoppingList;
import com.orlandroid.shopping.domain.port.out.EventPublisherPort;
import com.orlandroid.shopping.domain.port.out.ListRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class ShoppingListService implements CreateListUseCase, GetMyListsUseCase, GetListUseCase, AddItemUseCase, ToggleItemStatusUseCase, com.orlandroid.shopping.application.port.in.GetListItemsUseCase, com.orlandroid.shopping.application.port.in.UpdateItemUseCase, com.orlandroid.shopping.application.port.in.JoinListUseCase {

    private final ListRepositoryPort listRepository;
    private final EventPublisherPort eventPublisher;
    private final com.orlandroid.shopping.application.port.out.UserRepositoryPort userRepository;

    @Override
    @Transactional
    public ShoppingList createList(String name, String userId) {
        com.orlandroid.shopping.domain.User user = userRepository.findByEmail(userId)
                .orElseThrow(() -> new com.orlandroid.shopping.domain.exception.UserNotFoundException("User not found"));

        ListMember owner = ListMember.builder()
                .id(user.getId())
                .name(user.getName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(ListMember.Role.OWNER)
                .build();
        
        String invitationCode = String.format("%06d", new java.util.Random().nextInt(1000000));
        // Note: For a production system ensuring uniqueness requires checking DB or handling constraint violation.
        // For now, assuming random collision is low enough for MVP or let generic exception handle it on save.
        
        ShoppingList list = ShoppingList.builder()
                .id(UUID.randomUUID())
                .name(name)
                .invitationCode(invitationCode)
                .createdAt(LocalDateTime.now())
                .members(new ArrayList<>(List.of(owner)))
                .build();

        ShoppingList saved = listRepository.save(list);
        eventPublisher.publish(new com.orlandroid.shopping.domain.event.ListCreatedEvent(saved.getId(), saved.getVersion()));
        return saved;
    }
    
    @Override
    public List<ShoppingList> getMyLists(String userId) {
        return listRepository.findAllByUserId(userId);
    }

    @Override
    public ShoppingList getList(UUID listId, String userId) {
        ShoppingList list = listRepository.findById(listId)
                .orElseThrow(() -> new IllegalArgumentException("List not found"));
        
        if (!list.isMember(userId)) {
             throw new SecurityException("User not authorized to access this list");
        }
        return list;
    }

    @Override
    @Transactional
    public ShoppingList addItem(UUID listId, String title, Integer quantity, String notes, String preferredStoreLabel, String preferredStoreKey, String preferredBuyerUserId, String userId) {
        ShoppingList list = listRepository.findById(listId)
                .orElseThrow(() -> new IllegalArgumentException("List not found"));
        
        if (!list.isMember(userId)) {
             throw new SecurityException("User not authorized to modify this list");
        }

        com.orlandroid.shopping.domain.User currentUser = userRepository.findByEmail(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        ShoppingItem item = ShoppingItem.builder()
                .id(UUID.randomUUID())
                .title(title)
                .quantity(quantity)
                .notes(notes)
                .preferredStoreLabel(preferredStoreLabel)
                .preferredStoreKey(preferredStoreKey)
                .preferredBuyerUserId(preferredBuyerUserId)
                .status(ShoppingItem.Status.PENDING)
                .createdAt(LocalDateTime.now())
                .createdBy(currentUser.getId().toString())
                .build();

        list.addItem(item);
        list.setUpdatedAt(LocalDateTime.now());
        list.setUpdatedBy(currentUser.getId().toString());

        ShoppingList saved = listRepository.save(list);
        
        eventPublisher.publish(new com.orlandroid.shopping.domain.event.ItemAddedEvent(item.getId(), listId, saved.getVersion()));
        return saved;
    }

    @Override
    @Transactional
    public ShoppingList markBought(UUID listId, UUID itemId, String userId) {
        ShoppingList list = listRepository.findById(listId)
                .orElseThrow(() -> new IllegalArgumentException("List not found"));
        
        if (!list.isMember(userId)) {
             throw new SecurityException("User not authorized");
        }
        
        ShoppingItem item = list.getItems().stream()
            .filter(i -> i.getId().equals(itemId))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Item not found"));
            
        item.markAsBought(userId, LocalDateTime.now());
        
        ShoppingList saved = listRepository.save(list);
        eventPublisher.publish(new com.orlandroid.shopping.domain.event.ItemBoughtEvent(itemId, listId, saved.getVersion()));
        return saved;
    }
    
    @Override
    @Transactional
    public ShoppingList markUnbought(UUID listId, UUID itemId, String userId) {
        ShoppingList list = listRepository.findById(listId)
                .orElseThrow(() -> new IllegalArgumentException("List not found"));

        if (!list.isMember(userId)) {
             throw new SecurityException("User not authorized");
        }
        
        ShoppingItem item = list.getItems().stream()
            .filter(i -> i.getId().equals(itemId))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Item not found"));
            
        item.markAsPending(userId, LocalDateTime.now());
        
        ShoppingList saved = listRepository.save(list);
        eventPublisher.publish(new com.orlandroid.shopping.domain.event.ItemUnboughtEvent(itemId, listId, saved.getVersion()));
        return saved;
    }

    @Override
    public List<ShoppingItem> getListItems(UUID listId, String userId) {
        ShoppingList list = listRepository.findById(listId)
                .orElseThrow(() -> new IllegalArgumentException("List not found"));
        
        if (!list.isMember(userId)) {
             throw new SecurityException("User not authorized to access this list");
        }
        return list.getItems();
    }

    @Override
    @Transactional
    public ShoppingList updateItem(UUID listId, UUID itemId, String title, Integer quantity, String notes, String preferredStoreLabel, String preferredStoreKey, String preferredBuyerUserId, String userId) {
        ShoppingList list = listRepository.findById(listId)
                .orElseThrow(() -> new IllegalArgumentException("List not found"));
        
        if (!list.isMember(userId)) {
             throw new SecurityException("User not authorized to modify this list");
        }
        
        ShoppingItem item = list.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Item not found"));

        com.orlandroid.shopping.domain.User currentUser = userRepository.findByEmail(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        item.updateDetails(title, quantity, notes, preferredStoreLabel, preferredStoreKey, preferredBuyerUserId, currentUser.getId().toString(), LocalDateTime.now());

        list.setUpdatedAt(LocalDateTime.now());
        list.setUpdatedBy(currentUser.getId().toString());
        
        ShoppingList saved = listRepository.save(list);
        
        eventPublisher.publish(new com.orlandroid.shopping.domain.event.ItemUpdatedEvent(itemId, listId, saved.getVersion()));
        return saved;
    }
    @Override
    @Transactional
    public ShoppingList joinList(String invitationCode, String userId) {
        if (invitationCode == null || invitationCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Invitation code cannot be empty");
        }

        ShoppingList list = listRepository.findByInvitationCode(invitationCode)
                .orElseThrow(() -> new IllegalArgumentException("List not found with invitation code: " + invitationCode));

        if (list.isMember(userId)) {
            return list; // Already a member, idempotent success
        }

        com.orlandroid.shopping.domain.User currentUser = userRepository.findByEmail(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        ListMember newMember = ListMember.builder()
                .id(currentUser.getId())
                .name(currentUser.getName())
                .lastName(currentUser.getLastName())
                .email(currentUser.getEmail())
                .role(ListMember.Role.MEMBER)
                .build();

        list.addMember(newMember);
        
        ShoppingList saved = listRepository.save(list);
        eventPublisher.publish(new com.orlandroid.shopping.domain.event.UserJoinedEvent(userId, list.getId(), saved.getVersion()));
        return saved;
    }
}
