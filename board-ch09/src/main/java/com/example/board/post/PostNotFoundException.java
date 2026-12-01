package com.example.board.post;

/**
 * 없는 글 번호를 찾을 때 던지는 예외 (6장).
 * RuntimeException 을 물려받으면 메서드마다 throws 를 쓰지 않아도 된다.
 * 8장: GlobalExceptionHandler 가 이 예외를 받아 404 화면(error/404.html)을 보여 준다.
 */
public class PostNotFoundException extends RuntimeException {

    public PostNotFoundException(Long id) {
        super(id + "번 글이 없습니다.");
    }
}
