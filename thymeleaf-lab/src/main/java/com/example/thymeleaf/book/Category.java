package com.example.thymeleaf.book;

/**
 * 책 분류 (열거형 enum). 폼의 선택 상자(select)에 쓴다 (6장).
 * 이름(NOVEL)은 프로그램이 쓰고, label("소설")은 화면에 보여 준다.
 */
public enum Category {
    NOVEL("소설"),
    IT("IT·컴퓨터"),
    ESSAY("에세이");

    private final String label;   // 화면에 보일 한글 이름

    Category(String label) {
        this.label = label;
    }

    public String getLabel() {    // 템플릿에서 ${category.label} 로 부른다 (getLabel() 이 불린다)
        return label;
    }
}
