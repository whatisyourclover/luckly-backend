package com.clover.backend.domain.fortune.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class StarFortuneRequestDto {

    private LocalDate fortuneDate;
}