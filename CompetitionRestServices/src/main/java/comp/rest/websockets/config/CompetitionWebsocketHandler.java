package comp.rest.websockets.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import comp.model.Challenge;
import comp.rest.websockets.DTO.ChallengeUpdateDTO;
import comp.rest.websockets.DTO.ChallengeUpdateType;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class CompetitionWebsocketHandler extends TextWebSocketHandler {
    private static List<WebSocketSession> sessions = new CopyOnWriteArrayList<>();

    public CompetitionWebsocketHandler() {
        System.out.println("Constructing new CompetitionWebsocketHandler");
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) {
        System.out.println("[Websocket] New TextMessage: " + message.getPayload());
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        System.out.println("New websocket session established: " + session.getId());
        sessions.add(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        System.out.println("Removing websocket session: " + session.getId());
        sessions.remove(session);
    }

    public void sendUsersAll(ChallengeUpdateDTO challengeUpdateDTO) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            String result = objectMapper.writeValueAsString(challengeUpdateDTO);

            System.out.println("Websockets sending data: " + result);
            for (WebSocketSession webSocketSession : sessions) {
                try {
                    webSocketSession.sendMessage(new TextMessage(result));
                } catch (IOException e) {
                    System.err.println("Error sending message to websocket: " + e);
                }
            }
        } catch (Exception e) {
            System.err.println("Error writing object: " + e);
        }
    }
}
