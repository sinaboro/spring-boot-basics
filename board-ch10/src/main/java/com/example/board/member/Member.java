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

    @Id                                                   // 기본 키
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // 번호는 DB 가 1, 2, 3 ... 으로 매긴다
    private Long id;

    @Column(nullable = false, unique = true, length = 20)   // unique: 같은 아이디는 두 번 저장되지 않는다
    private String username;

    @Column(nullable = false, length = 100)                 // BCrypt 해시는 60글자
    private String password;

    @Column(nullable = false, length = 30)
    private String name;                                     // 화면에 보여 줄 이름

    @Column(nullable = false, updatable = false)   // 가입한 시각. updatable = false: 한 번 저장한 뒤 바꾸지 않는다
    private LocalDateTime createdAt;

    protected Member() {
        // JPA 가 DB 에서 읽은 값으로 객체를 만들 때 쓰는 빈 생성자 (우리 코드에서는 쓰지 않는다)
    }

    // 매개변수 이름을 encodedPassword 로 지어 "암호화한 값을 넣어야 한다" 는 것을 드러냈다 (MemberService.signup)
    public Member(String username, String encodedPassword, String name) {
        this.username = username;
        this.password = encodedPassword;
        this.name = name;
    }

    @PrePersist   // 처음 저장(INSERT)하기 직전에 JPA 가 불러 준다
    void onCreate() {
        // PostgreSQL 은 마이크로초(6자리)까지 저장하므로 미리 잘라 둔다
        createdAt = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
    }

    // getter 만 있고 setter 는 없다. 비밀번호를 아무 데서나 바꾸지 못하게 한다

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
