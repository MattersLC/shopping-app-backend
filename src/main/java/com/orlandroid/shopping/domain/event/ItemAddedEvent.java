package com.orlandroid.shopping.domain.event;

import lombok.Value;
import java.time.LocalDateTime;
import java.util.UUID;

@Value
public class ItemAddedEvent implements DomainEvent {
    UUID itemId;
    UUID listId;
    LocalDateTime occurredOn;
    Long version;

    public ItemAddedEvent(UUID itemId, UUID listId, Long version) {
        this.itemId = itemId;
        this.listId = listId;
        this.occurredOn = LocalDateTime.now();
        this.version = version;
    }

    @Override
    public LocalDateTime occurredOn() {
        return occurredOn;
    }
}
