package com.example.board.post;

import java.time.LocalDateTime;

/**
 * 화면과 API 로 내보내는 게시글 DTO (6장) - 10장에서 글쓴이를 이름(authorName)과 아이디(authorUsername)로 나눴다.
 * authorUsername 은 "로그인한 사람이 쓴 글인가" 를 화면에서 비교할 때 쓴다.
 */
public record PostResponse(Long id, String title, String content, String authorName, String authorUsername,
                           int viewCount, LocalDateTime createdAt, LocalDateTime updatedAt) {

    public static PostResponse from(Post post) {
        return new PostResponse(post.getId(), post.getTitle(), post.getContent(),
                post.getAuthor().getName(), post.getAuthor().getUsername(),
                post.getViewCount(), post.getCreatedAt(), post.getUpdatedAt());
    }
}
