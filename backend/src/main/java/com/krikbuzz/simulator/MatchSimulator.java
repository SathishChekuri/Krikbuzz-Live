package com.krikbuzz.simulator;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.entity.Match;
import com.krikbuzz.service.AiService;
import com.krikbuzz.service.MatchService;
import com.krikbuzz.service.PredictionService;
import com.krikbuzz.websocket.MatchWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class MatchSimulator {

    private final MatchService matchService;
    private final PredictionService predictionService;
    private final MatchWebSocketHandler webSocketHandler;
    private final Random random = new Random();
    private final AiService aiService;
    private static final List<String> BATTERS = List.of(
            "R. Sharma", "V. Kohli", "S. Yadav", "H. Pandya", "R. Pant", "R. Jadeja"
    );
    private static final List<String> BOWLERS = List.of(
            "M. Starc", "P. Cummins", "J. Hazlewood", "A. Zampa", "G. Maxwell"
    );

    @Scheduled(fixedRate = 3000)
    public void tickDemoMatch() {
        simulateNextBall("demo");
    }

    public Ball simulateNextBall(String matchId) {
        Match match = matchService.getMatch(matchId);

        if (match.getLegalBalls() >= 120 || match.getWickets() >= 10) {
            matchService.resetMatch(matchId);
            match = matchService.getMatch(matchId);
        }
        
        String batter = BATTERS.get(Math.min(match.getWickets(), BATTERS.size() - 1));
        String bowler = BOWLERS.get((match.getLegalBalls() / 6) % BOWLERS.size());

        int roll = random.nextInt(100);
        int runs = 0;
        boolean wicket = false;
        String wicketType = null;
        boolean legal = true;
        String extraType = null;
        String summary;

        if (roll < 5) {
            runs = 1;
            legal = false;
            extraType = "WD";
            summary = bowler + " bowls a wide down the leg side, 1 extra run.";
        } else if (roll < 11) {
            wicket = true;
            wicketType = random.nextBoolean() ? "CAUGHT" : "BOWLED";
            summary = "OUT! " + batter + " is " + wicketType.toLowerCase() + " by " + bowler + "!";
        } else if (roll < 38) {
            runs = 0;
            summary = "Dot ball! Good length delivery from " + bowler + " defended solidly by " + batter + ".";
        } else if (roll < 72) {
            runs = 1;
            summary = batter + " works it into the gap for a quick single off " + bowler + ".";
        } else if (roll < 82) {
            runs = 2;
            summary = "Good running! " + batter + " pushes " + bowler + " through cover for two runs.";
        } else if (roll < 94) {
            runs = 4;
            summary = "FOUR! Cracked through the covers by " + batter + " off " + bowler + "!";
        } else {
            runs = 6;
            summary = "SIX! Massive hit over long-on by " + batter + " off " + bowler + "!";
        }
        Ball ball = matchService.recordDelivery(
                matchId, batter, bowler, runs, wicket, wicketType, legal, extraType, summary
        );

        webSocketHandler.broadcastToMatch(matchId, ball);
        aiService.generateBallCommentaryAsync(ball);
        if (ball.isLegal() && ball.getBallInOver() == 6) {
            predictionService.scoreCompletedOver(matchId, ball.getInnings(), ball.getOverNumber());
            webSocketHandler.broadcastToMatch(matchId, Map.of(
                    "type", "leaderboard",
                    "leaderboard", predictionService.getLeaderboard(matchId)
            ));
        }

        return ball;
    }
}
