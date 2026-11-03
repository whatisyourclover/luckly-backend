package com.clover.backend.domain.fortune.dto;

import com.clover.backend.domain.fortune.entity.Fortune;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class ExternalFortuneResponseDto {

    private String category;   // 운세 카테고리
    private String targetName; // 상세 대상 명칭
    private String content;    // 운세 해설 본문

    // DTO를 DB에 저장할 Entity 객체로 변환해준다.
    public Fortune toEntity(LocalDate fortuneDate) {
        return Fortune.builder()
                .category(this.category)
                .targetName(this.targetName)
                .content(this.content)
                .fortuneDate(fortuneDate)
                .build();
    }
}