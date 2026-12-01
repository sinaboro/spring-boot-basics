package com.example.board.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 글쓰기·글 고치기 입력 칸 (7·8장) - 10장에서 글쓴이 칸을 뺐다. 글쓴이는 로그인한 사람이다.
 */
public class PostForm {

    @NotBlank(message = "제목을 쓰세요.")
    @Size(max = 100, message = "제목은 100자까지 쓸 수 있습니다.")
    private String title;

    @NotBlank(message = "내용을 쓰세요.")
    @Size(max = 4000, message = "내용은 4000자까지 쓸 수 있습니다.")
    private String content;

    public PostForm() {
    }

    public PostForm(String title, String content) {
        this.title = title;
        this.content = content;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
