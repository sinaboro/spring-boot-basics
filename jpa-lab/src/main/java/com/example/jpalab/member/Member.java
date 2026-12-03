package com.example.jpalab.member;

import com.example.jpalab.common.BaseTimeEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/**
 * 회원 엔티티 (JPA 교안 2장). members 테이블과 짝.
 * BaseTimeEntity 를 물려받아 created_at, updated_at 열이 더해진다.
 */
@Entity
@Table(name = "members")
public class Member extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // 번호는 DB 가 매긴다 (PostgreSQL 의 identity 열)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)   // unique = true: 같은 아이디는 두 번 저장할 수 없다 (UNIQUE 제약)
    private String username;

    @Column(nullable = false, length = 30)
    private String name;

    @Enumerated(EnumType.STRING)          // enum 을 글자('USER')로 저장. 안 쓰면 순서 번호(0, 1)로 저장된다 → 위험
    @Column(nullable = false, length = 10)
    private Role role;

    @Transient                            // 테이블의 열이 되지 않는 필드 (잠깐 쓰는 값)
    private boolean justJoined;

    protected Member() {
        // JPA 가 DB 에서 읽은 값으로 객체를 만들 때 쓰는 빈 생성자. 우리 코드에서는 쓰지 않으므로 protected
    }

    public Member(String username, String name, Role role) {
        this.username = username;
        this.name = name;
        this.role = role;
        this.justJoined = true;
    }

    /** 이름 바꾸기 - setter 대신 하는 일이 드러나는 메서드 */
    public void changeName(String name) {
        this.name = name;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getName() { return name; }
    public Role getRole() { return role; }
    public boolean isJustJoined() { return justJoined; }

    @Override
    public String toString() {   // 출력해서 볼 때 편하게
        return "Member(id=" + id + ", username=" + username + ", name=" + name + ")";
    }
}
