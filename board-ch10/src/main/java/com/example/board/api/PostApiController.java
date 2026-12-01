package com.example.board.api;

import java.net.URI;
import java.security.Principal;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.board.post.PostResponse;
import com.example.board.post.PostService;

import jakarta.validation.Valid;

/**
 * 게시글 REST API (9장). 화면 대신 JSON 을 주고받는다. React 같은 프론트엔드나 앱이 이 API 를 쓴다.
 *   GET    /api/posts          목록 (?page=0&size=10&keyword=)     200
 *   GET    /api/posts/{id}     하나                               200 / 404
 *   POST   /api/posts          등록                               201 / 400
 *   PUT    /api/posts/{id}     수정                               200 / 400 / 404
 *   DELETE /api/posts/{id}     삭제                               204 / 404
 * 서비스(PostService)는 화면 컨트롤러와 같은 것을 쓴다. 계층을 나눠 둔 덕분이다 (6장).
 * 10장: 등록·수정·삭제는 인증이 필요하다 (HTTP Basic, 없으면 401). 남의 글을 고치거나 지우면 403.
 */
@RestController
@RequestMapping("/api/posts")
public class PostApiController {

    private final PostService postService;

    public PostApiController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public PageResponse<PostResponse> list(@RequestParam(required = false) String keyword,
                                           @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC)
                                           Pageable pageable) {
        return PageResponse.from(postService.list(keyword, pageable));
    }

    @GetMapping("/{id}")
    public PostResponse detail(@PathVariable Long id) {
        return postService.read(id);   // 없으면 PostNotFoundException → ApiExceptionHandler 가 404 로
    }

    // @Valid @RequestBody: JSON 을 PostRequest 로 바꾼 뒤 검증. 실패하면 MethodArgumentNotValidException → 400
    @PostMapping
    public ResponseEntity<PostResponse> create(@Valid @RequestBody PostRequest request, Principal principal) {
        Long id = postService.create(request.toForm(), principal.getName());
        return ResponseEntity.created(URI.create("/api/posts/" + id)).body(postService.get(id));   // 등록 결과 (조회수는 올리지 않는다)
    }

    @PutMapping("/{id}")
    public PostResponse update(@PathVariable Long id, @Valid @RequestBody PostRequest request, Principal principal) {
        postService.update(id, request.toForm(), principal.getName());
        return postService.get(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Principal principal) {
        postService.delete(id, principal.getName());
        return ResponseEntity.noContent().build();   // 204 No Content: 성공, 돌려줄 본문 없음
    }
}
