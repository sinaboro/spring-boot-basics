package com.example.jpalab.ch5;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.example.jpalab.LabTestSupport;
import com.example.jpalab.post.Post;
import com.example.jpalab.post.PostTitle;

/**
 * JPA 교안 5장 - Spring Data JPA 저장소: 쿼리 메서드, 쪽 나누기, @Query, 벌크 연산.
 */
class RepositoryTest extends LabTestSupport {

    @BeforeEach
    void data() {
        sampleData();   // 회원 3명, 글 6개, 댓글 4개 (LabTestSupport 참고)
    }

    private void print(List<Post> posts) {
        posts.forEach(p -> System.out.println("  " + p));
    }

    @Test
    void 쿼리_메서드() {
        step("findByTitleContaining(\"JPA\")");
        print(postRepository.findByTitleContaining("JPA"));

        step("findByAuthor_Username(\"kim\") - 글쓴이의 username 으로");
        print(postRepository.findByAuthor_Username("kim"));

        step("findTop3ByOrderByViewCountDesc() - 조회수 많은 3개");
        List<Post> top3 = postRepository.findTop3ByOrderByViewCountDesc();
        print(top3);
        assertThat(top3).extracting(Post::getViewCount).containsExactly(200, 120, 80);
    }

    @Test
    void 쪽_나누기와_정렬() {
        // 0번 쪽(첫 쪽), 한 쪽에 2개, id 큰 것부터
        PageRequest pageable = PageRequest.of(0, 2, Sort.by("id").descending());
        step("findByTitleContaining(\"\", " + pageable + ")");
        Page<Post> page = postRepository.findByTitleContaining("", pageable);   // "" 는 모든 제목에 들어 있다

        print(page.getContent());
        step("전체 " + page.getTotalElements() + "개, " + page.getTotalPages() + "쪽 중 " + (page.getNumber() + 1)
                + "쪽, 다음 쪽 있나? " + page.hasNext());
        assertThat(page.getTotalPages()).isEqualTo(3);
    }

    @Test
    void Query_로_JPQL_직접_쓰기() {
        step("@Query findByAuthorName(\"홍길동\")");
        print(postRepository.findByAuthorName("홍길동"));

        step("@Query findTitles() - DTO 로 바로 받기");
        List<PostTitle> titles = postRepository.findTitles();
        titles.forEach(t -> System.out.println("  " + t));

        step("nativeQuery findPopularNative(100)");
        print(postRepository.findPopularNative(100));
    }

    @Test
    void 벌크_연산은_영속성_컨텍스트를_건너뛴다() {
        tx.executeWithoutResult(status -> {
            Post post = postRepository.findById(6L).orElseThrow();
            step("벌크 UPDATE 전 6번 글 조회수 = " + post.getViewCount());

            int changed = postRepository.resetAllViewCounts();   // UPDATE posts SET view_count = 0 (DB 에 바로)
            step("바꾼 행 수 = " + changed);

            step("손에 든 객체 post.getViewCount() = " + post.getViewCount() + "  ← 옛 값! (DB 만 바뀌었다)");
            Post again = postRepository.findById(6L).orElseThrow();   // clearAutomatically 로 비웠으니 새로 SELECT
            step("다시 찾은 조회수 = " + again.getViewCount());
            assertThat(again.getViewCount()).isZero();
        });
    }
}
