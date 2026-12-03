package com.example.thymeleaf.lab;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 7장: 화면 조각(fragment)과 레이아웃.
 */
@Controller
@RequestMapping("/layout")
public class LayoutController {

    /** th:insert 와 th:replace 의 차이 비교 화면 */
    @GetMapping("/compare")
    public String compare() {
        return "layout/compare";
    }

    /** 공통 레이아웃(layout/base.html)을 쓰는 화면 두 개 */
    @GetMapping("/notice")
    public String notice(Model model) {
        model.addAttribute("notices", List.of("12월 신간 입고 안내", "연말 휴무 안내", "회원 등급 제도 변경"));
        return "layout/notice";
    }

    @GetMapping("/about")
    public String about() {
        return "layout/about";
    }
}
