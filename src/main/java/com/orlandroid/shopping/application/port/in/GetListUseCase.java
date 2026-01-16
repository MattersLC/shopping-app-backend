package com.orlandroid.shopping.application.port.in;

import com.orlandroid.shopping.domain.ShoppingList;
import java.util.UUID;

public interface GetListUseCase {
    ShoppingList getList(UUID listId, String userId);
}
