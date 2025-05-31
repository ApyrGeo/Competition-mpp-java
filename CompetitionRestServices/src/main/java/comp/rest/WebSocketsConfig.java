package comp.rest;

import comp.rest.websockets.config.CompetitionWebsocketHandler;
import comp.rest.websockets.notification.CompetitionNotificationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketsConfig implements WebSocketConfigurer {

    @Bean
    public CompetitionWebsocketHandler competitionWebsocketHandler() {
        return new CompetitionWebsocketHandler();
    }

    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(competitionWebsocketHandler(), "/ws/competition/challenges").setAllowedOrigins("*");
        System.out.println("Registered WebSocket Handler for competitions");
    }
}
