package com.example.hello;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 프로그램의 시작점 (1장).
 * @SpringBootApplication 하나가 세 가지를 켠다.
 *   1) 이 패키지(com.example.hello)와 그 아래 패키지에서 @Component·@Controller 등을 찾아 객체(빈)로 만든다
 *   2) 넣어 둔 라이브러리(web, thymeleaf ...)에 맞는 설정을 자동으로 한다 (내장 톰캣 서버 등)
 *   3) 이 클래스도 설정 클래스로 쓴다
 */
@SpringBootApplication
public class HelloApplication {

    // Java 프로그램의 시작 메서드. IntelliJ 에서 왼쪽의 ▶ 를 누르면 여기서부터 실행된다
    public static void main(String[] args) {
        SpringApplication.run(HelloApplication.class, args); // 내장 서버를 켜고 요청을 기다린다
    }
}
