package com.example.hello.menu;

/**
 * 메뉴 한 개 (3·4장).
 * record: 값만 담는 클래스를 짧게 쓰는 Java 문법. 생성자, 꺼내는 메서드(id(), name() ...), equals 를 자동으로 만든다.
 * JSON 으로 바뀔 때는 {"id":1,"name":"아메리카노","price":3000} 모양이 된다.
 */
public record Menu(Long id, String name, int price) {
}
