package com.clover.backend.domain.fortune.service;

import com.clover.backend.domain.fortune.dto.FortuneResponseDto;
import com.clover.backend.domain.fortune.entity.Fortune;
import com.clover.backend.domain.fortune.repository.FortuneRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.Set;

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
}