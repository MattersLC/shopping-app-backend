package com.orlandroid.shopping.domain.port.out;

import com.orlandroid.shopping.domain.ShoppingList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ListRepositoryPort {
    ShoppingList save(ShoppingList list);
    Optional<ShoppingList> findById(UUID id);
    List<ShoppingList> findAllByUserId(String userId);
    Optional<ShoppingList> findByInvitationCode(String code);
}
