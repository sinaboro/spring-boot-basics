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

    private final List<Menu> menus = new CopyOnWriteArrayList<>();
    private final AtomicLong sequence = new AtomicLong();

    public MenuStore() {
        save("아메리카노", 3000);
        save("카페라테", 4000);
        save("바닐라라테", 4500);
    }

    public List<Menu> findAll() {
        return List.copyOf(menus); // 밖에서 목록을 고치지 못하게 복사본을 준다
    }

    public Optional<Menu> findById(Long id) { // 없을 수도 있으므로 Optional 로 감싼다
        return menus.stream().filter(m -> m.id().equals(id)).findFirst();
    }

    public List<Menu> search(String keyword) {
        return menus.stream().filter(m -> m.name().contains(keyword)).toList();
    }

    public Menu save(String name, int price) {
        Menu menu = new Menu(sequence.incrementAndGet(), name, price);
        menus.add(menu);
        return menu;
    }
}
