package com.example.jpalab.member;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 회원 저장소. 인터페이스만 만들면 Spring Data JPA 가 구현 객체를 만들어 빈으로 등록한다 (5장).
 */
public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByUsername(String username);   // WHERE username = ?  (없을 수 있으니 Optional)

    List<Member> findByRole(Role role);                 // WHERE role = ?

    boolean existsByUsername(String username);          // 있으면 true (아이디 중복 검사에 쓴다)
}
