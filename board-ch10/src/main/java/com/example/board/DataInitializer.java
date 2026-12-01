package com.example.board;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.board.member.Member;
import com.example.board.member.MemberRepository;
import com.example.board.post.Post;
import com.example.board.post.PostRepository;

/**
 * 연습용 회원과 글 넣기 (7장) - 10장에서 회원 두 명(hong, kim / 비밀번호 1234)을 먼저 만든다.
 * 회원이 하나도 없을 때만 실행된다.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final MemberRepository memberRepository;
    private final PostRepository postRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(MemberRepository memberRepository, PostRepository postRepository,
                           PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.postRepository = postRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (memberRepository.count() > 0) {
            return;
        }
        Member hong = memberRepository.save(new Member("hong", passwordEncoder.encode("1234"), "홍길동"));
        Member kim = memberRepository.save(new Member("kim", passwordEncoder.encode("1234"), "김철수"));

        String[] topics = {"Spring Boot 시작하기", "의존성 주입이란", "JPA 엔티티 만들기", "Thymeleaf 반복문",
                "PostgreSQL 을 Docker 로", "REST API 설계", "입력 검증", "트랜잭션 이야기"};
        for (int i = 1; i <= 23; i++) {
            String title = topics[(i - 1) % topics.length] + " (" + i + ")";
            Member author = i % 3 == 0 ? kim : hong;
            postRepository.save(new Post(title, i + "번째 연습용 글입니다.\n여러 줄도 그대로 보입니다.", author));
        }
    }
}
