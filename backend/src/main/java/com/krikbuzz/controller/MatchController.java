package com.krikbuzz.controller;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.entity.Match;
import com.krikbuzz.service.MatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;

    @GetMapping
    public List<Match> listMatches() {
        return matchService.getAllMatches();
    }

    @GetMapping("/{id}")
    public Match getMatch(@PathVariable String id) {
        return matchService.getMatch(id);
    }

    @GetMapping("/{id}/balls")
    public Map<String, List<Ball>> getBallsSince(
            @PathVariable String id,
            @RequestParam(defaultValue = "0") int since) {
        return Map.of("balls", matchService.getBallsSince(id, since));
    }
}
