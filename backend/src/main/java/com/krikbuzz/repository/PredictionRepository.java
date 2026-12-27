package com.krikbuzz.repository;

import com.krikbuzz.entity.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {
    boolean existsByMatchIdAndUserIdAndInningsAndOverNumber(
            String matchId, Long userId, int innings, int overNumber);

    List<Prediction> findByMatchIdAndInningsAndOverNumberAndScoredFalse(
            String matchId, int innings, int overNumber);

    List<Prediction> findByMatchId(String matchId);

    void deleteByMatchId(String matchId);
}
