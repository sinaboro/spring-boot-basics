package com.example.thymeleaf.book;

import java.time.LocalDate;
import java.util.List;

/**
 * 책 한 권 (record: 값을 담기만 하는 짧은 클래스).
 * record 는 필드마다 같은 이름의 메서드 title(), price() ... 를 만들어 준다.
 * 템플릿에서 ${book.title} 이라고 쓰면 Thymeleaf 가 book.title() 을 불러 값을 꺼낸다.
 */
public record Book(
        Long id,
        String title,
        String author,
        int price,
        LocalDate publishedAt,   // 펴낸 날 (날짜만. #temporals 로 모양을 바꾼다 - 5장)
        Category category,
        List<String> tags,       // 꼬리표 여러 개 (th:each 로 되풀이 - 4장)
        boolean soldOut          // 다 팔렸나? (th:if 로 표시 - 4장)
) {
}
