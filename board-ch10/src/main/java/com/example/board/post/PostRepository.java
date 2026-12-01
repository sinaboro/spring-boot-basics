package com.example.board.post;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 게시글 저장소 (5장) - 10장에서 글쓴이(회원)를 함께 읽어 오게 바꿨다.
 */
public interface PostRepository extends JpaRepository<Post, Long> {

    // @EntityGraph: 글을 읽을 때 author(회원)도 JOIN 으로 "한 번에" 읽어 온다.
    // 없으면 목록 10개를 그릴 때 회원을 10번 따로 읽는다 (N+1 문제)
    @EntityGraph(attributePaths = "author")
    Page<Post> findByTitleContaining(String keyword, Pageable pageable);
}
