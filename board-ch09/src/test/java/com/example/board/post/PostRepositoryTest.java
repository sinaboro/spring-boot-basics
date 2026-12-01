package com.example.board.post;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

/**
 * 저장소 테스트 (9장).
 * @DataJpaTest: JPA 에 필요한 것(엔티티, 저장소, 메모리 DB)만 띄운다. 웹·서비스는 띄우지 않아 빠르다.
 *   테스트 메서드마다 끝나면 되돌린다(rollback) → 테스트끼리 데이터가 섞이지 않는다.
 */
@DataJpaTest
class PostRepositoryTest {

    @Autowired   // 테스트 클래스는 스프링이 만들지 않으므로 필드에 @Autowired 로 주입받는다
    PostRepository postRepository;

    @Test
    void 저장하면_번호와_작성시각이_생긴다() {
        // given: 준비
        Post post = new Post("첫 글", "내용", "hong");

        // when: 실행
        Post saved = postRepository.save(post);

        // then: 확인
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getViewCount()).isZero();
    }

    @Test
    void 제목에_검색어가_들어간_글만_찾는다() {
        postRepository.save(new Post("Spring Boot 입문", "내용", "hong"));
        postRepository.save(new Post("JPA 기초", "내용", "kim"));
        postRepository.save(new Post("Spring Data JPA", "내용", "hong"));

        Page<Post> page = postRepository.findByTitleContaining("Spring", PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).extracting(Post::getTitle)
                .containsExactlyInAnyOrder("Spring Boot 입문", "Spring Data JPA");
    }
}
