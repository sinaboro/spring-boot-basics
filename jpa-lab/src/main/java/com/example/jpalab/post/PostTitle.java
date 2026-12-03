package com.example.jpalab.post;

/**
 * 글 목록에 필요한 값만 담는 DTO (5장 - JPQL 로 DTO 바로 받기).
 * 엔티티 전체가 아니라 필요한 열만 SELECT 한다.
 */
public record PostTitle(Long id, String title, String authorName) {
}
