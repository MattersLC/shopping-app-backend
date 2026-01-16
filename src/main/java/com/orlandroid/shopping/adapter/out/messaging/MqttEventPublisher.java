package com.orlandroid.shopping.adapter.out.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.orlandroid.shopping.domain.port.out.EventPublisherPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class MqttEventPublisher implements EventPublisherPort {

    private final MessageChannel mqttOutboundChannel;
    private final ObjectMapper objectMapper;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void publish(Object domainEvent) {
        // Delegate to Spring's event bus to leverage @TransactionalEventListener
        applicationEventPublisher.publishEvent(domainEvent);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleAndSendToMqtt(Object domainEvent) {
        if (!(domainEvent instanceof com.orlandroid.shopping.domain.event.DomainEvent)) {
            return; // Ignore non-domain events if any
        }

        try {
            // Extract details for the standardised payload
            OutboundEvent outboundEvent = mapToOutbound(domainEvent);
            String json = objectMapper.writeValueAsString(outboundEvent);
            
            // Topic: shopping/lists/{listId}/events
            String topic = "shopping/lists/" + outboundEvent.getListId() + "/events";

            Message<String> msg = MessageBuilder.withPayload(json)
                    .setHeader(org.springframework.integration.mqtt.support.MqttHeaders.TOPIC, topic)
                    .setHeader(org.springframework.integration.mqtt.support.MqttHeaders.QOS, 1)
                    .build();

            mqttOutboundChannel.send(msg);
            log.info("Successfully published event to MQTT: {} on topic {}", json, topic);

        } catch (Exception e) {
             // Log error but do NOT throw, as this runs AFTER commit.
            // Throwing here triggers the error handling of the listener but won't rollback DB.
            log.error("Failed to publish event to MQTT after commit", e);
        }
    }

    private OutboundEvent mapToOutbound(Object event) {
        UUID listId = null;
        UUID itemId = null;
        Long version = null;
        String type = event.getClass().getSimpleName();
        LocalDateTime occurredOn = LocalDateTime.now();

        // Reflection or Pattern Matching (Java 17+) preferred, but manual casting for safety/compatibility
        if (event instanceof com.orlandroid.shopping.domain.event.ItemAddedEvent e) {
            listId = e.getListId();
            itemId = e.getItemId();
            version = e.getVersion();
            occurredOn = e.occurredOn();
        } else if (event instanceof com.orlandroid.shopping.domain.event.ItemBoughtEvent e) {
            listId = e.getListId();
            itemId = e.getItemId();
            version = e.getVersion();
            occurredOn = e.occurredOn();
        } else if (event instanceof com.orlandroid.shopping.domain.event.ItemUnboughtEvent e) {
            listId = e.getListId();
            itemId = e.getItemId();
            version = e.getVersion();
            occurredOn = e.occurredOn();
        } else if (event instanceof com.orlandroid.shopping.domain.event.ItemUpdatedEvent e) {
            listId = e.getListId();
            itemId = e.getItemId();
            version = e.getVersion();
            occurredOn = e.occurredOn();
        } else if (event instanceof com.orlandroid.shopping.domain.event.ListCreatedEvent e) {
            listId = e.getListId();
            version = e.getVersion();
            occurredOn = e.occurredOn();
        } else if (event instanceof com.orlandroid.shopping.domain.event.UserJoinedEvent e) {
            listId = e.getListId();
            version = e.getVersion();
            occurredOn = e.occurredOn();
        }

        return new OutboundEvent(type, listId, itemId, occurredOn, version);
    }
    
    // Internal DTO for standardized payload
    @lombok.Value
    private static class OutboundEvent {
        String type;
        UUID listId;
        UUID itemId;
        LocalDateTime occurredOn;
        Long version;
    }
}
