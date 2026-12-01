package com.example.board.post;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

/**
 * 게시판 화면 컨트롤러 (7장) + 입력 검증 (8장).
 *   GET  /posts                 목록 (?page=0&keyword=스프링)
 *   GET  /posts/{id}            읽기
 *   GET  /posts/new             글쓰기 화면       POST /posts              등록
 *   GET  /posts/{id}/edit       고치기 화면       POST /posts/{id}/edit    고치기
 *   POST /posts/{id}/delete     지우기
 * HTML 폼은 GET 과 POST 만 보낼 수 있어서 고치기·지우기도 POST 로 받는다. (REST API 는 9장에서 PUT·DELETE)
 */
@Controller
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/posts";
    }

    // Pageable: ?page=번호&size=개수&sort=열,방향 을 받아 준다. 값이 없으면 @PageableDefault (10개씩, 번호 큰 것부터)
    @GetMapping("/posts")
    public String list(@RequestParam(required = false) String keyword,
                       @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
                       Model model) {
        Page<PostResponse> page = postService.list(keyword, pageable);
        model.addAttribute("page", page);       // 글 목록 + 전체 개수 + 지금 쪽 번호 ...
        model.addAttribute("keyword", keyword);
        return "posts/list";
    }

    @GetMapping("/posts/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("post", postService.read(id));
        return "posts/detail";
    }

    @GetMapping("/posts/new")
    public String newForm(Model model) {
        model.addAttribute("postForm", new PostForm());   // 빈 폼 객체 (th:object 에 연결)
        return "posts/form";
    }

    // @ModelAttribute: 폼에서 보낸 title=..&content=..&author=.. 를 PostForm 객체에 채워 준다
    // @Valid: 채운 뒤 PostForm 의 검증 규칙(@NotBlank ...)을 검사한다
    // BindingResult: 검사 결과. 반드시 @Valid 객체 "바로 뒤" 에 둔다 (없으면 검증 실패 때 400 오류 화면이 나간다)
    @PostMapping("/posts")
    public String create(@Valid @ModelAttribute PostForm postForm, BindingResult bindingResult,
                         RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return "posts/form";   // 저장하지 않고 입력 화면을 다시 보여 준다 (쓴 글과 오류 메시지가 그대로 남는다)
        }
        Long id = postService.create(postForm);
        redirect.addFlashAttribute("message", "글을 등록했습니다.");   // 다음 화면에서 한 번만 보이는 알림
        return "redirect:/posts/" + id;   // PRG: 저장(POST) 뒤 읽기 화면으로 이동(Redirect)해서 보여 준다(GET)
    }

    @GetMapping("/posts/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("postId", id);
        model.addAttribute("postForm", postService.getForm(id));
        return "posts/form";   // 글쓰기와 같은 화면을 함께 쓴다 (postId 가 있으면 고치기)
    }

    @PostMapping("/posts/{id}/edit")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute PostForm postForm, BindingResult bindingResult,
                       Model model, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("postId", id);   // 고치기 화면임을 알려 준다
            return "posts/form";
        }
        postService.update(id, postForm);
        redirect.addFlashAttribute("message", "글을 고쳤습니다.");
        return "redirect:/posts/" + id;
    }

    @PostMapping("/posts/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        postService.delete(id);
        redirect.addFlashAttribute("message", id + "번 글을 지웠습니다.");
        return "redirect:/posts";
    }
}
