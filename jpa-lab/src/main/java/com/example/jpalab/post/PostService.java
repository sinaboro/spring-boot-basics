package com.example.jpalab.post;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.jpalab.member.Member;
import com.example.jpalab.member.MemberRepository;

/**
 * 글 서비스 (JPA 교안 4장 - 트랜잭션).
 *
 * @Transactional(readOnly = true) 를 클래스에 붙여 "기본은 읽기 전용" 으로 두고,
 * 데이터를 바꾸는 메서드에만 @Transactional 을 다시 붙인다. (메서드에 붙인 것이 이긴다)
 */
@Service
@Transactional(readOnly = true)
public class PostService {

    private final PostRepository postRepository;
    private final MemberRepository memberRepository;

    public PostService(PostRepository postRepository, MemberRepository memberRepository) {
        this.postRepository = postRepository;
        this.memberRepository = memberRepository;
    }

    /** 글쓰기: 회원을 찾고 → 글을 만들어 저장. 하나라도 실패하면 모두 없던 일로 */
    @Transactional
    public Long write(String username, String title, String content) {
        Member author = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("없는 회원: " + username));
        return postRepository.save(new Post(title, content, author)).getId();
    }

    /**
     * 글 두 개를 쓰다가 마지막에 예외가 난다.
     * 트랜잭션 안이므로 앞에서 저장한 두 글도 모두 되돌려진다(rollback).
     */
    @Transactional
    public void writeTwoThenFail(String username) {
        write(username, "첫 번째 글", "저장될까?");
        write(username, "두 번째 글", "저장될까?");
        throw new IllegalStateException("두 글을 쓴 뒤 문제가 생겼다!");   // RuntimeException → rollback
    }

    /** 글 고치기: save() 를 부르지 않는다. 트랜잭션이 끝날 때 바뀐 것을 찾아 UPDATE (변경 감지) */
    @Transactional
    public void edit(Long id, String title, String content) {
        Post post = postRepository.findById(id).orElseThrow();
        post.update(title, content);
    }

    /** 읽기 전용 트랜잭션 안에서 값을 바꾸면? → flush 를 하지 않으므로 UPDATE 가 나가지 않는다 */
    public void editInReadOnly(Long id, String title) {
        Post post = postRepository.findById(id).orElseThrow();
        post.update(title, post.getContent());
    }
}
