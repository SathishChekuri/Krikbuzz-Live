package com.krikbuzz.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "matches")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Match {

    @Id
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String teamA;

    @Column(nullable = false)
    private String teamB;

    @Column(nullable = false)
    private String status; 

    @Builder.Default
    private int innings = 1;

    @Builder.Default
    private int runs = 0;

    @Builder.Default
    private int wickets = 0;

    @Builder.Default
    private int legalBalls = 0; 

    @Builder.Default
    private int currentSeq = 0;

    public String getOvers() {
        int completedOvers = legalBalls / 6;
        int ballsInOver = legalBalls % 6;
        return completedOvers + "." + ballsInOver;
    }

    public double getRunRate() {
        if (legalBalls == 0) return 0.0;
        double oversDecimal = legalBalls / 6.0;
        return Math.round((runs / oversDecimal) * 100.0) / 100.0;
    }
}
