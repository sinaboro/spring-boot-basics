package com.example.hello.menu;

/**
 * 메뉴를 새로 만들 때 받는 값 (3장).
 * id 는 서버가 정하므로 받지 않는다. 요청 JSON {"name":"라테","price":4000} 이 이 객체로 바뀐다.
 */
public record MenuRequest(String name, int price) {
}
