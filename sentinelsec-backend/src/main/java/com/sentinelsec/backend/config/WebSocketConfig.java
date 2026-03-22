package com.sentinelsec.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    
    private final ThreatNotificationHandler threatNotificationHandler;

    public WebSocketConfig(ThreatNotificationHandler threatNotificationHandler) {
        this.threatNotificationHandler = threatNotificationHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(threatNotificationHandler, "/ws")
                .setAllowedOrigins("*");
    }
}
