package com.example.hello.menu;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 메뉴 화면 (4장). 3장의 API 와 같은 MenuStore 를 쓰고, JSON 대신 HTML 화면을 돌려준다.
 * @Controller: 메서드가 돌려준 문자열을 "템플릿 이름" 으로 보고
 *              src/main/resources/templates/그이름.html 을 찾아 그린다.
 */
@Controller
public class MenuPageController {

    private final MenuStore menuStore;

    public MenuPageController(MenuStore menuStore) {
        this.menuStore = menuStore;
    }

    @GetMapping("/menus")
    public String list(Model model) {
        model.addAttribute("menus", menuStore.findAll()); // 템플릿에서 ${menus} 로 꺼내 쓴다
        return "menus/list";                               // templates/menus/list.html
    }

    @GetMapping("/menus/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("menu", menuStore.findById(id).orElse(null)); // 없으면 null → 템플릿의 th:if 가 처리
        return "menus/detail";
    }

    // 폼에서 보낸 값(name=..&price=..)이 @RequestParam 으로 들어온다
    @PostMapping("/menus")
    public String create(@RequestParam String name, @RequestParam int price) {
        menuStore.save(name, price);
        return "redirect:/menus"; // 저장한 뒤에는 목록 주소로 "다시 가라" 고 응답한다 (새로고침해도 두 번 저장되지 않게)
    }
}
