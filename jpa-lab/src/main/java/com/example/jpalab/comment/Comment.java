package com.example.jpalab.comment;

import com.example.jpalab.post.Post;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * 댓글 엔티티 (JPA 교안 6장).
 * comments 테이블에 post_id 외래 키 열이 있다 → 외래 키를 가진 쪽(Comment.post)이 "연관관계의 주인".
 */
@Entity
@Table(name = "comments")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String content;

    @Column(nullable = false, length = 30)
    private String writer;

    @ManyToOne(fetch = FetchType.LAZY)   // 댓글 N : 1 글. 주인이므로 이 필드의 값이 post_id 열에 저장된다
    @JoinColumn(name = "post_id")
    private Post post;

    protected Comment() {
    }

    public Comment(String content, String writer) {
        this.content = content;
        this.writer = writer;
    }

    /** Post.addComment() 가 부른다. 다른 패키지(post)에서 불러야 해서 public 이지만, 직접 부르지 말고 addComment 를 쓴다 */
    public void setPost(Post post) {
        this.post = post;
    }

    public Long getId() { return id; }
    public String getContent() { return content; }
    public String getWriter() { return writer; }
    public Post getPost() { return post; }

    @Override
    public String toString() {
        return "Comment(id=" + id + ", content=" + content + ")";
    }
}
