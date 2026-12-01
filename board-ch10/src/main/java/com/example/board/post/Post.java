package com.example.board.post;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import com.example.board.member.Member;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * 게시글 엔티티 (5장) - 10장에서 글쓴이를 글자(String)가 아니라 회원(Member)과의 관계로 바꿨다.
 */
@Entity
@Table(name = "posts")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 4000)
    private String content;

    // 글 여러 개(Many) → 회원 하나(One). posts 테이블에 author_id 열(회원 번호, 외래 키)이 생긴다
    // LAZY: 글을 읽을 때 회원은 실제로 쓸 때 가서야 읽어 온다 (필요 없는 조회를 줄인다)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id")
    private Member author;

    @Column(nullable = false)
    private int viewCount;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected Post() {
    }

    public Post(String title, String content, Member author) {
        this.title = title;
        this.content = content;
        this.author = author;
    }

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        updatedAt = createdAt;
    }

    public void update(String title, String content) {
        this.title = title;
        this.content = content;
        // 고친 시각은 여기서 바꾼다. (@PreUpdate 를 쓰면 조회수만 올라가도 "고친 것" 이 되어 버린다)
        this.updatedAt = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
    }

    public void increaseViewCount() {
        this.viewCount++;
    }

    // 이 글을 쓴 사람인가? (고치기·지우기 권한 검사)
    public boolean isWrittenBy(String username) {
        return author.getUsername().equals(username);
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public Member getAuthor() { return author; }
    public int getViewCount() { return viewCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
