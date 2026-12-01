package com.example.board.member;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

/**
 * 회원 가입과 로그인 화면 (10장).
 * 로그인 "처리"(아이디·비밀번호 확인)는 Spring Security 가 하므로, 여기서는 화면만 보여 준다.
 */
@Controller
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/login")
    public String loginForm() {
        return "members/login";   // 입력한 값은 POST /login 으로 가고, Spring Security 가 처리한다
    }

    @GetMapping("/signup")
    public String signupForm(Model model) {
        model.addAttribute("signupForm", new SignupForm());
        return "members/signup";
    }

    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute SignupForm signupForm, BindingResult bindingResult,
                         RedirectAttributes redirect) {
        // 검증 어노테이션으로는 알 수 없는 규칙(이미 있는 아이디)은 직접 검사해서 오류를 더한다
        if (!bindingResult.hasFieldErrors("username") && memberService.isUsernameTaken(signupForm.getUsername())) {
            bindingResult.rejectValue("username", "duplicate", "이미 쓰고 있는 아이디입니다.");
        }
        if (bindingResult.hasErrors()) {
            return "members/signup";
        }
        memberService.signup(signupForm);
        redirect.addFlashAttribute("message", "가입했습니다. 로그인하세요.");
        return "redirect:/login";
    }
}
