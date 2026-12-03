package com.example.hello.menu;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 메뉴 REST API (3장). JSON 을 주고받는다.
 *   GET  /api/menus                        전체 목록
 *   GET  /api/menus/{id}                   한 개 (없으면 404)
 *   GET  /api/menus/search?keyword=라테    이름으로 찾기
 *   POST /api/menus                        새로 만들기 (201 Created)
 */
@RestController
@RequestMapping("/api/menus") // 이 클래스의 모든 주소 앞에 /api/menus 가 붙는다
public class MenuApiController {

    private final MenuStore menuStore;   // 메뉴 저장소 (4장의 화면 컨트롤러와 같은 빈을 함께 쓴다)

    public MenuApiController(MenuStore menuStore) {   // 생성자 주입 (2장)
        this.menuStore = menuStore;
    }

    // @GetMapping 에 주소를 안 쓰면 클래스의 주소 그대로: GET /api/menus
    @GetMapping
    public List<Menu> list() {
        return menuStore.findAll(); // List<Menu> → JSON 배열 [ {...}, {...} ]
    }

    // {id} 자리의 값이 @PathVariable 로 들어온다. /api/menus/2 → id = 2
    // ResponseEntity: 본문뿐 아니라 상태 코드(200, 404 ...)와 머리글까지 정해서 돌려줄 때 쓴다
    @GetMapping("/{id}")
    public ResponseEntity<Menu> detail(@PathVariable Long id) {   // /api/menus/abc 처럼 숫자가 아니면 400 Bad Request
        return menuStore.findById(id)
                .map(ResponseEntity::ok)                      // 있으면 200 OK + 본문
                .orElse(ResponseEntity.notFound().build());   // 없으면 404 Not Found, 본문 없음
    }

    // ?keyword=라테 처럼 주소 뒤 물음표 값이 @RequestParam 으로 들어온다
    @GetMapping("/search")
    public List<Menu> search(@RequestParam String keyword) {   // keyword 를 빼고 부르면 400 (필수 값). 없어도 되게 하려면 required = false
        return menuStore.search(keyword);
    }

    // 요청 본문(JSON)이 @RequestBody 로 MenuRequest 객체가 되어 들어온다
    @PostMapping
    public ResponseEntity<Menu> create(@RequestBody MenuRequest request) {   // 요청 머리글 Content-Type: application/json 이 있어야 한다
        Menu saved = menuStore.save(request.name(), request.price());   // record 는 name(), price() 로 값을 꺼낸다
        // 201 Created + Location 머리글(새로 만든 것의 주소) + 본문
        return ResponseEntity.created(URI.create("/api/menus/" + saved.id())).body(saved);
    }
}
