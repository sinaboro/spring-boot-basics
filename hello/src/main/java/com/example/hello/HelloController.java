package com.example.hello;   // 이 파일이 들어 있는 폴더(패키지). HelloApplication 과 같은 곳이라 자동으로 찾아진다

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 첫 컨트롤러 (1장).
 * @RestController: 메서드가 돌려준 값을 "그대로" 응답 본문으로 보낸다 (글자, JSON).
 *                  화면(HTML 템플릿)을 돌려주는 @Controller 와 다르다 (4장).
 * 스프링이 시작할 때 이 클래스의 객체를 하나 만들어(빈) 두고, 요청이 오면 알맞은 메서드를 부른다.
 */
@RestController
public class HelloController {

    // 브라우저에서 http://localhost:8080/hello 를 열면 이 메서드가 실행된다
    // @GetMapping("/hello"): "GET 방식으로 /hello 주소가 오면 이 메서드" 라는 표시
    @GetMapping("/hello")
    public String hello() {
        return "안녕하세요, Spring Boot!";   // 이 글자가 그대로 응답 본문이 된다 (Content-Type: text/plain)
    }

    // Map 이나 객체를 돌려주면 Spring 이 JSON 으로 바꿔서 보낸다 (Jackson 라이브러리)
    @GetMapping("/hello/json")
    public Map<String, Object> helloJson() {
        // Map.of(키, 값, 키, 값 ...) → {"message":"안녕하세요", "framework":"Spring Boot", "time":"..."}
        return Map.of(
                "message", "안녕하세요",
                "framework", "Spring Boot",
                "time", LocalDateTime.now().withNano(0).toString());   // 지금 시각. withNano(0): 소수점 아래 초는 버린다
    }
}
