package com.example.jpalab;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import com.example.jpalab.comment.CommentRepository;
import com.example.jpalab.member.MemberRepository;
import com.example.jpalab.post.PostRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * 실습 테스트들이 함께 쓰는 부모 클래스.
 *
 * - @SpringBootTest : 스프링을 통째로 켜고 진짜 PostgreSQL(jpa_lab 스키마)에 접속한다.
 * - 테스트마다 테이블을 비우고 번호를 1 부터 다시 시작한다 → 출력이 늘 같다.
 * - 트랜잭션은 TransactionTemplate 으로 "여기서 시작, 여기서 끝" 을 눈에 보이게 연다.
 *   tx.executeWithoutResult(status -> { ... })  →  { 가 시작(begin), } 가 끝(commit)
 */
@SpringBootTest
@ActiveProfiles("test")   // JpaLabApplication 의 CommandLineRunner(@Profile("!test"))를 끈다
public abstract class LabTestSupport {

    @PersistenceContext
    protected EntityManager em;              // JPA 의 핵심 객체. 지금 트랜잭션의 영속성 컨텍스트로 이어진다 (3장)

    @Autowired
    protected TransactionTemplate tx;        // 코드로 트랜잭션을 여닫는 도구

    @Autowired
    protected JdbcTemplate jdbc;             // JPA 를 거치지 않고 SQL 을 바로 실행 (DB 에 정말 있는지 확인용)

    @Autowired
    protected MemberRepository memberRepository;

    @Autowired
    protected PostRepository postRepository;

    @Autowired
    protected CommentRepository commentRepository;

    @BeforeEach
    void clean(TestInfo info) {
        // 세 테이블을 비우고 번호(identity)를 1 부터 다시. JDBC 로 실행하므로 콘솔에 Hibernate SQL 이 찍히지 않는다
        jdbc.execute("TRUNCATE jpa_lab.comments, jpa_lab.posts, jpa_lab.members RESTART IDENTITY");
        System.out.println("\n========== 시작: " + info.getDisplayName() + " ==========");
    }

    @AfterEach
    void end() {
        System.out.println("========== 끝 ==========\n");
    }

    /**
     * 연습 데이터: 회원 3명, 글 6개, 댓글 4개.
     * JPA 가 아니라 JDBC(SQL)로 넣으므로 콘솔에 INSERT 가 찍히지 않는다 → 실습 출력이 깔끔하다.
     *
     *   글 1 Spring Boot 시작하기 (hong, 조회 50, 댓글 2)   글 4 JPA 연관관계 (kim, 80, 댓글 1)
     *   글 2 JPA 엔티티 만들기   (hong, 120, 댓글 1)        글 5 트랜잭션 이야기 (admin, 10)
     *   글 3 Thymeleaf 반복문    (kim, 30)                  글 6 N+1 문제 잡기 (hong, 200)
     */
    protected void sampleData() {
        jdbc.update("""
                INSERT INTO jpa_lab.members (username, name, role, created_at, updated_at) VALUES
                 ('hong', '홍길동', 'USER', now(), now()),
                 ('kim', '김철수', 'USER', now(), now()),
                 ('admin', '관리자', 'ADMIN', now(), now())""");
        jdbc.update("""
                INSERT INTO jpa_lab.posts (title, content, view_count, author_id, created_at, updated_at) VALUES
                 ('Spring Boot 시작하기', '내용1', 50, 1, now(), now()),
                 ('JPA 엔티티 만들기', '내용2', 120, 1, now(), now()),
                 ('Thymeleaf 반복문', '내용3', 30, 2, now(), now()),
                 ('JPA 연관관계', '내용4', 80, 2, now(), now()),
                 ('트랜잭션 이야기', '내용5', 10, 3, now(), now()),
                 ('N+1 문제 잡기', '내용6', 200, 1, now(), now())""");
        jdbc.update("""
                INSERT INTO jpa_lab.comments (content, writer, post_id) VALUES
                 ('잘 봤습니다', 'kim', 1), ('저도 따라 해 볼게요', 'admin', 1),
                 ('엔티티 설명이 좋아요', 'kim', 2), ('mappedBy 가 헷갈려요', 'hong', 4)""");
    }

    /** 콘솔에 단계 표시를 찍는다. SQL 이 어느 단계에서 나갔는지 알 수 있다 */
    protected void step(String message) {
        System.out.println("▶ " + message);
    }
}
