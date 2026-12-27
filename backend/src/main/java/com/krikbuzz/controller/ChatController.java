package com.krikbuzz.controller;

import com.krikbuzz.entity.ChatMessage;
import com.krikbuzz.entity.User;
import com.krikbuzz.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/matches/{matchId}/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @GetMapping
    public List<ChatMessage> getChat(@PathVariable String matchId) {
        return chatService.getRecentMessages(matchId);
    }

    @PostMapping
    public ResponseEntity<ChatMessage> sendChat(
            @PathVariable String matchId,
            @AuthenticationPrincipal User user,
            @RequestBody Map<String, String> body) {
        ChatMessage saved = chatService.postMessage(matchId, user, body.get("text"));
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
