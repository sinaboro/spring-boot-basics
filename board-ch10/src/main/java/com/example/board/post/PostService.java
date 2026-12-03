package com.example.board.post;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.board.member.Member;
import com.example.board.member.MemberRepository;

/**
 * 게시글 업무 로직 (6장) - 10장에서 "누가" 하는지(username)를 받아 권한을 검사한다.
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

    // 목록: 검색어가 없으면 "" 로 찾아 모든 글. 글마다 DTO 로 바꿀 때(PostResponse.from) 글쓴이 이름을 꺼낸다
    //       → 트랜잭션 안이라 LAZY 인 글쓴이를 읽어 올 수 있다
    public Page<PostResponse> list(String keyword, Pageable pageable) {
        String word = keyword == null ? "" : keyword.trim();
        return postRepository.findByTitleContaining(word, pageable).map(PostResponse::from);
    }

    // 조회수를 올리지 않고 가져오기 (9장: API 가 등록·수정 결과를 돌려줄 때)
    public PostResponse get(Long id) {
        return PostResponse.from(findPost(id));
    }

    // 글 읽기 화면: 조회수를 1 올린다 → 값을 바꾸므로 readOnly 가 아닌 @Transactional
    @Transactional
    public PostResponse read(Long id) {
        Post post = findPost(id);
        post.increaseViewCount();     // save 없이 변경 감지로 UPDATE
        return PostResponse.from(post);
    }

    // 고치기 화면: 글쓴이만 열 수 있다
    public PostForm getForm(Long id, String username) {
        Post post = findOwnPost(id, username);
        return new PostForm(post.getTitle(), post.getContent());
    }

    // 글쓰기: username 은 컨트롤러가 로그인 정보(Principal)에서 꺼내 넘겨준다. 화면 입력으로 받지 않는다
    @Transactional
    public Long create(PostForm form, String username) {
        // 로그인한 아이디로 회원 엔티티를 찾는다 (글에 회원 객체를 이어 주어야 author_id 가 저장된다)
        Member author = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("로그인한 회원을 찾을 수 없습니다: " + username));
        return postRepository.save(new Post(form.getTitle(), form.getContent(), author)).getId();
    }

    // 고치기: 글쓴이인지 확인한 뒤 값만 바꾼다 (변경 감지)
    @Transactional
    public void update(Long id, PostForm form, String username) {
        findOwnPost(id, username).update(form.getTitle(), form.getContent());
    }

    // 지우기: 글쓴이만
    @Transactional
    public void delete(Long id, String username) {
        postRepository.delete(findOwnPost(id, username));
    }

    private Post findPost(Long id) {
        return postRepository.findById(id).orElseThrow(() -> new PostNotFoundException(id));
    }

    // 글을 찾고, 글쓴이가 아니면 AccessDeniedException → Spring Security 가 403 으로 응답한다
    private Post findOwnPost(Long id, String username) {
        Post post = findPost(id);
        if (!post.isWrittenBy(username)) {
            throw new AccessDeniedException("글쓴이만 고치거나 지울 수 있습니다.");
        }
        return post;
    }
}
