package com.example.board.post;

/**
 * 없는 글 번호를 찾을 때 던지는 예외 (6장).
 * RuntimeException 을 물려받으면 메서드마다 throws 를 쓰지 않아도 된다.
 * 7장까지는 이 예외가 나면 Spring Boot 의 기본 오류 화면(500)이 나오고, 8장에서 404 화면으로 바꾼다.
 */
public class PostNotFoundException extends RuntimeException {

    public PostNotFoundException(Long id) {
        super(id + "번 글이 없습니다.");
    }
}
