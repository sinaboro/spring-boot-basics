package com.example.board.api;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * API 테스트 (9장) - 10장에서 로그인(인증)과 권한 검사를 더했다.
 * DataInitializer 가 hong(글 1·2·4번 ...), kim(글 3·6·9번 ...) 과 글 23개를 넣어 둔 상태에서 시작한다.
 * httpBasic("아이디", "비밀번호"): 그 회원으로 인증한 요청을 만든다 (진짜 비밀번호 검사를 거친다).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PostApiControllerTest {

    @Autowired
    MockMvc mockMvc;

    String json = """
            {"title": "테스트 제목", "content": "테스트 내용"}
            """;

    @Test
    void 목록은_로그인하지_않아도_볼_수_있다() throws Exception {
        mockMvc.perform(get("/api/posts").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.totalElements").value(23));
    }

    @Test
    void 로그인하지_않고_등록하면_401() throws Exception {
        mockMvc.perform(post("/api/posts").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 비밀번호가_틀리면_401() throws Exception {
        mockMvc.perform(post("/api/posts").with(httpBasic("hong", "틀린비번"))
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 로그인하면_등록되고_글쓴이는_로그인한_사람() throws Exception {
        mockMvc.perform(post("/api/posts").with(httpBasic("hong", "1234"))
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/posts/")))
                .andExpect(jsonPath("$.authorUsername").value("hong"))
                .andExpect(jsonPath("$.authorName").value("홍길동"));
    }

    @Test
    void 남의_글을_지우면_403() throws Exception {
        // 1번 글은 hong 의 글이다. kim 이 지우려고 하면 거절된다
        mockMvc.perform(delete("/api/posts/{id}", 1).with(httpBasic("kim", "1234")))
                .andExpect(status().isForbidden());
    }

    @Test
    void 내_글은_지울_수_있다() throws Exception {
        mockMvc.perform(delete("/api/posts/{id}", 1).with(httpBasic("hong", "1234")))
                .andExpect(status().isNoContent());
    }

    @Test
    void 화면의_글쓰기는_로그인_화면으로_보낸다() throws Exception {
        // 브라우저처럼 "HTML 을 원한다" (Accept: text/html) 고 보내면 401 대신 로그인 화면으로 보낸다
        mockMvc.perform(get("/posts/new").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}
