package com.orlandroid.shopping.application.port.in;

import com.orlandroid.shopping.domain.ShoppingList;
import java.util.UUID;

public interface UpdateItemUseCase {
    ShoppingList updateItem(UUID listId, UUID itemId, String title, Integer quantity, String notes, String preferredStoreLabel, String preferredStoreKey, String preferredBuyerUserId, String userId);
}
