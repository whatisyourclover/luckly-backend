package com.clover.backend.domain.fortune.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity //선언하는 객체가 자바 db와 하나씩 연결 된다고 설정f
@Getter //객체 내부 요소를 불러올 수 있게 하는 get 메소드 자동 생성
@NoArgsConstructor(access = AccessLevel.PROTECTED) //인자가 없는 생성자 생성
@AllArgsConstructor //모든 필드값을 인자로 받는 생성자 생성
@Builder //가독성이 좋고 안전하게 필드값을 채울수 있도록 해주는 어노테이션
public class Fortune {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    //이 필드값을 db의 primary key로 지정후 값이 들어갈때마다 1씩 증가하며 자동으로 채워지도록 설정

    private String category;
    //어떤 운세인지 지정 -> chinesesign,starsign, problemsolve

    private String targetName;
    //운세의 구체적인 이름

    @Column(columnDefinition = "TEXT")
    private String content;
    //외부에서 받아오는 긴 내용의 운세도 적용할수 있도록 TEXT로 설정하여 생성

    private LocalDate fortuneDate;
    //운세의 날짜
}
