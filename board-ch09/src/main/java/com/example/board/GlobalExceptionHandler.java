package com.example.board;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.example.board.post.PostNotFoundException;

/**
 * 모든 화면 컨트롤러의 예외를 한곳에서 처리한다 (8장).
 * @ControllerAdvice: 여러 컨트롤러에 함께 적용되는 "도우미". 컨트롤러마다 try-catch 를 쓰지 않아도 된다.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    // 컨트롤러·서비스 어디에서든 PostNotFoundException 이 던져지면 이 메서드가 받는다
    @ExceptionHandler(PostNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)          // 응답 상태 코드를 404 로
    public String handleNotFound(PostNotFoundException e, Model model) {
        model.addAttribute("message", e.getMessage());   // "999번 글이 없습니다."
        return "error/404";                              // templates/error/404.html
    }
}
