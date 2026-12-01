package com.example.board.post;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 게시글 저장소 (5장). 인터페이스만 만들면 Spring Data JPA 가 구현 객체를 만들어 준다.
 * JpaRepository<엔티티, 기본 키 타입> 을 물려받기만 해도
 * save, findById, findAll, deleteById, count ... 를 바로 쓸 수 있다.
 */
public interface PostRepository extends JpaRepository<Post, Long> {

    // 메서드 이름으로 쿼리를 만든다 (쿼리 메서드):
    //   findBy + Title + Containing  →  WHERE title LIKE '%keyword%'
    //   Pageable 을 주면 페이지 나누기·정렬까지 해서 Page 로 돌려준다 (7장 목록 화면)
    Page<Post> findByTitleContaining(String keyword, Pageable pageable);

    // 작성자로 찾기 (5장 연습용)  →  WHERE author = ?
    long countByAuthor(String author);
}
