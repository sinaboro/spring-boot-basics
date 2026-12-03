# 9장. REST API 와 테스트

## 학습 목표

- 게시판의 서비스를 그대로 써서 JSON API(GET·POST·PUT·DELETE)를 만든다.
- API 의 오류를 JSON(400, 404)으로 돌려준다.
- springdoc 으로 API 문서 화면을 만들고 그 화면에서 API 를 시험한다.
- JUnit 과 MockMvc 로 자동 테스트를 쓰고 실행한다.

이 장의 완성본은 `board-ch09` 이다.

## 9-1. 같은 서비스, 새 입구

React 같은 프론트엔드나 모바일 앱은 HTML 이 아니라 **JSON** 을 원한다. 6장에서 계층을 나눠 둔 덕분에, **서비스는 그대로 두고 컨트롤러만 하나 더** 만들면 된다.

![화면 컨트롤러와 API 컨트롤러가 같은 서비스를 쓴다](../images/fig_two_controllers.png)

| 메서드 | 주소 | 하는 일 | 성공 | 실패 |
|---|---|---|---|---|
| `GET` | `/api/posts?page=0&keyword=` | 목록 | 200 | |
| `GET` | `/api/posts/{id}` | 하나 | 200 | 404 |
| `POST` | `/api/posts` | 등록 | 201 | 400 |
| `PUT` | `/api/posts/{id}` | 수정 | 200 | 400, 404 |
| `DELETE` | `/api/posts/{id}` | 삭제 | 204 | 404 |

## 9-2. 요청 DTO 와 API 컨트롤러

JSON 으로 받을 값은 record 로 만든다. 검증 규칙은 `PostForm` 과 같다.

<!-- file: board-ch09/src/main/java/com/example/board/api/PostRequest.java -->

```java
package com.example.board.api;

import com.example.board.post.PostForm;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * API 로 글을 등록·수정할 때 받는 JSON (9장).
 * {"title":"제목","content":"내용","author":"hong"}  →  @RequestBody 가 이 record 로 바꿔 준다.
 * 검증 규칙은 화면용 PostForm 과 같다. JSON 은 th:field 를 쓰지 않으므로 record 로 충분하다.
 */
public record PostRequest(
        @NotBlank(message = "제목을 쓰세요.") @Size(max = 100, message = "제목은 100자까지 쓸 수 있습니다.") String title,
        @NotBlank(message = "내용을 쓰세요.") @Size(max = 4000, message = "내용은 4000자까지 쓸 수 있습니다.") String content,
        @NotBlank(message = "글쓴이를 쓰세요.") @Size(max = 30, message = "글쓴이는 30자까지 쓸 수 있습니다.") String author) {

    // 서비스는 PostForm 을 받으므로 바꿔서 넘긴다 (서비스 코드를 그대로 다시 쓴다)
    public PostForm toForm() {
        return new PostForm(title, content, author);
    }
}
```

`Page` 를 그대로 JSON 으로 내보내면 필요 없는 값이 많아서, 필요한 값만 담는 `PageResponse` 를 만든다.

<!-- file: board-ch09/src/main/java/com/example/board/api/PageResponse.java -->

```java
package com.example.board.api;

import java.util.List;

import org.springframework.data.domain.Page;

/**
 * 목록 API 의 응답 모양 (9장). Page 객체를 그대로 JSON 으로 내보내면 필요 없는 값이 많고
 * 모양이 버전에 따라 바뀔 수 있어서, 필요한 값만 골라 담는다.
 */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    // <T>: 글이든 회원이든 어떤 목록에도 쓸 수 있게 타입을 비워 둔 것 (제네릭). PageResponse<PostResponse> 처럼 쓴다
    // page.getNumber() 는 0 부터 센 쪽 번호
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
```

<!-- file: board-ch09/src/main/java/com/example/board/api/PostApiController.java -->

