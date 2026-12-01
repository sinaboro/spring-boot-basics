package com.example.board;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 가장 기본 테스트 (9장): 애플리케이션이 오류 없이 켜지는지만 본다.
 * 설정 실수(빈을 못 만듦, 설정값 오타 ...)가 있으면 여기서 실패한다.
 */
@SpringBootTest
class BoardApplicationTests {

    @Test
    void contextLoads() {
    }
}
