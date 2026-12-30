package com.clover.backend.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration // 스프링 부트에게 "이 클래스는 설정 파일이야!"라고 알려줌
public class AppConfig {

    @Bean // 스프링이 RestTemplate 객체를 생성해서 관리하도록 등록
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}