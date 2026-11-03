package com.clover.backend.domain.fortune.repository;

import com.clover.backend.domain.fortune.entity.Fortune;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface FortuneRepository extends JpaRepository<Fortune, Long> {

    // 1. 특정 날짜의 운세가 이미 DB에 존재하는지 확인
    boolean existsByFortuneDate(LocalDate fortuneDate);

    // 2. 특정 날짜의 운세 목록 조회
    List<Fortune> findByFortuneDate(LocalDate fortuneDate);
}