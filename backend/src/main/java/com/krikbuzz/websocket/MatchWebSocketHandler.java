package com.krikbuzz.websocket;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.service.MatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class MatchWebSocketHandler extends TextWebSocketHandler {

    private final MatchService matchService;
    private final ObjectMapper objectMapper;
    private final Map<String, Set<WebSocketSession>> matchSessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        URI uri = session.getUri();
        String matchId = "demo";
        int since = 0;

        if (uri != null) {
            var params = UriComponentsBuilder.fromUri(uri).build().getQueryParams();
            if (params.getFirst("matchId") != null) {
                matchId = params.getFirst("matchId");
            }
            if (params.getFirst("since") != null) {
                try {
                    since = Integer.parseInt(params.getFirst("since"));
                } catch (NumberFormatException ignored) {
                }
            }
        }

        session.getAttributes().put("matchId", matchId);

        synchronized (session) {
            matchSessions.computeIfAbsent(matchId, k -> ConcurrentHashMap.newKeySet()).add(session);

            List<Ball> missedBalls = matchService.getBallsSince(matchId, since);
            for (Ball ball : missedBalls) {
                sendJson(session, ball);
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String matchId = (String) session.getAttributes().get("matchId");
        if (matchId != null && matchSessions.containsKey(matchId)) {
            matchSessions.get(matchId).remove(session);
        }
    }

    public void broadcastToMatch(String matchId, Object payload) {
        Set<WebSocketSession> sessions = matchSessions.get(matchId);
        if (sessions == null || sessions.isEmpty()) return;

        for (WebSocketSession session : sessions) {
            if (session.isOpen()) {
                synchronized (session) {
                    try {
                        sendJson(session, payload);
                    } catch (IOException ignored) {
                    }
                }
            }
        }
    }

    private void sendJson(WebSocketSession session, Object payload) throws IOException {
        String json = objectMapper.writeValueAsString(payload);
        session.sendMessage(new TextMessage(json));
    }
}
