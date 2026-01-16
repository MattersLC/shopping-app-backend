package com.orlandroid.shopping;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;

@TestConfiguration
public class TestMqttConfig {

    @Bean
    public MessageChannel mqttOutboundChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageHandler testMqttHandler() {
        return message -> {
            // No-op for tests
        };
    }
    
    // Connect channel to handler
    @Bean
    public org.springframework.integration.dsl.IntegrationFlow mqttOutboundFlow() {
        return org.springframework.integration.dsl.IntegrationFlow.from(mqttOutboundChannel())
                .handle(testMqttHandler())
                .get();
    }
}
