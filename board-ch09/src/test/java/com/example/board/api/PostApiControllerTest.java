package com.example.board.api;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * API 테스트 (9장).
 * @SpringBootTest: 애플리케이션 전체를 띄운다 (DB 는 테스트 설정의 H2).
 * @AutoConfigureMockMvc: 진짜 서버를 켜지 않고 요청을 흉내 내는 MockMvc 를 준비한다.
 * @Transactional: 테스트마다 끝나면 되돌린다. (DataInitializer 가 넣은 23개 글은 그대로 남아 있다)
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PostApiControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void 목록을_JSON_으로_돌려준다() throws Exception {
        mockMvc.perform(get("/api/posts").param("size", "5"))          // GET /api/posts?size=5
                .andExpect(status().isOk())                            // 200
                .andExpect(jsonPath("$.content.length()").value(5))    // $ = JSON 전체. content 배열이 5개
                .andExpect(jsonPath("$.totalElements").value(23));
    }

    @Test
    void 글을_등록하면_201과_새_주소를_돌려준다() throws Exception {
        String json = """
                {"title": "테스트 제목", "content": "테스트 내용", "author": "tester"}
                """;   // """ 텍스트 블록: 여러 줄 문자열 (Java 15+)

        mockMvc.perform(post("/api/posts").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())                                  // 201
                .andExpect(header().string("Location", containsString("/api/posts/")))
                .andExpect(jsonPath("$.title").value("테스트 제목"));
    }

    @Test
    void 제목이_비면_400과_오류_메시지를_돌려준다() throws Exception {
        String json = """
                {"title": "", "content": "내용", "author": "tester"}
                """;

        mockMvc.perform(post("/api/posts").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())                               // 400
                .andExpect(jsonPath("$.errors.title").value("제목을 쓰세요."));
    }

    @Test
    void 없는_글은_404() throws Exception {
        mockMvc.perform(get("/api/posts/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("9999번 글이 없습니다."));
    }

    @Test
    void 글을_지우면_204() throws Exception {
        mockMvc.perform(delete("/api/posts/{id}", 1))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/posts/{id}", 1))
                .andExpect(status().isNotFound());   // 지운 뒤에는 없다
    }
}
