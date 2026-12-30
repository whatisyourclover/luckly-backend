package com.clover.backend.domain.fortune.scheduler;

import com.clover.backend.domain.fortune.service.GeminiFortuneService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class FortuneScheduler {

    private final GeminiFortuneService geminiFortuneService;

    //서버가 켜질 때 테스트를 위해 1회 자동 실행 하기 위함
    @EventListener(ApplicationReadyEvent.class)
    public void runOnStart() {
        log.info("서버 기동 완료 - 운세 데이터 수집을 시작합니다.");
        geminiFortuneService.fetchAndSaveAllFortunes();
    }

    // 크론을 이용해서 매일 자정(00:00:00)마다 자동으로 수집 실행
    @Scheduled(cron = "0 0 0 * * *")
    public void scheduleDailyFetch() {
        log.info("자정 스케줄러 실행 - 오늘 자 운세 데이터 수집 시작");
        geminiFortuneService.fetchAndSaveAllFortunes();
    }
}