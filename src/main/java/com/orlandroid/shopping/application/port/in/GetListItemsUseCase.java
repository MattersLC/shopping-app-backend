package com.orlandroid.shopping.application.port.in;

import com.orlandroid.shopping.domain.ShoppingItem;
import java.util.List;
import java.util.UUID;

public interface GetListItemsUseCase {
    List<ShoppingItem> getListItems(UUID listId, String userId);
}
