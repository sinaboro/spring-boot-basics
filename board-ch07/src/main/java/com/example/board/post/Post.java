package com.example.board.post;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * 게시글 엔티티 (5장). 이 클래스 하나가 DB 의 posts 테이블 하나와 짝이 된다.
 * 객체 하나 = 테이블의 행(row) 하나, 필드 하나 = 열(column) 하나.
 */
@Entity                      // JPA 가 관리하는 클래스라는 표시
@Table(name = "posts")       // 짝이 되는 테이블 이름 (안 쓰면 클래스 이름 post)
public class Post {

    @Id                                                   // 기본 키 (행을 구별하는 번호)
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // 번호는 DB 가 1, 2, 3 ... 으로 매긴다
    private Long id;

    @Column(nullable = false, length = 100)   // NOT NULL, varchar(100)
    private String title;

    @Column(nullable = false, length = 4000)
    private String content;

    @Column(nullable = false, length = 30)
    private String author;

    @Column(nullable = false)
    private int viewCount;                     // 자바 이름 viewCount → 열 이름 view_count (자동 변환)

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected Post() {
        // JPA 가 DB 에서 읽어 온 값으로 객체를 만들 때 쓰는 빈 생성자. 우리는 쓰지 않으므로 protected
    }

    public Post(String title, String content, String author) {
        this.title = title;
        this.content = content;
        this.author = author;
    }

    @PrePersist   // 처음 저장(INSERT)하기 직전에 JPA 가 불러 준다
    void onCreate() {
        // PostgreSQL 은 마이크로초(6자리)까지 저장하므로 미리 잘라 둔다 (저장 전후 값이 같게)
        createdAt = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        updatedAt = createdAt;
    }

    // setter 대신 "무엇을 하는지" 이름이 드러나는 메서드로만 바꾼다
    public void update(String title, String content) {
        this.title = title;
        this.content = content;
        // 고친 시각은 여기서 바꾼다. (@PreUpdate 를 쓰면 조회수만 올라가도 "고친 것" 이 되어 버린다)
        this.updatedAt = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
    }

    public void increaseViewCount() {
        this.viewCount++;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getAuthor() { return author; }
    public int getViewCount() { return viewCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
