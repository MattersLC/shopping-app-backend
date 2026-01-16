package com.orlandroid.shopping.adapter.out.persistence;

import com.orlandroid.shopping.adapter.out.persistence.entity.ListMemberEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ListMemberJpaRepository extends JpaRepository<ListMemberEntity, ListMemberEntity.ListMemberId> {
    List<ListMemberEntity> findByListId(UUID listId);
    List<ListMemberEntity> findByUserId(String userId);
}