```java
package com.example.board.api;

import java.net.URI;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.board.post.PostResponse;
import com.example.board.post.PostService;

import jakarta.validation.Valid;

/**
 * 게시글 REST API (9장). 화면 대신 JSON 을 주고받는다. React 같은 프론트엔드나 앱이 이 API 를 쓴다.
 *   GET    /api/posts          목록 (?page=0&size=10&keyword=)     200
 *   GET    /api/posts/{id}     하나                               200 / 404
 *   POST   /api/posts          등록                               201 / 400
 *   PUT    /api/posts/{id}     수정                               200 / 400 / 404
 *   DELETE /api/posts/{id}     삭제                               204 / 404
 * 서비스(PostService)는 화면 컨트롤러와 같은 것을 쓴다. 계층을 나눠 둔 덕분이다 (6장).
 */
@RestController
@RequestMapping("/api/posts")
public class PostApiController {

    private final PostService postService;

    public PostApiController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public PageResponse<PostResponse> list(@RequestParam(required = false) String keyword,
                                           @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC)
                                           Pageable pageable) {
        return PageResponse.from(postService.list(keyword, pageable));
    }

    @GetMapping("/{id}")
    public PostResponse detail(@PathVariable Long id) {
        return postService.read(id);   // 없으면 PostNotFoundException → ApiExceptionHandler 가 404 로
    }

    // @Valid @RequestBody: JSON 을 PostRequest 로 바꾼 뒤 검증. 실패하면 MethodArgumentNotValidException → 400
    @PostMapping
    public ResponseEntity<PostResponse> create(@Valid @RequestBody PostRequest request) {
        Long id = postService.create(request.toForm());
        return ResponseEntity.created(URI.create("/api/posts/" + id)).body(postService.get(id));   // 등록 결과 (조회수는 올리지 않는다)
    }

    @PutMapping("/{id}")
    public PostResponse update(@PathVariable Long id, @Valid @RequestBody PostRequest request) {
        postService.update(id, request.toForm());
        return postService.get(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        postService.delete(id);
        return ResponseEntity.noContent().build();   // 204 No Content: 성공, 돌려줄 본문 없음
    }
}
```

`@PutMapping`, `@DeleteMapping` 처럼 HTTP 메서드마다 어노테이션이 있다. `@Valid @RequestBody` 는 JSON 을 객체로 바꾼 뒤 검증한다.

## 9-3. API 의 오류는 JSON 으로

8장의 `GlobalExceptionHandler` 는 HTML 화면을 돌려준다. API 를 부른 프로그램은 HTML 오류 화면을 읽을 수 없으므로, API 용 처리기를 따로 만든다.

<!-- file: board-ch09/src/main/java/com/example/board/api/ApiExceptionHandler.java -->

```java
package com.example.board.api;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.board.post.PostNotFoundException;

/**
 * API 의 오류를 JSON 으로 돌려준다 (9장).
 * 화면용 GlobalExceptionHandler(8장)는 HTML 화면을 돌려주므로, API 에는 따로 둔다.
 *   basePackageClasses: 이 패키지(api)의 컨트롤러에만 적용
 *   @Order: 화면용보다 먼저 검사되게 (둘 다 PostNotFoundException 을 다루므로)
 */
@RestControllerAdvice(basePackageClasses = PostApiController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiExceptionHandler {

    // 없는 글 → 404 {"detail": "999번 글이 없습니다."}
    @ExceptionHandler(PostNotFoundException.class)
    public ResponseEntity<Map<String, Object>> notFound(PostNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("detail", e.getMessage()));
    }

    // 검증 실패 → 400 {"detail": "입력값을 확인하세요.", "errors": {"title": "제목을 쓰세요.", ...}}
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> invalid(MethodArgumentNotValidException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(fe -> errors.putIfAbsent(fe.getField(), fe.getDefaultMessage()));
        return ResponseEntity.badRequest().body(Map.of("detail", "입력값을 확인하세요.", "errors", errors));
    }
}
```

- **`@RestControllerAdvice`** = `@ControllerAdvice` + 돌려준 값을 JSON 으로 (`@RestController` 처럼).
- `basePackageClasses` 로 `api` 패키지의 컨트롤러에만 적용한다.
- `@RequestBody` 검증에 실패하면 `MethodArgumentNotValidException` 이 던져진다. 칸별 메시지를 모아 400 으로 돌려준다.

## 9-4. curl 로 시험하기

`board-ch09` 의 `BoardApplication` 을 켜고 (7·8장 서버는 끈다), 저장소 폴더에서 시험해 보자. `requests` 폴더의 JSON 파일을 쓴다.

**[PS]** `C:\study\spring-boot-basics` 에서 (`chcp 65001` 을 먼저)

