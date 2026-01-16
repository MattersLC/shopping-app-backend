package com.orlandroid.shopping.domain.port.out;

import com.orlandroid.shopping.domain.ShoppingList; // Or specific event object
// Ideally we would send a DomainEvent object, but for simplicity we can just pass the aggregate or a specific event DTO
// For this portfolio code, let's use a generic Object or specific event types.
// Let's stick to specific event methods for clarity or a generic publish method.

public interface EventPublisherPort {
    void publish(Object event);
}
