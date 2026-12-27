package com.krikbuzz.controller;

import com.krikbuzz.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/matches/{matchId}/ask")
@RequiredArgsConstructor
public class AskController {

    private final AiService aiService;

    @PostMapping
    public Map<String, String> askMatch(
            @PathVariable String matchId,
            @RequestBody Map<String, String> body) {
        String question = body.get("question");
        if (question == null || question.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question is required");
        }
        String answer = aiService.answerMatchQuestion(matchId, question);
        return Map.of("answer", answer);
    }
}
