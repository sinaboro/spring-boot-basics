package com.example.thymeleaf;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Thymeleaf 실습 프로젝트의 시작점.
 * IntelliJ 에서 main 왼쪽의 ▶ 를 눌러 실행하고 http://localhost:8080 을 연다.
 */
@SpringBootApplication   // 이 패키지(com.example.thymeleaf)와 그 아래의 @Controller·@Component 를 찾아 빈으로 만든다
public class ThymeleafLabApplication {

    public static void main(String[] args) {
        SpringApplication.run(ThymeleafLabApplication.class, args);   // 내장 톰캣을 켜고 8080 번에서 기다린다
    }
}
