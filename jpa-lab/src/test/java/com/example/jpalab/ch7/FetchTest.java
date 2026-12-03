package com.example.jpalab.ch7;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.jpalab.LabTestSupport;
import com.example.jpalab.post.Post;

/**
 * JPA 교안 7장 - 지연 로딩, 프록시, N+1 문제와 해결.
 */
class FetchTest extends LabTestSupport {

    @BeforeEach
    void data() {
        sampleData();
    }

    @Test
    void 지연_로딩_글쓴이는_쓸_때_읽는다() {
        tx.executeWithoutResult(status -> {
            step("글 하나 찾기");
            Post post = postRepository.findById(1L).orElseThrow();   // posts 만 SELECT
            step("post.getAuthor() 의 클래스 = " + post.getAuthor().getClass().getSimpleName());   // 가짜(프록시) 객체
            step("post.getAuthor().getName() 호출");
            String name = post.getAuthor().getName();                // 이때 members SELECT
            step("이름 = " + name);
        });
    }

    @Test
    void 트랜잭션_밖에서_지연_로딩하면_예외() {
        step("트랜잭션 없이 글 찾기 (findById 자체의 짧은 트랜잭션은 이미 끝났다)");
        Post post = postRepository.findById(1L).orElseThrow();
        step("post.getAuthor().getName() 호출");
        LazyInitializationException e = assertThrows(LazyInitializationException.class,
                () -> post.getAuthor().getName());
        step("예외: " + e.getClass().getSimpleName() + " - " + e.getMessage());
    }

    @Test
    void N_플러스_1_문제() {
        tx.executeWithoutResult(status -> {
            step("글 목록 SELECT (1번)");
            List<Post> posts = postRepository.findAll();
            step("글마다 글쓴이 이름과 댓글 수를 찍는다");
            for (Post p : posts) {
                // 글쓴이: 처음 보는 회원일 때만 SELECT (같은 회원은 1차 캐시)
                // 댓글 목록: 글마다 SELECT → 글이 100개면 100번!
                System.out.println("  " + p.getTitle() + " / " + p.getAuthor().getName()
                        + " / 댓글 " + p.getComments().size());
            }
        });
    }

    @Test
    void 해결1_fetch_join() {
        tx.executeWithoutResult(status -> {
            step("findAllWithAuthor() - join fetch");
            List<Post> posts = postRepository.findAllWithAuthor();
            step("글쓴이 이름 찍기 - SQL 이 더 나가지 않는다");
            posts.forEach(p -> System.out.println("  " + p.getTitle() + " / " + p.getAuthor().getName()));
        });
    }

    @Test
    void 해결2_EntityGraph() {
        tx.executeWithoutResult(status -> {
            step("findAllWithAuthorGraph() - @EntityGraph(attributePaths = \"author\")");
            List<Post> posts = postRepository.findAllWithAuthorGraph();
            posts.forEach(p -> System.out.println("  " + p.getTitle() + " / " + p.getAuthor().getName()));
        });
    }

    @Test
    void 글_하나와_댓글을_한_번에() {
        tx.executeWithoutResult(status -> {
            step("findWithComments(1) - left join fetch p.comments");
            Post post = postRepository.findWithComments(1L).orElseThrow();
            post.getComments().forEach(c -> System.out.println("  " + c));
            assertThat(post.getComments()).hasSize(2);
        });
    }
}
