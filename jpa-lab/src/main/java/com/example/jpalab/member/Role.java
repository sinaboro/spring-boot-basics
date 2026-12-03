package com.example.jpalab.member;

/**
 * 회원 등급. 엔티티에서 @Enumerated(EnumType.STRING) 으로 저장한다 (2장).
 * STRING: DB 에 'USER', 'ADMIN' 글자로 저장 → 순서를 바꾸거나 중간에 새 값을 넣어도 안전하다.
 */
public enum Role {
    USER,
    ADMIN
}
