package com.example.board.api;

import com.example.board.post.PostForm;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * API 로 글을 등록·수정할 때 받는 JSON (9장).
 * {"title":"제목","content":"내용","author":"hong"}  →  @RequestBody 가 이 record 로 바꿔 준다.
 * 검증 규칙은 화면용 PostForm 과 같다. JSON 은 th:field 를 쓰지 않으므로 record 로 충분하다.
 */
public record PostRequest(
        @NotBlank(message = "제목을 쓰세요.") @Size(max = 100, message = "제목은 100자까지 쓸 수 있습니다.") String title,
        @NotBlank(message = "내용을 쓰세요.") @Size(max = 4000, message = "내용은 4000자까지 쓸 수 있습니다.") String content,
        @NotBlank(message = "글쓴이를 쓰세요.") @Size(max = 30, message = "글쓴이는 30자까지 쓸 수 있습니다.") String author) {

    // 서비스는 PostForm 을 받으므로 바꿔서 넘긴다 (서비스 코드를 그대로 다시 쓴다)
    public PostForm toForm() {
        return new PostForm(title, content, author);
    }
}
