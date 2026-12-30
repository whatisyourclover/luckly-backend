package com.clover.backend.domain.fortune.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
public class GeminiFortuneResponseDto {

    private List<FortuneItem> fortunes;

    @Getter
    @NoArgsConstructor
    public static class FortuneItem {

        private String category;
        private String targetName;
        private Integer ranking;
        private String overallFortune;
        private String loveFortune;
        private String moneyFortune;
        private String studyFortune;
        private LuckyTip luckyTip;
        private String dailyMessage;
    }

    @Getter
    @NoArgsConstructor
    public static class LuckyTip {

        private String item;
        private List<Integer> numbers;
        private String place;
    }
}