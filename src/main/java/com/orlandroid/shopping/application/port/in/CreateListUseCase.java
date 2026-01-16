package com.orlandroid.shopping.application.port.in;

import com.orlandroid.shopping.domain.ShoppingList;
import java.util.UUID;
import java.util.List;

public interface CreateListUseCase {
    ShoppingList createList(String name, String userId);
}
