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
        private String category;   // 어떤 운세인지를 위한 변수 별자리인지 띠인지
        private String targetName; // 예: "양자리", "쥐띠"
        private String content;    // 운세 본문
    }
}