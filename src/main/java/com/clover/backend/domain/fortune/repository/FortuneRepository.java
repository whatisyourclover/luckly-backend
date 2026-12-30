package com.clover.backend.domain.fortune.repository;

import com.clover.backend.domain.fortune.entity.Fortune;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FortuneRepository extends JpaRepository<Fortune, Long> {

    //특정 날짜의 운세가 이미 DB에 존재하는지 확인
    boolean existsByFortuneDate(LocalDate fortuneDate);

    //특정 날짜의 운세 목록 조회
    List<Fortune> findByFortuneDate(LocalDate fortuneDate);

    Optional<Fortune> findByCategoryAndTargetNameAndFortuneDate(
            String category,
            String targetName,
            LocalDate fortuneDate
    );
    List<Fortune> findByCategoryAndFortuneDateOrderByRankingAsc(
        String category,
        LocalDate fortuneDate
);
}