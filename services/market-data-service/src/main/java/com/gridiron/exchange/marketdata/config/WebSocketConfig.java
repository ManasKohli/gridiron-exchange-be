package com.gridiron.exchange.marketdata.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * A browser connects once to {@code /ws} (SockJS fallback for browsers/proxies that block raw
 * WebSockets) and subscribes to {@code /topic/prices/<playerId>} to get that player's price pushed
 * live — see {@link com.gridiron.exchange.marketdata.messaging.PricePublisher}. There's no {@code
 * /app} destination here because browsers only ever receive on this socket, never send.
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

  @Override
  public void configureMessageBroker(MessageBrokerRegistry registry) {
    registry.enableSimpleBroker("/topic");
  }

  @Override
  public void registerStompEndpoints(StompEndpointRegistry registry) {
    registry.addEndpoint("/ws").withSockJS();
  }
}
