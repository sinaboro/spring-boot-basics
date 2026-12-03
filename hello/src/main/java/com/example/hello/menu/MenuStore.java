package com.example.hello.menu;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Component;

/**
 * 메뉴를 메모리(List)에 보관하는 저장소 (3·4장).
 * 아직 데이터베이스를 배우기 전이므로 List 에 둔다. 서버를 다시 켜면 처음 세 개로 돌아간다.
 * 5장부터는 같은 일을 PostgreSQL + JPA 가 한다.
 * 빈은 하나만 만들어져 여러 요청이 동시에 함께 쓰므로, 동시에 써도 안전한 목록(CopyOnWriteArrayList)과
 * 번호표(AtomicLong)를 쓴다.
 */
@Component
public class MenuStore {

    private final List<Menu> menus = new CopyOnWriteArrayList<>();   // 메뉴를 담는 목록 (DB 의 테이블 역할)
    private final AtomicLong sequence = new AtomicLong();            // 번호표. 0 에서 시작해 저장할 때마다 1 씩 늘린다

    // 생성자: 스프링이 이 빈을 만들 때 한 번 실행된다 → 연습용 메뉴 세 개를 넣어 둔다
    public MenuStore() {
        save("아메리카노", 3000);
        save("카페라테", 4000);
        save("바닐라라테", 4500);
    }

    // 전체 목록
    public List<Menu> findAll() {
        return List.copyOf(menus); // 밖에서 목록을 고치지 못하게 복사본을 준다
    }

    // 번호로 하나 찾기
    public Optional<Menu> findById(Long id) { // 없을 수도 있으므로 Optional 로 감싼다
        // filter: 번호가 같은 것만 남긴다, findFirst: 그중 첫 번째 (없으면 빈 Optional)
        // id 는 Long(객체)이므로 == 가 아니라 equals 로 비교한다
        return menus.stream().filter(m -> m.id().equals(id)).findFirst();
    }

    // 이름에 keyword 가 들어 있는 메뉴들 (예: "라테" → 카페라테, 바닐라라테)
    public List<Menu> search(String keyword) {
        return menus.stream().filter(m -> m.name().contains(keyword)).toList();
    }

    // 새 메뉴 저장: 번호를 하나 받아 Menu 를 만들고 목록에 넣는다
    public Menu save(String name, int price) {
        Menu menu = new Menu(sequence.incrementAndGet(), name, price);   // incrementAndGet: 1 늘린 뒤 그 값 (1, 2, 3 ...)
        menus.add(menu);
        return menu;   // 번호가 붙은 메뉴를 돌려준다 (API 가 응답으로 쓴다)
    }
}
