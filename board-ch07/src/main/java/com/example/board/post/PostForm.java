package com.example.board.post;

/**
 * 글쓰기·글 고치기 화면의 입력 칸과 짝이 되는 DTO (6·7장).
 * 화면의 th:field="*{title}" 이 getTitle / setTitle 로 값을 읽고 넣으므로
 * record 가 아니라 getter·setter 가 있는 보통 클래스로 만든다.
 */
public class PostForm {

    private String title;     // 입력 칸 name="title" 의 값이 들어온다
    private String content;   // <textarea name="content">
    private String author;    // 글쓴이 (10장에서 로그인한 회원으로 바뀐다)

    // 빈 생성자: 글쓰기 화면을 처음 열 때 빈 폼을 만들고, 폼을 보낼 때 Spring 이 이것으로 만든 뒤 setter 로 값을 넣는다
    public PostForm() {
    }

    // 고치기 화면: 이미 쓴 글의 값을 채운 폼을 만들 때 (PostService.getForm)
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
