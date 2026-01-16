package com.orlandroid.shopping.application.port.in;

import com.orlandroid.shopping.domain.ShoppingList;
import java.util.UUID;

public interface AddItemUseCase {
    ShoppingList addItem(java.util.UUID listId, String title, Integer quantity, String notes, String preferredStoreLabel, String preferredStoreKey, String preferredBuyerUserId, String userId);
}
