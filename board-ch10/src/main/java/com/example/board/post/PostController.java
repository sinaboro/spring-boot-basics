package com.example.board.post;

import java.security.Principal;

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
 * 게시판 화면 컨트롤러 (7·8장) - 10장에서 로그인한 사람(Principal)을 받아 서비스에 넘긴다.
 * 글쓰기·고치기·지우기 주소는 SecurityConfig 가 로그인한 사람만 들어오게 막아 두었으므로
 * 이 메서드들에서 principal 은 null 이 아니다.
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

    @GetMapping("/posts")
    public String list(@RequestParam(required = false) String keyword,
                       @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
                       Model model) {
        Page<PostResponse> page = postService.list(keyword, pageable);
        model.addAttribute("page", page);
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
        model.addAttribute("postForm", new PostForm());
        return "posts/form";
    }

    // Principal: 지금 로그인한 사람. getName() 은 아이디 (MemberDetailsService 가 정한 이름표)
    @PostMapping("/posts")
    public String create(@Valid @ModelAttribute PostForm postForm, BindingResult bindingResult,
                         Principal principal, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return "posts/form";
        }
        Long id = postService.create(postForm, principal.getName());
        redirect.addFlashAttribute("message", "글을 등록했습니다.");
        return "redirect:/posts/" + id;
    }

    @GetMapping("/posts/{id}/edit")
    public String editForm(@PathVariable Long id, Principal principal, Model model) {
        model.addAttribute("postId", id);
        model.addAttribute("postForm", postService.getForm(id, principal.getName()));
        return "posts/form";
    }

    @PostMapping("/posts/{id}/edit")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute PostForm postForm, BindingResult bindingResult,
                       Principal principal, Model model, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("postId", id);
            return "posts/form";
        }
        postService.update(id, postForm, principal.getName());
        redirect.addFlashAttribute("message", "글을 고쳤습니다.");
        return "redirect:/posts/" + id;
    }

    @PostMapping("/posts/{id}/delete")
    public String delete(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        postService.delete(id, principal.getName());
        redirect.addFlashAttribute("message", id + "번 글을 지웠습니다.");
        return "redirect:/posts";
    }
}
