package com.clover.backend.domain.fortune.service;

import com.clover.backend.domain.fortune.dto.GeminiFortuneResponseDto;
import com.clover.backend.domain.fortune.entity.Fortune;
import com.clover.backend.domain.fortune.repository.FortuneRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GeminiFortuneService {

private final FortuneRepository fortuneRepository;
private final RestTemplate restTemplate = createRestTemplate();

private RestTemplate createRestTemplate() {
    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(5000); // 연결 타임아웃 5초
    factory.setReadTimeout(120000);   // 응답 타임아웃 10초
    return new RestTemplate(factory);
}
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${gemini.api.key}")
    private String apiKey;

    @Transactional
    public void fetchAndSaveAllFortunes() {
        LocalDate today = LocalDate.now();

        if (fortuneRepository.existsByFortuneDate(today)) {
            log.info("오늘자({}) 운세 데이터가 이미 존재합니다.", today);
            return;
        }

        log.info("Gemini API를 통해 24가지 운세 데이터 수집을 시작합니다. 날짜: {}", today);

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=" + apiKey;

        String prompt = """
        오늘(%s)의 운세를 생성해줘.

        [띠 운세: CHINESE]

        대상:
        쥐띠, 소띠, 호랑이띠, 토끼띠,
        용띠, 뱀띠, 말띠, 양띠,
        원숭이띠, 닭띠, 개띠, 돼지띠

        생성 항목:
        - loveFortune: 연애운 (2문장)
        - moneyFortune: 금전운 (2문장)
        - studyFortune: 학업운 (2문장)
        - luckyTip: 행운의 아이템, 숫자 2개, 장소
        - dailyMessage: 오늘의 한마디 (1문장)

        ranking과 overallFortune은 null로 설정해줘.

        [별자리 운세: STAR]

        대상:
        양자리, 황소자리, 쌍둥이자리, 게자리,
        사자자리, 처녀자리, 천칭자리, 전갈자리,
        사수자리, 염소자리, 물병자리, 물고기자리

        생성 항목:
        - ranking: 1~12위 운세 순위
        - overallFortune: 종합 운세 (2~3문장)

        순위는 1위부터 12위까지 중복 없이 배정해줘.
        나머지 상세 운세 필드는 null로 설정해줘.

        [공통 조건]

        - 모든 운세는 자연스러운 한국어 존댓말로 작성해줘.
        - 띠 12개와 별자리 12개를 빠짐없이 생성해줘.
        - 최상위 JSON 구조는 반드시 객체여야 해.
        - fortunes 배열 안에 24개의 운세 객체를 넣어줘.
        - JSON 이외의 설명은 포함하지 마.

        [JSON 응답 형식]

        {
            "fortunes": [
                {
                    "category": "CHINESE",
                    "targetName": "쥐띠",
                    "ranking": null,
                    "overallFortune": null,
                    "loveFortune": "연애운 내용",
                    "moneyFortune": "금전운 내용",
                    "studyFortune": "학업운 내용",
                    "luckyTip": {
                        "item": "초록색 소품",
                        "numbers": [3, 7],
                        "place": "도서관"
                    },
                    "dailyMessage": "오늘의 한마디"
                },
                {
                    "category": "STAR",
                    "targetName": "천칭자리",
                    "ranking": 1,
                    "overallFortune": "종합 운세 내용",
                    "loveFortune": null,
                    "moneyFortune": null,
                    "studyFortune": null,
                    "luckyTip": null,
                    "dailyMessage": null
                }
            ]
        }
        """.formatted(today);

        try {
            // Gemini API 요청 바디 구성
            Map<String, Object> requestBody = new HashMap<>();
            Map<String, Object> contentPart = Map.of("text", prompt);
            Map<String, Object> contents = Map.of("parts", List.of(contentPart));
            requestBody.put("contents", List.of(contents));

            // JSON 응답 형식 강제 옵션
            Map<String, Object> generationConfig = Map.of("response_mime_type", "application/json");
            requestBody.put("generationConfig", generationConfig);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity< Map < String, Object > > entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                // Gemini 응답 JSON에서 텍스트 추출
                var jsonNode = objectMapper.readTree(response.getBody());
                String jsonText = jsonNode.path("candidates").get(0)
                        .path("content").path("parts").get(0)
                        .path("text").asText();

                // 추출한 텍스트를 DTO 객체로 변환
                GeminiFortuneResponseDto dto = objectMapper.readValue(jsonText, GeminiFortuneResponseDto.class);

                if (dto.getFortunes() != null) {
                    for (GeminiFortuneResponseDto.FortuneItem item : dto.getFortunes()) {
                        Fortune fortune = Fortune.builder()
                            .category(item.getCategory())
                            .targetName(item.getTargetName())
                            .ranking(item.getRanking())
                            .overallFortune(item.getOverallFortune())
                            .loveFortune(item.getLoveFortune())
                            .moneyFortune(item.getMoneyFortune())
                            .studyFortune(item.getStudyFortune())
                            .luckyItem(
                                    item.getLuckyTip() != null
                                            ? item.getLuckyTip().getItem()
                                            : null
                            )
                            .luckyNumbers(
                                    item.getLuckyTip() != null
                                            && item.getLuckyTip().getNumbers() != null
                                            ? item.getLuckyTip().getNumbers()
                                                .stream()
                                                .map(String::valueOf)
                                                .collect(Collectors.joining(","))
                                            : null
                            )
                            .luckyPlace(
                                    item.getLuckyTip() != null
                                            ? item.getLuckyTip().getPlace()
                                            : null
                            )
                            .dailyMessage(item.getDailyMessage())
                            .fortuneDate(today)
                            .build();

                    fortuneRepository.save(fortune);
                    }
                    log.info("총 {}건의 운세 데이터 저장 완료!", dto.getFortunes().size());
                }
            }
        } catch (Exception e) {
            log.error("Gemini API 호출 중 오류 발생: {}", e.getMessage(), e);
        }
    }
}