package com.example.thymeleaf.lab;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.thymeleaf.book.BookStore;

/**
 * Thymeleaf 문법 연습 화면들 (1~5장). 장마다 메서드 하나, 템플릿 하나.
 * 메서드가 하는 일은 "Model 에 값 담기 → 템플릿 이름 돌려주기" 두 가지뿐이다.
 */
@Controller
public class LabController {

    private final BookStore bookStore;

    public LabController(BookStore bookStore) {
        this.bookStore = bookStore;
    }

    /** 첫 화면: 연습 화면으로 가는 링크 모음 */
    @GetMapping("/")
    public String index() {
        return "index";                              // Model 에 담을 것이 없으면 Model 매개변수를 안 써도 된다
    }

    /** 1장: 처음 만드는 Thymeleaf 화면 (내추럴 템플릿) */
    @GetMapping("/hello")
    public String hello(Model model) {
        model.addAttribute("name", "김자바");
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("count", bookStore.findAll().size());
        return "hello";                              // templates/hello.html
    }

    /** 2장: 표현식 ${} *{} #{} @{} ~{} */
    @GetMapping("/expr")
    public String expressions(Model model) {
        model.addAttribute("user", new User("hong", "홍길동", 27, null));   // 이메일은 일부러 null
        model.addAttribute("book", bookStore.findAll().get(0));
        model.addAttribute("bookId", 2);
        model.addAttribute("keyword", "스프링 부트");                      // 주소에 넣으면 알아서 %EC%8A%A4... 로 바뀐다
        return "expr";
    }

    /** 3장: 속성 바꾸기 th:text th:utext th:value th:classappend ... */
    @GetMapping("/attr")
    public String attributes(Model model) {
        model.addAttribute("plain", "<b>굵게</b> 쓴 글");
        model.addAttribute("script", "<script>alert('해킹')</script>안녕하세요");   // 사용자가 이런 글을 썼다면?
        model.addAttribute("books", bookStore.findAll());
        model.addAttribute("agree", true);
        model.addAttribute("level", "warning");                            // CSS 클래스 이름으로 쓸 값
        return "attr";
    }

    /** 4장: 반복과 조건 th:each th:if th:switch */
    @GetMapping("/loop")
    public String loops(Model model) {
        model.addAttribute("books", bookStore.findAll());
        model.addAttribute("empty", List.of());                            // 빈 목록
        Map<String, Integer> scores = new LinkedHashMap<>();               // 넣은 순서를 지키는 Map
        scores.put("국어", 90);
        scores.put("영어", 75);
        scores.put("수학", 58);
        model.addAttribute("scores", scores);
        model.addAttribute("role", "ADMIN");
        return "loop";
    }

    /** 5장: 유틸리티 객체 #strings #numbers #temporals #lists ... */
    @GetMapping("/util")
    public String utilities(Model model) {
        model.addAttribute("title", "  Spring Boot 와 Thymeleaf  ");       // 앞뒤 빈칸이 있는 글
        model.addAttribute("longText", "Thymeleaf 는 서버에서 HTML 을 만드는 템플릿 엔진입니다. 글이 길면 줄여서 보여 줍니다.");
        model.addAttribute("price", 1234567);
        model.addAttribute("rate", 0.0825);
        model.addAttribute("now", LocalDateTime.of(2026, 12, 3, 14, 5, 9));   // 화면이 늘 같게 시각을 정해 둔다
        model.addAttribute("books", bookStore.findAll());
        model.addAttribute("tags", List.of("자바", "스프링", "웹"));
        return "util";
    }

    /** 2장에서 쓰는 작은 record */
    public record User(String id, String name, int age, String email) {
    }
}
