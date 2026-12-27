package com.krikbuzz.service;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.entity.Match;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.websocket.MatchWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AiService {

    @Value("${ai.api.key:}")
    private String apiKey;

    private final BallRepository ballRepository;
    private final MatchService matchService;
    private final MatchWebSocketHandler webSocketHandler;
    private final RestClient restClient = RestClient.create();

    private static final List<String> BLOCKED_WORDS = List.of(
            "idiot", "stupid", "moron", "hate", "kill", "trash", "abuse", "shut up", "loser", "dumb"
    );

    public boolean isMessageSafe(String text) {
        String lower = text.toLowerCase();
        for (String word : BLOCKED_WORDS) {
            if (lower.contains(word)) {
                return false;
            }
        }

        if (isApiKeyConfigured()) {
            String prompt = """
                    Classify whether the following live cricket fan chat message contains hate speech, harassment, slurs, threats, or severe abuse.
                    Reply with ONLY one word: SAFE or UNSAFE.
                    Message: "%s"
                    """.formatted(text.replace("\"", "'"));

            String reply = callGemini(prompt);
            if (reply != null && reply.trim().toUpperCase().contains("UNSAFE")) {
                return false;
            }
        }
        return true;
    }

    @Async
    public void generateBallCommentaryAsync(Ball ball) {
        if (!isApiKeyConfigured()) return;

        String prompt = """
                Write ONE exciting, concise line of cricket commentary (max 18 words) using ONLY these facts:
                Over: %d.%d, Bowler: %s, Batter: %s, Runs: %d, Wicket: %s, Extra: %s.
                Do not invent any other player names, scores, or match history.
                """.formatted(
                ball.getOverNumber(),
                ball.getBallInOver(),
                ball.getBowler(),
                ball.getBatter(),
                ball.getRuns(),
                ball.isWicket() ? ("YES (" + ball.getWicketType() + ")") : "NO",
                ball.getExtraType() != null ? ball.getExtraType() : "NONE"
        );

        String commentary = callGemini(prompt);
        if (commentary != null && !commentary.isBlank()) {
            String clean = commentary.trim().replaceAll("^\"|\"$", "");
            ball.setCommentary(clean);
            ballRepository.save(ball);

            webSocketHandler.broadcastToMatch(ball.getMatchId(), Map.of(
                    "type", "commentary",
                    "seq", ball.getSeq(),
                    "commentary", clean
            ));
        }
    }

    public String answerMatchQuestion(String matchId, String question) {
        Match match = matchService.getMatch(matchId);
        List<Ball> balls = ballRepository.findByMatchIdOrderBySeqAsc(matchId);

        if (balls.isEmpty()) {
            return "No deliveries have been bowled in this match yet, so I cannot answer that from match data.";
        }

        // Aggregate exact stats from stored balls
        Map<String, Integer> batterRuns = new LinkedHashMap<>();
        Map<String, Integer> batterBalls = new LinkedHashMap<>();
        Map<String, Integer> bowlerWickets = new LinkedHashMap<>();
        Map<String, Integer> bowlerRunsConceded = new LinkedHashMap<>();
        int fours = 0;
        int sixes = 0;

        for (Ball b : balls) {
            if (!"WD".equals(b.getExtraType())) {
                batterRuns.merge(b.getBatter(), b.getRuns(), Integer::sum);
                batterBalls.merge(b.getBatter(), 1, Integer::sum);
            }
            if (b.getRuns() == 4) fours++;
            if (b.getRuns() == 6) sixes++;

            bowlerRunsConceded.merge(b.getBowler(), b.getRuns(), Integer::sum);
            if (b.isWicket()) {
                bowlerWickets.merge(b.getBowler(), 1, Integer::sum);
            }
        }

        String batterStats = batterRuns.entrySet().stream()
                .map(e -> e.getKey() + ": " + e.getValue() + " runs (" + batterBalls.getOrDefault(e.getKey(), 0) + " balls)")
                .collect(Collectors.joining("; "));

        String bowlerStats = bowlerRunsConceded.entrySet().stream()
                .map(e -> e.getKey() + ": " + bowlerWickets.getOrDefault(e.getKey(), 0) + " wickets, " + e.getValue() + " runs conceded")
                .collect(Collectors.joining("; "));

        String context = """
                Match: %s (%s vs %s), Status: %s, Innings: %d
                Total Score: %d/%d in %s overs (Run Rate: %.2f)
                Total Fours: %d, Total Sixes: %d, Total Deliveries Recorded: %d
                Batting Stats: %s
                Bowling Stats: %s
                """.formatted(
                match.getTitle(), match.getTeamA(), match.getTeamB(), match.getStatus(), match.getInnings(),
                match.getRuns(), match.getWickets(), match.getOvers(), match.getRunRate(),
                fours, sixes, balls.size(),
                batterStats.isEmpty() ? "None" : batterStats,
                bowlerStats.isEmpty() ? "None" : bowlerStats
        );

        if (isApiKeyConfigured()) {
            String prompt = """
                    You are a strict cricket data assistant. Answer the user's question using ONLY the verified match statistics below.
                    RULES:
                    1. Never invent, estimate, or guess any number or fact not explicitly present in the data.
                    2. If the provided data does not contain the information needed to answer (such as weather, toss, venue, or player ages), politely refuse and say that information is not available in the stored match data.
                    3. Keep the answer concise (1-2 sentences).

                    VERIFIED MATCH DATA:
                    %s

                    USER QUESTION: %s
                    """.formatted(context, question);

            String aiResponse = callGemini(prompt);
            if (aiResponse != null && !aiResponse.isBlank()) {
                return aiResponse.trim();
            }
        }
        return buildDeterministicFallbackAnswer(question.toLowerCase(), match, batterRuns, bowlerWickets, fours, sixes);
    }

    private String buildDeterministicFallbackAnswer(String q, Match match,
                                                    Map<String, Integer> batterRuns,
                                                    Map<String, Integer> bowlerWickets,
                                                    int fours, int sixes) {
        if (q.contains("top scorer") || q.contains("most runs") || q.contains("highest")) {
            return batterRuns.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(e -> e.getKey() + " is the top scorer with " + e.getValue() + " runs.")
                    .orElse("No runs have been scored yet.");
        }
        if (q.contains("wicket") || q.contains("bowler")) {
            return bowlerWickets.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .filter(e -> e.getValue() > 0)
                    .map(e -> e.getKey() + " leads the bowling with " + e.getValue() + " wicket(s).")
                    .orElse("No wickets have fallen yet.");
        }
        if (q.contains("score") || q.contains("runs") || q.contains("rate") || q.contains("over")) {
            return String.format("%s are %d/%d in %s overs (Run Rate: %.2f) with %d fours and %d sixes.",
                    match.getTeamA(), match.getRuns(), match.getWickets(), match.getOvers(), match.getRunRate(), fours, sixes);
        }
        return "I cannot answer that from the stored match data, which only tracks ball-by-ball runs, wickets, batters, and bowlers.";
    }

    private boolean isApiKeyConfigured() {
        return apiKey != null && !apiKey.isBlank() && !apiKey.equals("your_key_here");
    }

    @SuppressWarnings("unchecked")
    private String callGemini(String prompt) {
        try {
            String url = "https://googleapis.com" + apiKey;
            Map<String, Object> body = Map.of(
                    "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt))))
            );

            Map<String, Object> response = restClient.post()
                    .uri(url)
                    .header("Content-Type", "application/json")
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            if (response != null && response.containsKey("candidates")) {
                List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
                if (!candidates.isEmpty()) {
                    Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
                    List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
                    if (!parts.isEmpty()) {
                        return (String) parts.get(0).get("text");
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
