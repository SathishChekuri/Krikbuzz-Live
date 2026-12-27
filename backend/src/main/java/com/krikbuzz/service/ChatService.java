package com.krikbuzz.service;

import com.krikbuzz.entity.ChatMessage;
import com.krikbuzz.entity.User;
import com.krikbuzz.repository.ChatMessageRepository;
import com.krikbuzz.websocket.MatchWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final AiService aiService;
    private final MatchService matchService;
    private final MatchWebSocketHandler webSocketHandler;

    private final Map<Long, Deque<Long>> userMessageTimestamps = new ConcurrentHashMap<>();

    public ChatMessage postMessage(String matchId, User user, String text) {
        matchService.getMatch(matchId); // Ensure match exists

        if (text == null || text.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message text cannot be empty");
        }
        long now = System.currentTimeMillis();
        Deque<Long> timestamps = userMessageTimestamps.computeIfAbsent(user.getId(), k -> new ArrayDeque<>());
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && now - timestamps.peekFirst() > 10_000L) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= 5) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Rate limit exceeded: max 5 messages per 10 seconds");
            }
            timestamps.addLast(now);
        }
        if (!aiService.isMessageSafe(text)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Message blocked by AI moderation");
        }

        ChatMessage saved = chatMessageRepository.save(ChatMessage.builder()
                .matchId(matchId)
                .userId(user.getId())
                .userName(user.getName())
                .text(text.trim())
                .timestamp(Instant.now())
                .build());

        webSocketHandler.broadcastToMatch(matchId, saved);
        return saved;
    }

    public List<ChatMessage> getRecentMessages(String matchId) {
        List<ChatMessage> msgs = chatMessageRepository.findTop50ByMatchIdOrderByTimestampDesc(matchId);
        Collections.reverse(msgs);
        return msgs;
    }
}
