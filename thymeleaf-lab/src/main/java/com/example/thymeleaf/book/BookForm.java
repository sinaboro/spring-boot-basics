package com.example.thymeleaf.book;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 책 등록 폼에 들어온 값을 담는 객체 (6장 - 폼 객체, form backing object).
 *
 * th:object="${bookForm}" + th:field="*{title}" 은
 *   - 화면을 그릴 때: getTitle() 로 값을 꺼내 입력 칸에 채우고
 *   - 폼을 보낼 때:   setTitle(...) 로 입력 값을 넣는다.
 * 그래서 record 가 아니라 getter·setter 가 있는 보통 클래스로 만든다.
 */
public class BookForm {

    @NotBlank(message = "제목을 입력하세요")              // null·빈 글·빈칸만 있는 글이면 오류
    @Size(max = 30, message = "제목은 30자까지 쓸 수 있습니다")
    private String title;

    @NotBlank(message = "지은이를 입력하세요")
    private String author;

    @NotNull(message = "가격을 입력하세요")               // int 가 아니라 Integer: 비워 두면 null 이 들어와야 검사할 수 있다
    @Min(value = 0, message = "가격은 0원 이상이어야 합니다")
    private Integer price;

    @NotNull(message = "분류를 고르세요")
    private Category category;                            // 선택 상자에서 고른 값 "IT" → Category.IT 로 바뀌어 들어온다

    private List<String> tags = new ArrayList<>();        // 체크 상자 여러 개 → 고른 것들만 목록으로

    private String format = "종이책";                     // 라디오 단추. 처음 화면에서 "종이책" 이 골라져 있다

    private boolean soldOut;                              // 체크 상자 하나 → true / false

    // ---- getter / setter (th:field 가 이 메서드들로 값을 읽고 쓴다) ----
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public Integer getPrice() { return price; }
    public void setPrice(Integer price) { this.price = price; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }
    public boolean isSoldOut() { return soldOut; }             // boolean 은 get 대신 is 로 시작한다
    public void setSoldOut(boolean soldOut) { this.soldOut = soldOut; }
}
