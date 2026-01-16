package com.orlandroid.shopping.application.port.in;

import com.orlandroid.shopping.domain.ShoppingList;

public interface JoinListUseCase {
    ShoppingList joinList(String invitationCode, String userId);
}
