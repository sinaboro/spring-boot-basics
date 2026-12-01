package com.example.board.member;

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
 * 회원 엔티티 (10장). members 테이블과 짝.
 * 비밀번호는 절대 그대로 저장하지 않는다. BCrypt 로 바꾼 값(해시)만 저장한다.
 */
@Entity
@Table(name = "members")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)   // unique: 같은 아이디는 두 번 저장되지 않는다
    private String username;

    @Column(nullable = false, length = 100)                 // BCrypt 해시는 60글자
    private String password;

    @Column(nullable = false, length = 30)
    private String name;                                     // 화면에 보여 줄 이름

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Member() {
    }

    public Member(String username, String encodedPassword, String name) {
        this.username = username;
        this.password = encodedPassword;
        this.name = name;
    }

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
