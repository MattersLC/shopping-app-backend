package com.orlandroid.shopping.adapter.in.web;

import com.orlandroid.shopping.adapter.in.web.dto.AddItemRequest;
import com.orlandroid.shopping.adapter.in.web.dto.CreateListRequest;
import com.orlandroid.shopping.application.port.in.AddItemUseCase;
import com.orlandroid.shopping.application.port.in.CreateListUseCase;
import com.orlandroid.shopping.application.port.in.GetListUseCase;
import com.orlandroid.shopping.application.port.in.GetMyListsUseCase;
import com.orlandroid.shopping.application.port.in.ToggleItemStatusUseCase;
import com.orlandroid.shopping.domain.ShoppingList;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/lists")
@RequiredArgsConstructor
public class ShoppingListController {

    private final CreateListUseCase createListUseCase;
    private final GetMyListsUseCase getMyListsUseCase;
    private final GetListUseCase getListUseCase;
    private final AddItemUseCase addItemUseCase;
    private final ToggleItemStatusUseCase toggleItemStatusUseCase;
    private final com.orlandroid.shopping.application.port.in.GetListItemsUseCase getListItemsUseCase;
    private final com.orlandroid.shopping.application.port.in.UpdateItemUseCase updateItemUseCase;
    private final com.orlandroid.shopping.application.port.in.JoinListUseCase joinListUseCase;

    // Helper to extract user ID. In production, use a proper UserContext adapter or annotation.
    // For MVP with simple JWT:
    private String getUserId(Jwt jwt) {
        if (jwt == null) return "anonymous"; // Fallback for dev/testing without strict auth setup
        return jwt.getSubject();
    }

    @PostMapping
    public ResponseEntity<ShoppingList> createList(@RequestBody @Validated CreateListRequest request, @AuthenticationPrincipal Jwt jwt) {
        String userId = getUserId(jwt);
        ShoppingList created = createListUseCase.createList(request.name(), userId);
        return ResponseEntity.created(URI.create("/api/lists/" + created.getId())).body(created);
    }

    @GetMapping
    public ResponseEntity<List<ShoppingList>> getMyLists(@AuthenticationPrincipal Jwt jwt) {
        String userId = getUserId(jwt);
        return ResponseEntity.ok(getMyListsUseCase.getMyLists(userId));
    }

    @GetMapping("/{listId}")
    public ResponseEntity<ShoppingList> getList(@PathVariable UUID listId, @AuthenticationPrincipal Jwt jwt) {
        String userId = getUserId(jwt);
        return ResponseEntity.ok(getListUseCase.getList(listId, userId));
    }

    @GetMapping("/{listId}/items")
    public ResponseEntity<List<com.orlandroid.shopping.domain.ShoppingItem>> getListItems(@PathVariable UUID listId, @AuthenticationPrincipal Jwt jwt) {
        String userId = getUserId(jwt);
        return ResponseEntity.ok(getListItemsUseCase.getListItems(listId, userId));
    }

    @PostMapping("/{listId}/items")
    public ResponseEntity<ShoppingList> addItem(@PathVariable UUID listId, @RequestBody @Validated AddItemRequest request, @AuthenticationPrincipal Jwt jwt) {
        String userId = getUserId(jwt);
        ShoppingList updated = addItemUseCase.addItem(
            listId, 
            request.title(), 
            request.quantity(), 
            request.notes(),
            request.preferredStoreLabel(),
            request.preferredStoreKey(),
            request.preferredBuyerUserId(),
            userId
        );
        return ResponseEntity.ok(updated);
    }
    
    @PutMapping("/{listId}/items/{itemId}")
    public ResponseEntity<ShoppingList> updateItem(@PathVariable UUID listId, @PathVariable UUID itemId, @RequestBody @Validated com.orlandroid.shopping.adapter.in.web.dto.UpdateItemRequest request, @AuthenticationPrincipal Jwt jwt) {
        String userId = getUserId(jwt);
        ShoppingList updated = updateItemUseCase.updateItem(
            listId, 
            itemId,
            request.title(), 
            request.quantity(), 
            request.notes(),
            request.preferredStoreLabel(),
            request.preferredStoreKey(),
            request.preferredBuyerUserId(),
            userId
        );
        return ResponseEntity.ok(updated);
    }
    
    @PostMapping("/join")
    public ResponseEntity<ShoppingList> joinList(@RequestBody @Validated com.orlandroid.shopping.adapter.in.web.dto.JoinListRequest request, @AuthenticationPrincipal Jwt jwt) {
        String userId = getUserId(jwt);
        ShoppingList list = joinListUseCase.joinList(request.invitationCode(), userId);
        return ResponseEntity.ok(list);
    }

    @PatchMapping("/{listId}/items/{itemId}/bought")
    public ResponseEntity<ShoppingList> markBought(@PathVariable UUID listId, @PathVariable UUID itemId, @AuthenticationPrincipal Jwt jwt) {
        String userId = getUserId(jwt);
        ShoppingList updated = toggleItemStatusUseCase.markBought(listId, itemId, userId);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{listId}/items/{itemId}/unbought")
    public ResponseEntity<ShoppingList> markUnbought(@PathVariable UUID listId, @PathVariable UUID itemId, @AuthenticationPrincipal Jwt jwt) {
        String userId = getUserId(jwt);
        ShoppingList updated = toggleItemStatusUseCase.markUnbought(listId, itemId, userId);
        return ResponseEntity.ok(updated);
    }
}