```powershell
curl.exe "http://localhost:8080/api/posts?size=2"
curl.exe -i http://localhost:8080/api/posts/999
```

<!-- run: board/api-get -->

```text
PS C:\study\spring-boot-basics> curl.exe "http://localhost:8080/api/posts?size=2"
{"content":[{"id":23,"title":"입력 검증 (23)","content":"23번째 연습용 글입니다.\n여러 줄도 그대로 보입니다.","author":"hong","viewCount":0,"createdAt":"2026-12-01T10:53:00.067587","updatedAt":"2026-12-01T10:53:00.067587"},{"id":22,"title":"REST API 설계 (22)","content":"22번째 연습용 글입니다.\n여러 줄도 그대로 보입니다.","author":"hong","viewCount":0,"createdAt":"2026-12-01T10:53:00.065074","updatedAt":"2026-12-01T10:53:00.065074"}],"page":0,"size":2,"totalElements":23,"totalPages":12}
PS C:\study\spring-boot-basics> curl.exe -i http://localhost:8080/api/posts/999
HTTP/1.1 404 
Content-Type: application/json
Transfer-Encoding: chunked
Date: Tue, 01 Dec 2026 01:53:02 GMT

{"detail":"999번 글이 없습니다."}
```

**등록, 수정, 삭제**

<!-- file: requests/new-post.json -->

```json
{
  "title": "API 로 쓴 글",
  "content": "curl 로 보낸 JSON 이 글이 되었습니다.",
  "author": "api"
}
```

```powershell
curl.exe -i -X POST -H "Content-Type: application/json" -d "@requests/new-post.json" http://localhost:8080/api/posts
curl.exe -i -X PUT -H "Content-Type: application/json" -d "@requests/update-post.json" http://localhost:8080/api/posts/24
curl.exe -i -X DELETE http://localhost:8080/api/posts/24
```

<!-- run: board/api-write -->

```text
PS C:\study\spring-boot-basics> curl.exe -i -X POST -H "Content-Type: application/json" -d "@requests/new-post.json" http://localhost:8080/api/posts
HTTP/1.1 201 
Location: /api/posts/24
Content-Type: application/json
Transfer-Encoding: chunked
Date: Tue, 01 Dec 2026 01:53:02 GMT

{"id":24,"title":"API 로 쓴 글","content":"curl 로 보낸 JSON 이 글이 되었습니다.","author":"api","viewCount":0,"createdAt":"2026-12-01T10:53:02.648877","updatedAt":"2026-12-01T10:53:02.648877"}
PS C:\study\spring-boot-basics> curl.exe -i -X PUT -H "Content-Type: application/json" -d "@requests/update-post.json" http://localhost:8080/api/posts/24
HTTP/1.1 200 
Content-Type: application/json
Content-Length: 189
Date: Tue, 01 Dec 2026 01:53:02 GMT

{"id":24,"title":"API 로 고친 글","content":"PUT 으로 고쳤습니다.","author":"api","viewCount":0,"createdAt":"2026-12-01T10:53:02.648877","updatedAt":"2026-12-01T10:53:02.882906"}
PS C:\study\spring-boot-basics> curl.exe -i -X DELETE http://localhost:8080/api/posts/24
HTTP/1.1 204 
Date: Tue, 01 Dec 2026 01:53:03 GMT
```

**검증 실패** - 제목과 내용이 빈 `bad-post.json` 을 보내 보자.

```powershell
curl.exe -i -X POST -H "Content-Type: application/json" -d "@requests/bad-post.json" http://localhost:8080/api/posts
```

<!-- run: board/api-invalid -->

```text
PS C:\study\spring-boot-basics> curl.exe -i -X POST -H "Content-Type: application/json" -d "@requests/bad-post.json" http://localhost:8080/api/posts
HTTP/1.1 400 
Content-Type: application/json
Transfer-Encoding: chunked
Date: Tue, 01 Dec 2026 01:53:03 GMT
Connection: close

{"detail":"입력값을 확인하세요.","errors":{"title":"제목을 쓰세요.","content":"내용을 쓰세요."}}
```

## 9-5. API 문서 - springdoc

API 를 만들면 쓰는 사람(프론트엔드 개발자)에게 **어떤 주소에 무엇을 보내면 되는지** 알려 줘야 한다. **springdoc** 은 컨트롤러 코드를 읽어 문서 화면(Swagger UI)을 자동으로 만든다.

