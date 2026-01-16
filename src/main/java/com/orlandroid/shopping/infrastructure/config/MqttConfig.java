package com.orlandroid.shopping.infrastructure.config;

import com.orlandroid.shopping.adapter.out.messaging.MqttEventPublisher;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;

@Slf4j
@Configuration
@ConditionalOnProperty(name = "spring.mqtt.enabled", havingValue = "true", matchIfMissing = true)
public class MqttConfig {

    @Value("${spring.mqtt.url}")
    private String mqttUrl;

    @Value("${spring.mqtt.username:}")
    private String mqttUsername;

    @Value("${spring.mqtt.password:}")
    private String mqttPassword;

    @Value("${spring.mqtt.client-id:shopping-backend}")
    private String clientId;

    @Bean
    public MqttPahoClientFactory mqttClientFactory() {
        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();

        MqttConnectOptions options = new MqttConnectOptions();
        options.setServerURIs(new String[]{ mqttUrl });

        // IMPORTANT for reliability
        options.setAutomaticReconnect(true);
        options.setCleanSession(true);

        // Only set credentials if provided
        if (mqttUsername != null && !mqttUsername.isBlank()) {
            options.setUserName(mqttUsername);
        }
        if (mqttPassword != null && !mqttPassword.isBlank()) {
            options.setPassword(mqttPassword.toCharArray());
        }

        factory.setConnectionOptions(options);
        return factory;
    }

    @Bean
    public MessageChannel mqttOutboundChannel() {
        log.info("Creating MQTT Outbound Channel");
        return new DirectChannel();
    }

    @Bean
    @ServiceActivator(inputChannel = "mqttOutboundChannel")
    public MessageHandler mqttOutbound(MqttPahoClientFactory factory) {
        // Make clientId unique per JVM instance to avoid Mosquitto disconnecting duplicates
        String uniqueClientId = clientId + "-" + java.util.UUID.randomUUID();

        MqttPahoMessageHandler handler = new MqttPahoMessageHandler(uniqueClientId, factory);

        // While debugging, set async=false so exceptions propagate clearly
        handler.setAsync(false);

        handler.setDefaultTopic("shopping/events");
        handler.setDefaultQos(1); // QoS 1 is a good default for “notify on change”
        handler.setDefaultRetained(false);

        // Route handler exceptions into Spring Integration error flow
        // handler.setErrorChannelName("errorChannel");
        handler.setLoggingEnabled(true);

        return handler;
    }

    // Simple global error logger for Spring Integration flows
    @Bean
    @ServiceActivator(inputChannel = "errorChannel")
    public MessageHandler integrationErrorLogger() {
        return message -> {
            Object payload = message.getPayload();
            if (payload instanceof org.springframework.messaging.MessagingException me) {
                // This prints the REAL cause (Paho connect/publish exception)
                log.error("MQTT Integration Error", me);
            } else {
                log.error("Integration error: {}", payload);
            }
        };
    }

    @Bean
    public org.springframework.context.ApplicationListener<org.springframework.integration.mqtt.event.MqttIntegrationEvent> mqttListener() {
        return event -> {
            if (event instanceof org.springframework.integration.mqtt.event.MqttConnectionFailedEvent) {
                log.error("MQTT Connection Failed: {}", event.getCause().getMessage());
            } else if (event instanceof org.springframework.integration.mqtt.event.MqttSubscribedEvent) {
                log.info("MQTT Subscribed to topic: {}", event.getSource());
            } else {
                log.info("MQTT Event: {} - {}", event.getClass().getSimpleName(), event);
            }
        };
    }
}
