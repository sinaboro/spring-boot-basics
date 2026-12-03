package com.example.thymeleaf.book;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Component;

/**
 * 책을 메모리(List)에 보관하는 저장소. 데이터베이스 대신 쓴다 (서버를 끄면 처음으로 돌아간다).
 * Thymeleaf 연습이 목적이므로 저장 방법은 단순하게 두었다. (DB 는 JPA 교안에서)
 */
@Component   // 빈으로 등록 → 컨트롤러가 생성자로 받아 쓴다
public class BookStore {

    private final List<Book> books = new ArrayList<>();
    private final AtomicLong sequence = new AtomicLong();   // 번호표 1, 2, 3 ... (여러 요청이 동시에 와도 겹치지 않는다)

    public BookStore() {
        // 연습용 책 다섯 권을 미리 넣어 둔다
        add("자바의 정석", "남궁성", 30000, LocalDate.of(2016, 1, 27), Category.IT, List.of("자바", "입문"), false);
        add("스프링 부트 첫걸음", "김스프", 27000, LocalDate.of(2025, 3, 2), Category.IT, List.of("스프링", "웹"), false);
        add("어린 왕자", "생텍쥐페리", 9800, LocalDate.of(1943, 4, 6), Category.NOVEL, List.of("고전"), true);
        add("작은 습관의 힘", "이습관", 15000, LocalDate.of(2024, 11, 20), Category.ESSAY, List.of(), false);
        add("데이터베이스 첫걸음", "박디비", 24000, LocalDate.of(2023, 7, 15), Category.IT, List.of("SQL", "입문"), true);
    }

    private void add(String title, String author, int price, LocalDate date, Category category,
                     List<String> tags, boolean soldOut) {
        books.add(new Book(sequence.incrementAndGet(), title, author, price, date, category, tags, soldOut));
    }

    public List<Book> findAll() {
        return List.copyOf(books);   // 바깥에서 목록을 고치지 못하게 복사본을 준다
    }

    public Optional<Book> findById(Long id) {
        // 번호가 같은 책을 찾는다. 없으면 빈 Optional
        return books.stream().filter(b -> b.id().equals(id)).findFirst();
    }

    public Book save(BookForm form) {
        // 폼 객체(BookForm) → 책(Book)으로 바꿔 저장한다. 펴낸 날은 오늘로
        Book book = new Book(sequence.incrementAndGet(), form.getTitle(), form.getAuthor(), form.getPrice(),
                LocalDate.now(), form.getCategory(), List.copyOf(form.getTags()), form.isSoldOut());
        books.add(book);
        return book;
    }
}
