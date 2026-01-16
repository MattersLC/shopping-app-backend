package com.orlandroid.shopping.adapter.out.persistence;

import com.orlandroid.shopping.adapter.out.persistence.entity.ListEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
import java.util.List;
import java.util.Optional;

public interface ListJpaRepository extends JpaRepository<ListEntity, UUID> {
    Optional<ListEntity> findByInvitationCode(String invitationCode);
}
