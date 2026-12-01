package com.example.board.api;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.board.post.PostNotFoundException;

/**
 * API 의 오류를 JSON 으로 돌려준다 (9장).
 * 화면용 GlobalExceptionHandler(8장)는 HTML 화면을 돌려주므로, API 에는 따로 둔다.
 *   basePackageClasses: 이 패키지(api)의 컨트롤러에만 적용
 *   @Order: 화면용보다 먼저 검사되게 (둘 다 PostNotFoundException 을 다루므로)
 */
@RestControllerAdvice(basePackageClasses = PostApiController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiExceptionHandler {

    // 없는 글 → 404 {"detail": "999번 글이 없습니다."}
    @ExceptionHandler(PostNotFoundException.class)
    public ResponseEntity<Map<String, Object>> notFound(PostNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("detail", e.getMessage()));
    }

    // 검증 실패 → 400 {"detail": "입력값을 확인하세요.", "errors": {"title": "제목을 쓰세요.", ...}}
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> invalid(MethodArgumentNotValidException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(fe -> errors.putIfAbsent(fe.getField(), fe.getDefaultMessage()));
        return ResponseEntity.badRequest().body(Map.of("detail", "입력값을 확인하세요.", "errors", errors));
    }
}