```gradle
implementation 'org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.1'
```

`application.yml` 에 `springdoc.swagger-ui.path: /docs` 를 적어 두었다. http://localhost:8080/docs 를 열어 보자.

![API 문서 화면 - 컨트롤러의 주소가 모두 나온다](../images/b9_docs.png)

주소 하나를 펼치고 **Try it out → Execute** 를 누르면 그 자리에서 요청을 보내고 응답을 볼 수 있다. curl 보다 편해서 개발하는 동안 자주 쓴다.

## 9-6. 자동 테스트

기능을 고칠 때마다 브라우저와 curl 로 모든 것을 다시 확인하기는 힘들다. **테스트 코드**를 써 두면 명령 하나로 모든 기능을 확인할 수 있다.

![두 가지 테스트가 켜는 범위 - @DataJpaTest 는 저장소와 DB 만, @SpringBootTest + MockMvc 는 요청부터 DB 까지 전부](../images/fig_test_kinds.png)

이 장에서는 두 종류를 쓴다. **저장소 테스트(@DataJpaTest)** 는 JPA 부분만 켜서 빠르고, 쿼리 메서드가 맞는지 본다. **API 테스트(@SpringBootTest + MockMvc)** 는 스프링을 통째로 켜고 가짜 요청을 보내서, 주소·상태 코드·JSON 까지 확인한다. 둘 다 진짜 PostgreSQL 대신 메모리 DB(H2)를 쓰므로 Docker 를 켜지 않아도 된다.

### 테스트용 DB - H2

테스트할 때마다 Docker DB 를 켜고 데이터를 지우기는 번거롭다. 테스트에서는 메모리 안에서 도는 **H2** 데이터베이스를 쓴다.

```gradle
testRuntimeOnly 'com.h2database:h2'     // 테스트 실행 때만
```

<!-- file: board-ch09/src/test/resources/application.yml -->

```yaml
# 테스트용 설정 (9장). src/test 의 설정이 src/main 의 같은 이름 설정보다 먼저 쓰인다.
# 테스트는 PostgreSQL 대신 메모리 DB(H2)로 돌린다 → Docker 를 켜지 않아도 되고, 끝나면 데이터가 사라진다.
spring:
  datasource:
    url: jdbc:h2:mem:testdb;MODE=PostgreSQL   # PostgreSQL 흉내 모드
    username: sa
    password:
  jpa:
    hibernate:
      ddl-auto: create-drop     # 테스트 시작 때 테이블을 만들고 끝날 때 지운다
    show-sql: false
```

`src/test/resources/application.yml` 은 테스트할 때 `src/main/resources/application.yml` 보다 먼저 쓰인다.

### 저장소 테스트 - @DataJpaTest

<!-- file: board-ch09/src/test/java/com/example/board/post/PostRepositoryTest.java -->

```java
package com.example.board.post;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

/**
 * 저장소 테스트 (9장).
 * @DataJpaTest: JPA 에 필요한 것(엔티티, 저장소, 메모리 DB)만 띄운다. 웹·서비스는 띄우지 않아 빠르다.
 *   테스트 메서드마다 끝나면 되돌린다(rollback) → 테스트끼리 데이터가 섞이지 않는다.
 */
@DataJpaTest
class PostRepositoryTest {

    @Autowired   // 테스트 클래스는 스프링이 만들지 않으므로 필드에 @Autowired 로 주입받는다
    PostRepository postRepository;

    @Test
    void 저장하면_번호와_작성시각이_생긴다() {
        // given: 준비
        Post post = new Post("첫 글", "내용", "hong");

        // when: 실행
        Post saved = postRepository.save(post);

        // then: 확인
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getViewCount()).isZero();
    }

    @Test
    void 제목에_검색어가_들어간_글만_찾는다() {
        postRepository.save(new Post("Spring Boot 입문", "내용", "hong"));
        postRepository.save(new Post("JPA 기초", "내용", "kim"));
        postRepository.save(new Post("Spring Data JPA", "내용", "hong"));

        Page<Post> page = postRepository.findByTitleContaining("Spring", PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).extracting(Post::getTitle)
                .containsExactlyInAnyOrder("Spring Boot 입문", "Spring Data JPA");
    }
}
```

