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

@Slf4j
@Service
@RequiredArgsConstructor
public class GeminiFortuneService {

    private final FortuneRepository fortuneRepository;
    // 기존: private final RestTemplate restTemplate;
// 수정: 타임아웃을 설정하여 직접 객체 생성
private final RestTemplate restTemplate = createRestTemplate();

private RestTemplate createRestTemplate() {
    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(5000); // 연결 타임아웃 5초
    factory.setReadTimeout(10000);   // 응답 타임아웃 10초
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
            다음 24개 항목 전체에 대해 운세를 작성해줘. 운세를 작성할때는 실제 이사람의 오늘 운세를 찾아서 알려주면 좋겠어:
            1. 12별자리: 양자리, 황소자리, 쌍둥이자리, 게자리, 사자자리, 처녀자리, 천칭자리, 전갈자리, 사수자리, 염소자리, 물병자리, 물고기자리 (category: "STAR")
            2. 12지신 띠: 쥐띠, 소띠, 호랑이띠, 토끼띠, 용띠, 뱀띠, 말띠, 양띠, 원숭이띠, 닭띠, 개띠, 돼지띠 (category: "CHINESE")

            응답은 반드시 아래 JSON 포맷으로만 응답해줘:
            {
              "fortunes": [
                {"category": "STAR", "targetName": "양자리", "content": "..."},
                {"category": "CHINESE", "targetName": "쥐띠", "content": "..."}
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
                                .content(item.getContent())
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