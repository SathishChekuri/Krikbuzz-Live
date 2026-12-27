package com.krikbuzz.controller;

import com.krikbuzz.dto.PredictionRequest;
import com.krikbuzz.entity.Prediction;
import com.krikbuzz.entity.User;
import com.krikbuzz.service.PredictionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/matches/{matchId}")
@RequiredArgsConstructor
public class PredictionController {

    private final PredictionService predictionService;

    @PostMapping("/predictions")
    public ResponseEntity<Prediction> createPrediction(
            @PathVariable String matchId,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody PredictionRequest request) {
        Prediction saved = predictionService.submitPrediction(matchId, user, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/leaderboard")
    public List<Map<String, Object>> getLeaderboard(@PathVariable String matchId) {
        return predictionService.getLeaderboard(matchId);
    }
}
