package com.orlandroid.shopping.adapter.out.persistence;

import com.orlandroid.shopping.adapter.out.persistence.entity.ItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ItemJpaRepository extends JpaRepository<ItemEntity, UUID> {
    List<ItemEntity> findByListId(UUID listId);
}
