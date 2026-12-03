package com.example.jpalab.ch7;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.jpalab.LabTestSupport;
import com.example.jpalab.post.Post;

/**
 * JPA 교안 7장 - 해결 3: default_batch_fetch_size.
 * 이 테스트만 설정 하나를 더해서 켠다. (application.yml 에 넣으면 프로젝트 전체에 적용된다)
 */
@SpringBootTest(properties = "spring.jpa.properties.hibernate.default_batch_fetch_size=100")
class BatchSizeTest extends LabTestSupport {

    @BeforeEach
    void data() {
        sampleData();
    }

    @Test
    void 배치_크기를_정하면_IN_으로_모아서_읽는다() {
        tx.executeWithoutResult(status -> {
            step("글 목록 SELECT");
            List<Post> posts = postRepository.findAll();
            step("글마다 글쓴이 이름과 댓글 수");
            for (Post p : posts) {
                System.out.println("  " + p.getTitle() + " / " + p.getAuthor().getName()
                        + " / 댓글 " + p.getComments().size());
            }
        });
    }
}
