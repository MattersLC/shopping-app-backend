package com.orlandroid.shopping.domain.event;

import lombok.Value;
import java.time.LocalDateTime;
import java.util.UUID;

@Value
public class ListCreatedEvent implements DomainEvent {
    UUID listId;
    LocalDateTime occurredOn;
    Long version;

    public ListCreatedEvent(UUID listId, Long version) {
        this.listId = listId;
        this.occurredOn = LocalDateTime.now();
        this.version = version;
    }

    @Override
    public LocalDateTime occurredOn() {
        return occurredOn;
    }
}
