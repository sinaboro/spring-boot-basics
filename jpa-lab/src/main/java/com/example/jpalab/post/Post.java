package com.example.jpalab.post;

import java.util.ArrayList;
import java.util.List;

import com.example.jpalab.comment.Comment;
import com.example.jpalab.common.BaseTimeEntity;
import com.example.jpalab.member.Member;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/**
 * 게시글 엔티티 (JPA 교안 2·6장).
 *
 *   글 N : 1 회원   → @ManyToOne  author   (posts 테이블에 author_id 외래 키 열이 생긴다)
 *   글 1 : N 댓글   → @OneToMany  comments (열이 생기지 않는다. comments.post_id 를 거꾸로 따라간다)
 */
@Entity
@Table(name = "posts")
public class Post extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 4000)
    private String content;

    @Column(nullable = false)
    private int viewCount;

    /**
     * 글쓴이. 여러 글(Many)이 한 회원(One)을 가리킨다.
     * fetch = LAZY : 글을 읽을 때 회원은 바로 읽지 않고, author.getName() 처럼 실제로 쓸 때 읽는다 (7장)
     * optional = false : 글쓴이 없는 글은 없다 (author_id NOT NULL)
     * @JoinColumn(name = "author_id") : 외래 키 열 이름
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id")
    private Member author;

    /**
     * 댓글 목록. mappedBy = "post" : "외래 키는 Comment.post 쪽이 관리한다(주인)" 는 뜻. 이 목록은 읽기용 거울이다.
     * cascade = ALL       : 글을 저장·삭제하면 목록 안의 댓글도 함께 저장·삭제한다
     * orphanRemoval = true : 목록에서 빠진 댓글(고아)은 DB 에서도 지운다
     */
    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")   // 읽어 올 때 댓글 번호 순서로
    private List<Comment> comments = new ArrayList<>();

    protected Post() {
    }

    public Post(String title, String content, Member author) {
        this.title = title;
        this.content = content;
        this.author = author;
    }

    /**
     * 연관관계 편의 메서드: 양쪽을 한 번에 이어 준다.
     *   comments.add(comment) - 자바 객체 쪽(거울)
     *   comment.setPost(this) - 주인 쪽 → 이것이 있어야 post_id 가 저장된다
     */
    public void addComment(Comment comment) {
        comments.add(comment);
        comment.setPost(this);
    }

    public void removeComment(Comment comment) {
        comments.remove(comment);   // orphanRemoval 이므로 트랜잭션이 끝날 때 DELETE
        comment.setPost(null);
    }

    public void update(String title, String content) {
        this.title = title;
        this.content = content;
    }

    public void increaseViewCount() {
        this.viewCount++;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public int getViewCount() { return viewCount; }
    public Member getAuthor() { return author; }
    public List<Comment> getComments() { return comments; }

    @Override
    public String toString() {   // author·comments 는 넣지 않는다 (지연 로딩을 건드리지 않게)
        return "Post(id=" + id + ", title=" + title + ", viewCount=" + viewCount + ")";
    }
}
