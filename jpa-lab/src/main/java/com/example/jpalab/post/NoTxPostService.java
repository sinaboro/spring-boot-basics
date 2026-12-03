package com.example.jpalab.post;

import org.springframework.stereotype.Service;

import com.example.jpalab.member.Member;
import com.example.jpalab.member.MemberRepository;

/**
 * 비교용: @Transactional 이 없는 서비스 (JPA 교안 4장).
 * save() 하나하나가 저마다 짧은 트랜잭션으로 바로 저장(commit)된다.
 * 그래서 중간에 예외가 나도 앞에서 저장한 글은 남는다 → "반쪽짜리" 데이터.
 */
@Service
public class NoTxPostService {

    private final PostRepository postRepository;
    private final MemberRepository memberRepository;

    public NoTxPostService(PostRepository postRepository, MemberRepository memberRepository) {
        this.postRepository = postRepository;
        this.memberRepository = memberRepository;
    }

    public void writeTwoThenFail(String username) {
        Member author = memberRepository.findByUsername(username).orElseThrow();
        postRepository.save(new Post("첫 번째 글", "저장될까?", author));   // 여기서 바로 commit
        postRepository.save(new Post("두 번째 글", "저장될까?", author));   // 여기서도 바로 commit
        throw new IllegalStateException("두 글을 쓴 뒤 문제가 생겼다!");
    }
}
