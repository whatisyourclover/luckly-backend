package com.clover.backend.domain.fortune.controller;

import com.clover.backend.domain.fortune.dto.FortuneRequestDto;
import com.clover.backend.domain.fortune.dto.FortuneResponseDto;
import com.clover.backend.domain.fortune.dto.StarFortuneRequestDto;
import com.clover.backend.domain.fortune.dto.StarFortuneResponseDto;
import com.clover.backend.domain.fortune.service.FortuneService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fortune")
@RequiredArgsConstructor
public class FortuneController {

    private final FortuneService fortuneService;

    @PostMapping("/chinese")
    public ResponseEntity<FortuneResponseDto> getChineseFortune(
            @RequestBody FortuneRequestDto request
    ) {

        FortuneResponseDto response =
                fortuneService.getChineseFortune(
                        request.getTargetName()
                );

        return ResponseEntity.ok(response);
    }
    @PostMapping("/star")
public ResponseEntity<List<StarFortuneResponseDto>> getStarFortunes(
        @RequestBody StarFortuneRequestDto request
) {
    return ResponseEntity.ok(
            fortuneService.getStarFortunes(
                    request.getFortuneDate()
            )
    );
}
}