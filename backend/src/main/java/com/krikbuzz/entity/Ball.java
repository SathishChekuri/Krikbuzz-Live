package com.krikbuzz.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "balls", indexes = {
    @Index(name = "idx_match_seq", columnList = "matchId, seq")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ball {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String matchId;

    @Column(nullable = false)
    private int seq; 

    private int innings;
    private int overNumber; 
    private int ballInOver; 
    private String batter;
    private String bowler;

    private int runs;
    private boolean wicket;
    private String wicketType; 

    @Builder.Default
    private boolean legal = true; 
    private String extraType; 

    @Column(length = 500)
    private String commentary;

    @Builder.Default
    private Instant timestamp = Instant.now();

    @Transient
    @JsonProperty("type")
    public String getType() {
        return "ball";
    }
}
