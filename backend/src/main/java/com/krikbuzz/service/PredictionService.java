package com.krikbuzz.service;

import com.krikbuzz.dto.PredictionRequest;
import com.krikbuzz.entity.Ball;
import com.krikbuzz.entity.Match;
import com.krikbuzz.entity.Prediction;
import com.krikbuzz.entity.User;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.PredictionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
@RequiredArgsConstructor
public class PredictionService {

    private static final List<String> BUCKETS = List.of("0-5", "6-10", "11+");

    private final PredictionRepository predictionRepository;
    private final BallRepository ballRepository;
    private final MatchService matchService;

    @Transactional
    public Prediction submitPrediction(String matchId, User user, PredictionRequest req) {
        if (!BUCKETS.contains(req.getBucket())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bucket must be 0-5, 6-10, or 11+");
        }

        Match match = matchService.getMatch(matchId);
        int currentOver = match.getLegalBalls() / 6;

        if (req.getInnings() < match.getInnings() ||
           (req.getInnings() == match.getInnings() && req.getOver() <= currentOver && match.getLegalBalls() > req.getOver() * 6)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Over has already started; predictions are locked");
        }

        if (predictionRepository.existsByMatchIdAndUserIdAndInningsAndOverNumber(
                matchId, user.getId(), req.getInnings(), req.getOver())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Prediction already submitted for this over");
        }

        Prediction prediction = Prediction.builder()
                .matchId(matchId)
                .userId(user.getId())
                .userName(user.getName())
                .innings(req.getInnings())
                .overNumber(req.getOver())
                .bucket(req.getBucket())
                .scored(false)
                .points(0)
                .build();

        return predictionRepository.save(prediction);
    }

    @Transactional
    public void scoreCompletedOver(String matchId, int innings, int completedOver) {
        List<Prediction> pending = predictionRepository
                .findByMatchIdAndInningsAndOverNumberAndScoredFalse(matchId, innings, completedOver);
        if (pending.isEmpty()) return;

        List<Ball> overBalls = ballRepository.findByMatchIdAndInningsAndOverNumber(matchId, innings, completedOver);
        int totalOverRuns = overBalls.stream().mapToInt(Ball::getRuns).sum();
        String actualBucket = toBucket(totalOverRuns);

        int actualIndex = BUCKETS.indexOf(actualBucket);

        for (Prediction p : pending) {
            int predIndex = BUCKETS.indexOf(p.getBucket());
            int diff = Math.abs(actualIndex - predIndex);

            int pts = (diff == 0) ? 10 : (diff == 1 ? 3 : 0);
            p.setPoints(pts);
            p.setScored(true);
        }
        predictionRepository.saveAll(pending);
    }

    public List<Map<String, Object>> getLeaderboard(String matchId) {
        List<Prediction> all = predictionRepository.findByMatchId(matchId);
        Map<Long, Map<String, Object>> scores = new HashMap<>();

        for (Prediction p : all) {
            scores.computeIfAbsent(p.getUserId(), id -> {
                Map<String, Object> entry = new LinkedHashMap<>();
                entry.put("userId", p.getUserId());
                entry.put("name", p.getUserName());
                entry.put("points", 0);
                entry.put("predictionsCount", 0);
                return entry;
            });
            Map<String, Object> entry = scores.get(p.getUserId());
            entry.put("points", (int) entry.get("points") + p.getPoints());
            entry.put("predictionsCount", (int) entry.get("predictionsCount") + 1);
        }

        List<Map<String, Object>> leaderboard = new ArrayList<>(scores.values());
        leaderboard.sort((a, b) -> Integer.compare((int) b.get("points"), (int) a.get("points")));
        return leaderboard;
    }

    private String toBucket(int runs) {
        if (runs <= 5) return "0-5";
        if (runs <= 10) return "6-10";
        return "11+";
    }
}
