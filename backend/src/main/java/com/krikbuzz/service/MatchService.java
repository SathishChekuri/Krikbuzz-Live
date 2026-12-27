package com.krikbuzz.service;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.entity.Match;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.MatchRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MatchService {

    private final MatchRepository matchRepository;
    private final BallRepository ballRepository;

    @PostConstruct
    public void ensureDemoMatchExists() {
        if (!matchRepository.existsById("demo")) {
            matchRepository.save(Match.builder()
                    .id("demo")
                    .title("IND vs AUS - Live T20")
                    .teamA("IND")
                    .teamB("AUS")
                    .status("LIVE")
                    .innings(1)
                    .runs(0)
                    .wickets(0)
                    .legalBalls(0)
                    .currentSeq(0)
                    .build());
        }
    }

    public List<Match> getAllMatches() {
        return matchRepository.findAll();
    }

    public Match getMatch(String matchId) {
        return matchRepository.findById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + matchId));
    }

    public List<Ball> getBallsSince(String matchId, int since) {
        return ballRepository.findByMatchIdAndSeqGreaterThanOrderBySeqAsc(matchId, since);
    }

    @Transactional
    public synchronized Ball recordDelivery(String matchId, String batter, String bowler,
                                            int runs, boolean wicket, String wicketType,
                                            boolean legal, String extraType, String fallbackCommentary) {
        Match match = getMatch(matchId);

        int nextSeq = match.getCurrentSeq() + 1;
        int overNumber = match.getLegalBalls() / 6;
        int ballInOver = (match.getLegalBalls() % 6) + (legal ? 1 : 0);

        match.setCurrentSeq(nextSeq);
        match.setRuns(match.getRuns() + runs);
        if (wicket) {
            match.setWickets(match.getWickets() + 1);
        }
        if (legal) {
            match.setLegalBalls(match.getLegalBalls() + 1);
        }
        matchRepository.save(match);

        Ball ball = Ball.builder()
                .matchId(matchId)
                .seq(nextSeq)
                .innings(match.getInnings())
                .overNumber(overNumber)
                .ballInOver(ballInOver)
                .batter(batter)
                .bowler(bowler)
                .runs(runs)
                .wicket(wicket)
                .wicketType(wicketType)
                .legal(legal)
                .extraType(extraType)
                .commentary(fallbackCommentary)
                .timestamp(Instant.now())
                .build();

        return ballRepository.save(ball);
    }

    @Transactional
    public synchronized void resetMatch(String matchId) {
        Match match = getMatch(matchId);
        ballRepository.deleteByMatchId(matchId);
        match.setInnings(1);
        match.setRuns(0);
        match.setWickets(0);
        match.setLegalBalls(0);
        match.setCurrentSeq(0);
        match.setStatus("LIVE");
        matchRepository.save(match);
    }
}
