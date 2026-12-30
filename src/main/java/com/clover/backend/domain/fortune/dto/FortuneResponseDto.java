package com.clover.backend.domain.fortune.dto;

import com.clover.backend.domain.fortune.entity.Fortune;
import lombok.Getter;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Getter
public class FortuneResponseDto {

    private final String category;
    private final String targetName;
    private final String loveFortune;
    private final String moneyFortune;
    private final String studyFortune;
    private final LuckyTip luckyTip;
    private final String dailyMessage;
    private final LocalDate fortuneDate;

    public FortuneResponseDto(Fortune fortune) {
        this.category = fortune.getCategory();
        this.targetName = fortune.getTargetName();
        this.loveFortune = fortune.getLoveFortune();
        this.moneyFortune = fortune.getMoneyFortune();
        this.studyFortune = fortune.getStudyFortune();
        this.dailyMessage = fortune.getDailyMessage();
        this.fortuneDate = fortune.getFortuneDate();

        this.luckyTip = new LuckyTip(
                fortune.getLuckyItem(),
                Arrays.stream(fortune.getLuckyNumbers().split(","))
                        .map(String::trim)
                        .map(Integer::parseInt)
                        .toList(),
                fortune.getLuckyPlace()
        );
    }

    @Getter
    @AllArgsConstructor
    public static class LuckyTip {
        private String item;
        private List<Integer> numbers;
        private String place;
    }
}