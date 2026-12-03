package com.example.thymeleaf;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 연습 화면이 모두 오류 없이 그려지는지 확인하는 테스트 (8장).
 * 템플릿에 오타가 있으면 화면을 열기 전에 여기서 먼저 알 수 있다.
 */
@SpringBootTest
@AutoConfigureMockMvc
class PagesTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void 연습_화면이_모두_열린다() throws Exception {
        for (String url : new String[]{"/", "/hello", "/expr", "/attr", "/loop", "/util", "/books", "/books/1",
                "/books/new", "/layout/compare", "/layout/notice", "/layout/about"}) {
            mockMvc.perform(get(url)).andExpect(status().isOk());
        }
    }

    @Test
    void 표현식_결과가_들어간다() throws Exception {
        mockMvc.perform(get("/expr"))
                .andExpect(content().string(containsString("이메일 없음")))         // 엘비스 연산자
                .andExpect(content().string(containsString("/books/2")));            // @{/books/{id}(id=2)}
    }

    @Test
    void 빈_제목으로_등록하면_폼을_다시_보여_준다() throws Exception {
        mockMvc.perform(post("/books").param("title", "").param("author", "나").param("price", "1000")
                        .param("category", "IT"))
                .andExpect(status().isOk())                                          // redirect 가 아니라 200 + 폼 화면
                .andExpect(content().string(containsString("제목을 입력하세요")));
    }

    @Test
    void 올바르게_등록하면_보기_화면으로_redirect() throws Exception {
        mockMvc.perform(post("/books").param("title", "새 책").param("author", "나").param("price", "1000")
                        .param("category", "IT").param("tags", "입문", "웹"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/books/*"));
    }
}
