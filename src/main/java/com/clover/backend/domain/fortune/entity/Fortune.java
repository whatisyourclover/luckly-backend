package com.clover.backend.domain.fortune.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Fortune {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String category;
    private String targetName;

    @Column(columnDefinition = "TEXT")
    private String loveFortune;

    @Column(columnDefinition = "TEXT")
    private String moneyFortune;

    @Column(columnDefinition = "TEXT")
    private String studyFortune;

    private String luckyItem;
    private String luckyNumbers;
    private String luckyPlace;

    @Column(columnDefinition = "TEXT")
    private String dailyMessage;

    private LocalDate fortuneDate;
    private Integer ranking;

    @Column(columnDefinition = "TEXT")
    private String overallFortune;
}