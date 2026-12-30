package com.clover.backend.domain.fortune.service;

import com.clover.backend.domain.fortune.dto.FortuneResponseDto;
import com.clover.backend.domain.fortune.dto.StarFortuneResponseDto;
import com.clover.backend.domain.fortune.entity.Fortune;
import com.clover.backend.domain.fortune.repository.FortuneRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.Set;
import java.util.List;
import com.clover.backend.domain.fortune.dto.StarFortuneResponseDto;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FortuneService {

    private final FortuneRepository fortuneRepository;

    private static final Set<String> CHINESE_SIGNS = Set.of(
            "쥐띠", "소띠", "호랑이띠", "토끼띠",
            "용띠", "뱀띠", "말띠", "양띠",
            "원숭이띠", "닭띠", "개띠", "돼지띠"
    );

    public FortuneResponseDto getChineseFortune(String targetName) {

        if (targetName == null || !CHINESE_SIGNS.contains(targetName)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "잘못된 띠 이름입니다."
            );
        }

        Fortune fortune = fortuneRepository
                .findByCategoryAndTargetNameAndFortuneDate(
                        "CHINESE",
                        targetName,
                        LocalDate.now()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "오늘의 운세 데이터가 존재하지 않습니다."
                ));

        return new FortuneResponseDto(fortune);
    }
    public List<StarFortuneResponseDto> getStarFortunes(
        LocalDate fortuneDate
) {
    if (fortuneDate == null ||
            fortuneDate.isAfter(LocalDate.now())) {

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "잘못된 조회 날짜입니다."
        );
    }

    List<Fortune> fortunes = fortuneRepository
            .findByCategoryAndFortuneDateOrderByRankingAsc(
                    "STAR", fortuneDate
            );

    if (fortunes.isEmpty()) {
        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "해당 날짜의 별자리 운세가 존재하지 않습니다."
        );
    }

    return fortunes.stream()
            .map(StarFortuneResponseDto::new)
            .toList();
}
}