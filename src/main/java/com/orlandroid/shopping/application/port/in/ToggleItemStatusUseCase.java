package com.orlandroid.shopping.application.port.in;

import com.orlandroid.shopping.domain.ShoppingList;
import java.util.UUID;

public interface ToggleItemStatusUseCase {
    ShoppingList markBought(UUID listId, UUID itemId, String userId);
    ShoppingList markUnbought(UUID listId, UUID itemId, String userId);
}
