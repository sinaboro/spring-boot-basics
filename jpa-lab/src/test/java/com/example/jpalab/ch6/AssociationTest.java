package com.example.jpalab.ch6;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.jpalab.LabTestSupport;
import com.example.jpalab.comment.Comment;
import com.example.jpalab.member.Member;
import com.example.jpalab.post.Post;

/**
 * JPA 교안 6장 - 연관관계: @ManyToOne, @OneToMany(mappedBy), cascade, orphanRemoval.
 */
class AssociationTest extends LabTestSupport {

    @BeforeEach
    void data() {
        sampleData();
    }

    @Test
    void 다대일_글을_저장하면_author_id_가_들어간다() {
        tx.executeWithoutResult(status -> {
            Member kim = memberRepository.findByUsername("kim").orElseThrow();
            step("글쓴이가 kim 인 새 글 저장");
            postRepository.save(new Post("새 글", "내용", kim));   // INSERT ... author_id = 2
        });
        jdbc.queryForList("SELECT id, title, author_id FROM jpa_lab.posts WHERE id = 7")
                .forEach(row -> System.out.println("  " + row));
    }

    @Test
    void cascade_글을_저장하면_댓글도_함께_저장된다() {
        tx.executeWithoutResult(status -> {
            Member hong = memberRepository.findByUsername("hong").orElseThrow();
            Post post = new Post("댓글 달린 새 글", "내용", hong);
            post.addComment(new Comment("첫 댓글", "kim"));      // 편의 메서드: 양쪽을 함께 잇는다
            post.addComment(new Comment("두 번째 댓글", "admin"));
            step("postRepository.save(post) 한 번만 부른다");
            postRepository.save(post);                           // cascade = ALL → 댓글도 persist
        });
        jdbc.queryForList("SELECT id, content, post_id FROM jpa_lab.comments WHERE post_id = 7")
                .forEach(row -> System.out.println("  " + row));
        assertThat(commentRepository.findByPostId(7L)).hasSize(2);
    }

    @Test
    void 주인이_아닌_쪽에만_넣으면_외래_키가_비어_있다() {
        tx.executeWithoutResult(status -> {
            Post post = postRepository.findById(3L).orElseThrow();
            step("post.getComments().add(...) 만 한다 - comment.setPost() 를 빠뜨렸다");
            post.getComments().add(new Comment("주인을 잊은 댓글", "kim"));
        });
        step("DB 를 직접 보면?");
        jdbc.queryForList("SELECT id, content, post_id FROM jpa_lab.comments WHERE content = '주인을 잊은 댓글'")
                .forEach(row -> System.out.println("  " + row));
        // 댓글은 저장되었지만(cascade) post_id 가 null → 어느 글의 댓글인지 모른다!
        Integer postId = jdbc.queryForObject(
                "SELECT post_id FROM jpa_lab.comments WHERE content = '주인을 잊은 댓글'", Integer.class);
        assertThat(postId).isNull();
    }

    @Test
    void 고아_객체_목록에서_빼면_DELETE() {
        tx.executeWithoutResult(status -> {
            Post post = postRepository.findById(1L).orElseThrow();
            step("1번 글의 댓글 수 = " + post.getComments().size());
            Comment first = post.getComments().get(0);
            step("removeComment(" + first + ")");
            post.removeComment(first);                           // orphanRemoval = true → commit 때 DELETE
        });
        step("남은 댓글 수 = " + commentRepository.findByPostId(1L).size());
    }

    @Test
    void 글을_지우면_댓글도_함께_지워진다() {
        tx.executeWithoutResult(status -> {
            Post post = postRepository.findById(1L).orElseThrow();
            step("postRepository.delete(1번 글)");
            postRepository.delete(post);                         // cascade = ALL → 댓글 먼저 DELETE, 그다음 글
        });
        step("전체 댓글 수 = " + commentRepository.count());
    }
}
