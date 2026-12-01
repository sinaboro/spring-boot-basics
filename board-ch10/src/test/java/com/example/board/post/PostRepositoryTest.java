package com.example.board.post;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import com.example.board.member.Member;
import com.example.board.member.MemberRepository;

/**
 * 저장소 테스트 (9장) - 10장에서 글쓴이(Member)를 먼저 저장하도록 바꿨다.
 * @DataJpaTest 는 JPA 부분만 띄우므로 DataInitializer·Security 는 실행되지 않는다 (DB 가 비어 있다).
 */
@DataJpaTest
class PostRepositoryTest {

    @Autowired
    PostRepository postRepository;

    @Autowired
    MemberRepository memberRepository;

    Member hong;

    @BeforeEach   // 테스트 메서드마다 먼저 실행된다
    void setUp() {
        hong = memberRepository.save(new Member("hong", "암호화된-비밀번호", "홍길동"));
    }

    @Test
    void 저장하면_번호와_작성시각이_생긴다() {
        Post saved = postRepository.save(new Post("첫 글", "내용", hong));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.isWrittenBy("hong")).isTrue();
        assertThat(saved.isWrittenBy("kim")).isFalse();
    }

    @Test
    void 제목에_검색어가_들어간_글만_찾는다() {
        postRepository.save(new Post("Spring Boot 입문", "내용", hong));
        postRepository.save(new Post("JPA 기초", "내용", hong));
        postRepository.save(new Post("Spring Data JPA", "내용", hong));

        Page<Post> page = postRepository.findByTitleContaining("Spring", PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).extracting(Post::getTitle)
                .containsExactlyInAnyOrder("Spring Boot 입문", "Spring Data JPA");
    }
}
