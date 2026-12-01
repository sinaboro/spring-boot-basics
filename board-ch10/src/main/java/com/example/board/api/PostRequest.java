package com.example.board.api;

import com.example.board.post.PostForm;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * API 로 글을 등록·수정할 때 받는 JSON (9장) - 10장에서 author 를 뺐다. 글쓴이는 인증한 사람이다.
 * {"title":"제목","content":"내용"}
 */
public record PostRequest(
        @NotBlank(message = "제목을 쓰세요.") @Size(max = 100, message = "제목은 100자까지 쓸 수 있습니다.") String title,
        @NotBlank(message = "내용을 쓰세요.") @Size(max = 4000, message = "내용은 4000자까지 쓸 수 있습니다.") String content) {

    public PostForm toForm() {
        return new PostForm(title, content);
    }
}
