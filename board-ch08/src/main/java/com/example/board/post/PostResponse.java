package com.example.board.post;

import java.time.LocalDateTime;

/**
 * 화면과 API 로 내보내는 게시글 DTO (6장).
 * 엔티티(Post)를 그대로 내보내지 않고, 보여 줄 값만 골라 담는다.
 *   - 엔티티를 고쳐도 화면·API 모양이 따라 바뀌지 않는다
 *   - 화면에서 실수로 엔티티를 고치는 일이 없다
 */
public record PostResponse(Long id, String title, String content, String author, int viewCount,
                           LocalDateTime createdAt, LocalDateTime updatedAt) {

    // 엔티티 → DTO 로 바꾸는 정적 메서드.  PostResponse.from(post)
    public static PostResponse from(Post post) {
        return new PostResponse(post.getId(), post.getTitle(), post.getContent(), post.getAuthor(),
                post.getViewCount(), post.getCreatedAt(), post.getUpdatedAt());
    }
}
