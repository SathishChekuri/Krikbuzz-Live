package com.krikbuzz.repository;

import com.krikbuzz.entity.Ball;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BallRepository extends JpaRepository<Ball, Long> {
    List<Ball> findByMatchIdAndSeqGreaterThanOrderBySeqAsc(String matchId, int since);
    List<Ball> findByMatchIdOrderBySeqAsc(String matchId);
    List<Ball> findByMatchIdAndInningsAndOverNumber(String matchId, int innings, int overNumber);
    void deleteByMatchId(String matchId);
}
