package com.example.board.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 글쓰기·글 고치기 화면의 입력 칸과 짝이 되는 DTO (6·7장) + 입력 검증 규칙 (8장).
 * 필드 위의 검증 어노테이션은 컨트롤러에서 @Valid 를 붙였을 때 검사된다.
 * 규칙을 어기면 message 의 글이 BindingResult 에 담겨 화면의 th:errors 로 보인다.
 */
public class PostForm {

    @NotBlank(message = "제목을 쓰세요.")                     // null, "", "   " 모두 안 된다
    @Size(max = 100, message = "제목은 100자까지 쓸 수 있습니다.")
    private String title;

    @NotBlank(message = "내용을 쓰세요.")
    @Size(max = 4000, message = "내용은 4000자까지 쓸 수 있습니다.")
    private String content;

    @NotBlank(message = "글쓴이를 쓰세요.")
    @Size(max = 30, message = "글쓴이는 30자까지 쓸 수 있습니다.")
    private String author;

    public PostForm() {
    }

    public PostForm(String title, String content, String author) {
        this.title = title;
        this.content = content;
        this.author = author;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
}
