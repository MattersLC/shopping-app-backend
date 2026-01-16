package com.orlandroid.shopping.domain.event;

import lombok.Value;
import java.time.LocalDateTime;
import java.util.UUID;

@Value
public class UserJoinedEvent implements DomainEvent {
    String userId;
    UUID listId;
    LocalDateTime occurredOn;
    Long version;

    public UserJoinedEvent(String userId, UUID listId, Long version) {
        this.userId = userId;
        this.listId = listId;
        this.occurredOn = LocalDateTime.now();
        this.version = version;
    }

    @Override
    public LocalDateTime occurredOn() {
        return occurredOn;
    }
}
