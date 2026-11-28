package com.clover.backend.domain.fortune.dto;

import com.clover.backend.domain.fortune.entity.Fortune;
import lombok.Getter;
import java.time.LocalDate;

@Getter
public class StarFortuneResponseDto {

    private final String category;
    private final String targetName;
    private final Integer ranking;
    private final String overallFortune;
    private final LocalDate fortuneDate;

    public StarFortuneResponseDto(Fortune fortune) {
        this.category = fortune.getCategory();
        this.targetName = fortune.getTargetName();
        this.ranking = fortune.getRanking();
        this.overallFortune = fortune.getOverallFortune();
        this.fortuneDate = fortune.getFortuneDate();
    }
}