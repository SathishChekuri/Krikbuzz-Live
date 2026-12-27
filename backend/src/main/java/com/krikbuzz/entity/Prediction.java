package com.krikbuzz.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "predictions", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"matchId", "userId", "innings", "overNumber"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String matchId;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String userName;

    @Column(nullable = false)
    private int innings;

    @Column(nullable = false)
    private int overNumber;

    @Column(nullable = false)
    private String bucket;

    @Builder.Default
    private boolean scored = false;

    @Builder.Default
    private int points = 0;
}
