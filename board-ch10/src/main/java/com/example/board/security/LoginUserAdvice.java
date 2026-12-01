package com.example.board.security;

import java.security.Principal;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * 모든 화면에 "지금 로그인한 아이디" 를 넣어 준다 (10장).
 * @ModelAttribute 메서드는 컨트롤러 메서드보다 먼저 실행되고, 돌려준 값이 모델에 들어간다.
 * 템플릿에서 ${loginName} 으로 꺼내 쓴다 (로그인하지 않았으면 null).
 */
@ControllerAdvice
public class LoginUserAdvice {

    @ModelAttribute("loginName")
    public String loginName(Principal principal) {   // Principal: Spring Security 가 넣어 주는 "로그인한 사람"
        return principal == null ? null : principal.getName();
    }
}
