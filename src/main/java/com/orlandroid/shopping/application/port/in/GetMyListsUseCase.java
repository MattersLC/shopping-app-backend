package com.orlandroid.shopping.application.port.in;

import com.orlandroid.shopping.domain.ShoppingList;
import java.util.List;

public interface GetMyListsUseCase {
    List<ShoppingList> getMyLists(String userId);
}
