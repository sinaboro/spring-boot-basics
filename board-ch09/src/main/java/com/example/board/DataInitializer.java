package com.example.board;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.board.post.Post;
import com.example.board.post.PostRepository;

/**
 * 연습용 글 넣기 (7장). 서버가 켜질 때 한 번 실행된다 (CommandLineRunner).
 * 글이 하나도 없을 때만 23개를 넣어서, 목록의 쪽 나누기(10개씩 3쪽)를 바로 볼 수 있게 한다.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final PostRepository postRepository;

    public DataInitializer(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Override
    public void run(String... args) {
        if (postRepository.count() > 0) {
            return;   // 이미 글이 있으면 아무것도 하지 않는다
        }
        // 제목 여덟 가지를 돌려 가며 쓴다
        String[] topics = {"Spring Boot 시작하기", "의존성 주입이란", "JPA 엔티티 만들기", "Thymeleaf 반복문",
                "PostgreSQL 을 Docker 로", "REST API 설계", "입력 검증", "트랜잭션 이야기"};
        for (int i = 1; i <= 23; i++) {
            // % (나머지): 0~7 을 되풀이 → topics[0], topics[1] ... topics[7], topics[0] ...
            String title = topics[(i - 1) % topics.length] + " (" + i + ")";
            String author = i % 3 == 0 ? "kim" : "hong";   // 3, 6, 9 ... 번째 글은 kim, 나머지는 hong
            postRepository.save(new Post(title, i + "번째 연습용 글입니다.\n여러 줄도 그대로 보입니다.", author));
        }
    }
}
