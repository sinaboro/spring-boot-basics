package com.example.jpalab.comment;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 댓글 저장소 (6장).
 */
public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByPostId(Long postId);   // 연관 엔티티의 속성: post.id → WHERE post_id = ?
}
