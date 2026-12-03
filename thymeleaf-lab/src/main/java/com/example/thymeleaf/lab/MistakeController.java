package com.example.thymeleaf.lab;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 8장: 일부러 틀린 화면. 오류 화면이 어떻게 보이는지, 무엇을 보고 고치는지 연습한다.
 */
@Controller
@RequestMapping("/mistakes")
public class MistakeController {

    /** ① 템플릿 이름 오타: templates/book/lsit.html 은 없다 */
    @GetMapping("/no-template")
    public String noTemplate() {
        return "book/lsit";
    }

    /** ② null 인 값의 속성 꺼내기: user 가 null 인데 ${user.name} */
    @GetMapping("/null-value")
    public String nullValue(Model model) {
        model.addAttribute("user", null);
        return "mistakes/null-value";
    }

    /** ③ th:object 에 쓸 폼 객체를 Model 에 담지 않았다 */
    @GetMapping("/no-object")
    public String noObject() {
        return "mistakes/no-object";
    }

    /** ④ 없는 속성 이름: User 에는 nickname 이 없다 */
    @GetMapping("/no-property")
    public String noProperty(Model model) {
        model.addAttribute("user", new LabController.User("hong", "홍길동", 27, null));
        return "mistakes/no-property";
    }
}
