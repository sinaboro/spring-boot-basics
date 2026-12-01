package com.example.hello;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 첫 컨트롤러 (1장).
 * @RestController: 메서드가 돌려준 값을 "그대로" 응답 본문으로 보낸다 (글자, JSON).
 *                  화면(HTML 템플릿)을 돌려주는 @Controller 와 다르다 (4장).
 */
@RestController
public class HelloController {

    // 브라우저에서 http://localhost:8080/hello 를 열면 이 메서드가 실행된다
    @GetMapping("/hello")
    public String hello() {
        return "안녕하세요, Spring Boot!";
    }

    // Map 이나 객체를 돌려주면 Spring 이 JSON 으로 바꿔서 보낸다 (Jackson 라이브러리)
    @GetMapping("/hello/json")
    public Map<String, Object> helloJson() {
        return Map.of(
                "message", "안녕하세요",
                "framework", "Spring Boot",
                "time", LocalDateTime.now().withNano(0).toString());
    }
}