- **`@Test`** 를 붙인 메서드 하나가 테스트 하나다. 한글 메서드 이름도 된다 (결과 화면에서 읽기 쉽다).
- **given(준비) - when(실행) - then(확인)** 순서로 쓰면 읽기 쉽다.
- **`assertThat(실제값).isEqualTo(기대값)`** - 기대와 다르면 테스트가 실패한다 (AssertJ).

### API 테스트 - MockMvc

<!-- file: board-ch09/src/test/java/com/example/board/api/PostApiControllerTest.java -->

```java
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
```

- **MockMvc** 는 서버를 진짜로 켜지 않고 요청을 흉내 내서 컨트롤러를 부른다.
- `perform(get(...))` 요청, `andExpect(status().isOk())` 상태 코드 확인, `jsonPath("$.title")` JSON 의 값 확인.
- 클래스에 `@Transactional` 을 붙이면 테스트마다 끝날 때 되돌린다. 테스트끼리 서로 영향을 주지 않는다.

### 테스트 실행

- IntelliJ: 테스트 클래스나 메서드 왼쪽의 **▶** → **실행**. 아래쪽에 초록 체크(성공) / 빨간 X(실패)가 보인다.
- 터미널: 모든 테스트를 한 번에.

**[PS]** `board-ch09` 폴더에서

```powershell
.\gradlew.bat test           # 모든 테스트 실행 (처음에는 Gradle 을 내려받느라 오래 걸린다)
```

<!-- run: board/gradle-test -->

```text
PS C:\study\spring-boot-basics\board-ch09> .\gradlew.bat test
> Task :compileJava UP-TO-DATE
> Task :processResources UP-TO-DATE
> Task :classes UP-TO-DATE
> Task :compileTestJava
> Task :processTestResources UP-TO-DATE
> Task :testClasses
... (테스트가 끝나며 찍는 서버 로그 몇 줄 생략) ...
> Task :test

BUILD SUCCESSFUL in 9s
5 actionable tasks: 2 executed, 3 up-to-date
Consider enabling configuration cache to speed up this build: https://docs.gradle.org/9.9.3/userguide/configuration_cache_enabling.html
```

`BUILD SUCCESSFUL` 이면 모두 통과다. 하나라도 실패하면 `FAILED` 와 함께 어느 테스트가 왜 실패했는지 나오고, 자세한 보고서는 `build/reports/tests/test/index.html` 에 생긴다.

> 테스트는 Docker DB 없이도 돈다 (H2). 서버를 켜 둔 채로 테스트해도 괜찮다.

## 9-7. 실습

1. `GET /api/posts/count` 로 오면 전체 글 수를 `{"count": 23}` 모양으로 돌려주는 API 를 만드시오. (`Map.of("count", ...)`)
2. 위 API 의 테스트를 `PostApiControllerTest` 에 더하고 `gradlew test` 로 확인하시오.
3. `PostRepositoryTest` 의 `isEqualTo(2)` 를 일부러 `3` 으로 바꾸고 테스트하면 어떤 메시지가 나오나? (확인 후 되돌린다)

## 정리

- API 컨트롤러는 `@RestController` + `@GetMapping` `@PostMapping` `@PutMapping` `@DeleteMapping`. 서비스는 화면과 함께 쓴다.
- API 오류는 `@RestControllerAdvice` 로 JSON 응답 (`{"detail": ...}`).
- springdoc 을 넣으면 `/docs` 에 API 문서와 시험 화면이 생긴다.
- 테스트: `@DataJpaTest` (저장소), `@SpringBootTest` + MockMvc (API), 테스트 DB 는 H2. `gradlew test` 로 모두 실행.

## 확인 문제

1. 화면용 컨트롤러가 있는데 API 컨트롤러를 따로 만드는 까닭은? 서비스는 왜 새로 만들지 않아도 되나?
2. 글 삭제에 성공했을 때 돌려주는 상태 코드는? 본문은?
3. `@RestControllerAdvice` 와 `@ControllerAdvice` 의 차이는?
4. 테스트에서 PostgreSQL 대신 H2 를 쓰면 좋은 점은?
5. MockMvc 테스트에서 `jsonPath("$.errors.title")` 은 응답 JSON 의 어디를 가리키나?
