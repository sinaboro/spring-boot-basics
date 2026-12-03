package com.example.thymeleaf.book;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

/**
 * 책 목록·보기·등록 화면 (Thymeleaf 교안 6장 - 폼).
 */
@Controller
@RequestMapping("/books")   // 이 클래스의 주소는 모두 /books 로 시작한다
public class BookController {

    private final BookStore bookStore;

    public BookController(BookStore bookStore) {   // 생성자 주입: 스프링이 BookStore 빈을 넣어 준다
        this.bookStore = bookStore;
    }

    /**
     * @ModelAttribute 를 메서드에 붙이면, 이 컨트롤러의 모든 화면 Model 에 값이 미리 담긴다.
     * 폼의 선택 상자·체크 상자에 보여 줄 "고를 수 있는 값" 을 여기서 한 번만 담는다.
     */
    @ModelAttribute("categories")
    public Category[] categories() {
        return Category.values();                  // [NOVEL, IT, ESSAY]
    }

    @ModelAttribute("allTags")
    public List<String> allTags() {
        return List.of("입문", "자바", "스프링", "웹", "SQL", "고전");
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("books", bookStore.findAll());
        return "books/list";                        // templates/books/list.html
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("book", bookStore.findById(id).orElse(null));   // 없으면 null → 템플릿에서 th:if 로 안내
        return "books/detail";
    }

    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("bookForm", new BookForm());   // 빈 폼 객체를 담아야 th:object="${bookForm}" 이 동작한다
        return "books/form";
    }

    /**
     * 폼 보내기. 처리 순서
     *   1) 입력 값이 BookForm 의 setter 로 들어온다 (@ModelAttribute 를 생략해도 같다)
     *   2) @Valid 가 @NotBlank 같은 검사를 한다. 결과는 바로 뒤의 BindingResult 에 담긴다
     *   3) 오류가 있으면 같은 폼 화면을 다시 그린다 (입력한 값과 오류 글이 함께 보인다)
     *   4) 오류가 없으면 저장하고 redirect (POST 뒤에는 redirect - PRG)
     */
    @PostMapping
    public String create(@Valid @ModelAttribute("bookForm") BookForm form, BindingResult bindingResult,
                         RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return "books/form";                    // redirect 가 아니라 화면 이름 → 입력 값이 그대로 남는다
        }
        Book saved = bookStore.save(form);
        redirect.addFlashAttribute("message", "'" + saved.title() + "' 을(를) 등록했습니다.");   // 다음 화면에 한 번만 보이는 알림
        return "redirect:/books/" + saved.id();
    }
}
