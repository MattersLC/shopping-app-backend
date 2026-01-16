package com.orlandroid.shopping.adapter.out.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MqttEventPublisherTest {

    @Mock
    private MessageChannel mqttOutboundChannel;
    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    private MqttEventPublisher mqttEventPublisher;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        mqttEventPublisher = new MqttEventPublisher(mqttOutboundChannel, objectMapper, applicationEventPublisher);
    }

    @Test
    void publish_shouldDelegateToApplicationEventPublisher() {
        // Given
        com.orlandroid.shopping.domain.event.ListCreatedEvent event = new com.orlandroid.shopping.domain.event.ListCreatedEvent(UUID.randomUUID(), 1L);

        // When
        mqttEventPublisher.publish(event);

        // Then
        verify(applicationEventPublisher).publishEvent(event);
    }

    @Test
    void handleAndSendToMqtt_shouldSendCorrectMessageToChannel() throws JsonProcessingException {
        // Given
        UUID listId = UUID.randomUUID();
        Long version = 5L;
        com.orlandroid.shopping.domain.event.ListCreatedEvent event = new com.orlandroid.shopping.domain.event.ListCreatedEvent(listId, version);
        
        when(mqttOutboundChannel.send(any(Message.class))).thenReturn(true);

        // When
        mqttEventPublisher.handleAndSendToMqtt(event);

        // Then
        ArgumentCaptor<Message<String>> messageCaptor = ArgumentCaptor.forClass(Message.class);
        verify(mqttOutboundChannel).send(messageCaptor.capture());

        Message<String> sentMessage = messageCaptor.getValue();
        assertNotNull(sentMessage);
        
        // Verify Payload
        String payload = sentMessage.getPayload();
        // Simple string contains check for key fields
        assert(payload.contains(listId.toString()));
        assert(payload.contains("\"type\":\"ListCreatedEvent\""));
        assert(payload.contains("\"version\":5"));

        // Verify Topic Header
        String topic = sentMessage.getHeaders().get(org.springframework.integration.mqtt.support.MqttHeaders.TOPIC, String.class);
        assertEquals("shopping/lists/" + listId + "/events", topic);
    }

    @Test
    void handleAndSendToMqtt_shouldNotThrowException_WhenSendFails() {
        // Given
        com.orlandroid.shopping.domain.event.ListCreatedEvent event = new com.orlandroid.shopping.domain.event.ListCreatedEvent(UUID.randomUUID(), 1L);
        
        when(mqttOutboundChannel.send(any(Message.class)))
                .thenThrow(new RuntimeException("MQTT Error"));

        // When (should not throw)
        mqttEventPublisher.handleAndSendToMqtt(event);

        // Then
        verify(mqttOutboundChannel).send(any(Message.class));
    }
}
