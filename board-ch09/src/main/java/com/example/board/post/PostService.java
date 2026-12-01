package com.example.board.post;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 게시글 업무 로직 (6장). 컨트롤러는 요청·응답만, 저장소는 DB 만, 그 사이의 "일" 은 서비스가 한다.
 * @Transactional: 메서드 하나를 한 묶음(트랜잭션)으로 실행한다. 중간에 예외가 나면 모두 되돌린다(rollback).
 *   클래스에 readOnly = true 를 걸어 두고, 데이터를 바꾸는 메서드에만 @Transactional 을 다시 붙인다.
 */
@Service
@Transactional(readOnly = true)
public class PostService {

    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    // 목록: 검색어가 비어 있으면 "" 로 찾으므로 모든 글이 나온다 (LIKE '%%')
    public Page<PostResponse> list(String keyword, Pageable pageable) {
        String word = keyword == null ? "" : keyword.trim();
        return postRepository.findByTitleContaining(word, pageable).map(PostResponse::from);
    }

    // 읽기: 조회수를 1 올리고 돌려준다. 값이 바뀌므로 readOnly 가 아닌 @Transactional
    // 조회수를 올리지 않고 가져오기 (9장: API 가 등록·수정 결과를 돌려줄 때)
    public PostResponse get(Long id) {
        return PostResponse.from(findPost(id));
    }

    @Transactional
    public PostResponse read(Long id) {
        Post post = findPost(id);
        post.increaseViewCount();   // save 를 부르지 않아도 된다: 트랜잭션이 끝날 때 바뀐 값을 JPA 가 UPDATE 한다 (변경 감지)
        return PostResponse.from(post);
    }

    // 고치기 화면에 채울 값 (조회수는 올리지 않는다)
    public PostForm getForm(Long id) {
        Post post = findPost(id);
        return new PostForm(post.getTitle(), post.getContent(), post.getAuthor());
    }

    @Transactional
    public Long create(PostForm form) {
        Post saved = postRepository.save(new Post(form.getTitle(), form.getContent(), form.getAuthor()));
        return saved.getId();
    }

    @Transactional
    public void update(Long id, PostForm form) {
        findPost(id).update(form.getTitle(), form.getContent());   // 역시 변경 감지로 UPDATE
    }

    @Transactional
    public void delete(Long id) {
        postRepository.delete(findPost(id));   // 없는 번호면 findPost 에서 예외
    }

    private Post findPost(Long id) {
        return postRepository.findById(id).orElseThrow(() -> new PostNotFoundException(id));
    }
}
