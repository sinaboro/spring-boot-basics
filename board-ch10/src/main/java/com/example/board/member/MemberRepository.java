package com.example.board.member;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** 회원 저장소 (10장). 메서드 이름으로 쿼리를 만든다 (5장 쿼리 메서드). */
public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByUsername(String username);   // WHERE username = ?

    boolean existsByUsername(String username);          // 아이디가 이미 있나? (회원 가입 중복 검사)
}
