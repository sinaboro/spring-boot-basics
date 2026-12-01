package com.example.board.post;

/**
 * 글쓰기·글 고치기 화면의 입력 칸과 짝이 되는 DTO (6·7장).
 * 화면의 th:field="*{title}" 이 getTitle / setTitle 로 값을 읽고 넣으므로
 * record 가 아니라 getter·setter 가 있는 보통 클래스로 만든다.
 */
public class PostForm {

    private String title;
    private String content;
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
