# 7장. 프로젝트 1 - 게시판 CRUD 화면

## 학습 목표

- 글 목록·읽기·쓰기·고치기·지우기(CRUD) 화면을 만든다.
- `Pageable` 과 `Page` 로 목록을 쪽으로 나누고, 제목으로 검색한다.
- 하나의 폼 템플릿을 글쓰기와 고치기에 함께 쓴다 (`th:object`, `th:field`).
- POST 뒤 redirect(PRG)와 한 번만 보이는 알림(flash)을 쓴다.

## 7-1. 만들 화면과 주소

| 화면 | 주소 | 컨트롤러 메서드 | 템플릿 |
|---|---|---|---|
| 목록 | `GET /posts?page=0&keyword=` | `list` | `posts/list.html` |
| 읽기 | `GET /posts/{id}` | `detail` | `posts/detail.html` |
| 글쓰기 화면 / 저장 | `GET /posts/new` / `POST /posts` | `newForm` / `create` | `posts/form.html` |
| 고치기 화면 / 저장 | `GET /posts/{id}/edit` / `POST /posts/{id}/edit` | `editForm` / `edit` | `posts/form.html` |
| 지우기 | `POST /posts/{id}/delete` | `delete` | (목록으로 redirect) |

> HTML 폼은 **GET 과 POST 만** 보낼 수 있다. 그래서 화면용 주소는 고치기·지우기도 POST 로 받고, 주소 끝에 `/edit`, `/delete` 를 붙여 구별한다. PUT·DELETE 는 9장의 API 에서 쓴다.

![게시판 화면과 주소의 흐름 - 화면을 여는 것은 GET, 데이터를 바꾸는 것은 POST, POST 가 끝나면 redirect](../images/fig_crud_flow.png)

그림의 규칙 두 가지만 기억하면 컨트롤러가 쉽게 읽힌다. **① 화면을 여는 주소는 GET** (`/posts`, `/posts/{id}`, `/posts/new`, `/posts/{id}/edit`), **② 데이터를 바꾸는 주소는 POST 이고 끝나면 redirect** 한다 (저장 → 읽기 화면, 지우기 → 목록).

## 7-2. 컨트롤러

<!-- file: board-ch07/src/main/java/com/example/board/post/PostController.java -->

```java
package com.example.board.post;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 게시판 화면 컨트롤러 (7장).
 *   GET  /posts                 목록 (?page=0&keyword=스프링)
 *   GET  /posts/{id}            읽기
 *   GET  /posts/new             글쓰기 화면       POST /posts              등록
 *   GET  /posts/{id}/edit       고치기 화면       POST /posts/{id}/edit    고치기
 *   POST /posts/{id}/delete     지우기
 * HTML 폼은 GET 과 POST 만 보낼 수 있어서 고치기·지우기도 POST 로 받는다. (REST API 는 9장에서 PUT·DELETE)
 */
@Controller
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/posts";
    }

    // Pageable: ?page=번호&size=개수&sort=열,방향 을 받아 준다. 값이 없으면 @PageableDefault (10개씩, 번호 큰 것부터)
    @GetMapping("/posts")
    public String list(@RequestParam(required = false) String keyword,
                       @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
                       Model model) {
        Page<PostResponse> page = postService.list(keyword, pageable);
        model.addAttribute("page", page);       // 글 목록 + 전체 개수 + 지금 쪽 번호 ...
        model.addAttribute("keyword", keyword);
        return "posts/list";
    }

    @GetMapping("/posts/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("post", postService.read(id));
        return "posts/detail";
    }

    @GetMapping("/posts/new")
    public String newForm(Model model) {
        model.addAttribute("postForm", new PostForm());   // 빈 폼 객체 (th:object 에 연결)
        return "posts/form";
    }

    // @ModelAttribute: 폼에서 보낸 title=..&content=..&author=.. 를 PostForm 객체에 채워 준다
    @PostMapping("/posts")
    public String create(@ModelAttribute PostForm postForm, RedirectAttributes redirect) {
        Long id = postService.create(postForm);
        redirect.addFlashAttribute("message", "글을 등록했습니다.");   // 다음 화면에서 한 번만 보이는 알림
        return "redirect:/posts/" + id;   // PRG: 저장(POST) 뒤 읽기 화면으로 이동(Redirect)해서 보여 준다(GET)
    }

    @GetMapping("/posts/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("postId", id);
        model.addAttribute("postForm", postService.getForm(id));
        return "posts/form";   // 글쓰기와 같은 화면을 함께 쓴다 (postId 가 있으면 고치기)
    }

    @PostMapping("/posts/{id}/edit")
    public String edit(@PathVariable Long id, @ModelAttribute PostForm postForm, RedirectAttributes redirect) {
        postService.update(id, postForm);
        redirect.addFlashAttribute("message", "글을 고쳤습니다.");
        return "redirect:/posts/" + id;
    }

    @PostMapping("/posts/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        postService.delete(id);
        redirect.addFlashAttribute("message", id + "번 글을 지웠습니다.");
        return "redirect:/posts";
    }
}
```

## 7-3. 목록 - 쪽 나누기와 검색

글이 1000개라면 한 화면에 모두 보여 줄 수 없다. 10개씩 **쪽(page)** 으로 나눈다.

- 컨트롤러의 `Pageable` 매개변수는 주소의 `?page=1&size=10&sort=id,desc` 를 받아 준다. 값이 없으면 `@PageableDefault` 의 값(10개씩, 번호 큰 것부터)을 쓴다.
- 저장소에 `Pageable` 을 넘기면 SQL 에 "몇 개 건너뛰고(OFFSET) 몇 개만(LIMIT)" 과 `ORDER BY` 를 붙이고, 전체 개수를 세는 `count` 쿼리까지 실행해 **`Page`** 로 돌려준다. (PostgreSQL 로그에는 `offset ? rows fetch first ? rows only` 모양으로 찍힌다. LIMIT·OFFSET 과 같은 뜻이다)

![주소의 page 가 Pageable → SQL(offset) → Page → 화면의 쪽 번호로 이어진다. 쪽 번호는 0 부터](../images/fig_paging.png)

| `Page` 의 값 | 뜻 |
|---|---|
| `content` | 이번 쪽의 글 목록 |
| `number` | 지금 쪽 번호 (**0 부터** 시작) |
| `totalElements` / `totalPages` | 전체 글 수 / 전체 쪽 수 |
| `hasPrevious()` / `hasNext()` | 이전 / 다음 쪽이 있나 |

<!-- file: board-ch07/src/main/resources/templates/posts/list.html -->

```html
<!DOCTYPE html>
<!-- 글 목록 (7장): 검색, 표, 쪽 번호 -->
<html xmlns:th="http://www.thymeleaf.org">
<head th:replace="~{fragments/layout :: head('글 목록')}"></head>
<body>
<header th:replace="~{fragments/layout :: header}"></header>
<main>
    <div th:replace="~{fragments/layout :: flash}"></div>

    <div class="title-row">
        <h1>글 목록</h1>
        <!-- page.totalElements: 전체 글 수 (Page 객체가 알려 준다) -->
        <span class="muted">전체 <b th:text="${page.totalElements}">0</b>개</span>
    </div>

    <!-- 검색: GET 으로 보내므로 주소가 /posts?keyword=검색어 가 된다 -->
    <form th:action="@{/posts}" method="get" class="search">
        <input type="text" name="keyword" th:value="${keyword}" placeholder="제목으로 찾기">
        <button type="submit">찾기</button>
    </form>

    <table class="list">
        <thead><tr><th class="num">번호</th><th>제목</th><th class="who">글쓴이</th><th class="num">조회</th><th class="date">작성일</th></tr></thead>
        <tbody>
        <!-- page.content: 이번 쪽의 글들 (List<PostResponse>) -->
        <tr th:each="post : ${page.content}">
            <td class="num" th:text="${post.id}">1</td>
            <td><a th:href="@{/posts/{id}(id=${post.id})}" th:text="${post.title}">제목</a></td>
            <td class="who" th:text="${post.author}">hong</td>
            <td class="num" th:text="${post.viewCount}">0</td>
            <!-- #temporals.format: 날짜를 원하는 모양의 글자로 -->
            <td class="date" th:text="${#temporals.format(post.createdAt, 'yyyy-MM-dd HH:mm')}">2026-12-01</td>
        </tr>
        <tr th:if="${page.empty}"><td colspan="5" class="empty">글이 없습니다.</td></tr>
        </tbody>
    </table>

    <!-- 쪽 번호. page.number 는 0 부터 시작하므로 화면에는 +1 해서 보여 준다 -->
    <nav class="pager" th:if="${page.totalPages > 1}">
        <a th:if="${page.hasPrevious()}" th:href="@{/posts(page=${page.number - 1}, keyword=${keyword})}">‹ 이전</a>
        <a th:each="i : ${#numbers.sequence(0, page.totalPages - 1)}"
           th:href="@{/posts(page=${i}, keyword=${keyword})}" th:text="${i + 1}"
           th:classappend="${i == page.number} ? 'current'">1</a>
        <a th:if="${page.hasNext()}" th:href="@{/posts(page=${page.number + 1}, keyword=${keyword})}">다음 ›</a>
    </nav>

    <p class="actions"><a class="button" th:href="@{/posts/new}">글쓰기</a></p>
</main>
<footer th:replace="~{fragments/layout :: footer}"></footer>
</body>
</html>
```

`@{/posts(page=${i}, keyword=${keyword})}` 처럼 괄호 안에 값을 주면 `/posts?page=1&keyword=JPA` 처럼 물음표 값을 붙여 준다. 값이 `null` 이면 그 이름은 빠진다.

![글 목록 - 23개를 10개씩 3쪽으로 나눴다](../images/b7_list.png)

검색 칸에 `JPA` 를 넣고 **찾기** 를 누르면 제목에 JPA 가 들어간 글만 나온다.

![제목 검색 - 주소가 /posts?keyword=JPA 가 된다](../images/b7_search.png)

## 7-4. 읽기와 지우기

<!-- file: board-ch07/src/main/resources/templates/posts/detail.html -->

```html
<!DOCTYPE html>
<!-- 글 읽기 (7장) -->
<html xmlns:th="http://www.thymeleaf.org">
<head th:replace="~{fragments/layout :: head(${post.title})}"></head>
<body>
<header th:replace="~{fragments/layout :: header}"></header>
<main>
    <!-- 글을 쓰거나 고친 뒤 redirect 되어 왔다면 "저장했습니다" 알림이 한 번 보인다 (layout.html 의 flash 조각) -->
    <div th:replace="~{fragments/layout :: flash}"></div>

    <article class="post">
        <h1 th:text="${post.title}">제목</h1>
        <p class="meta">
            <span th:text="${post.author}">hong</span> ·
            <span th:text="${#temporals.format(post.createdAt, 'yyyy-MM-dd HH:mm')}">작성일</span> ·
            조회 <span th:text="${post.viewCount}">0</span>
            <!-- 고친 적이 있으면(작성 시각과 다르면) 고친 시각도 -->
            <span th:if="${post.updatedAt != post.createdAt}"
                  th:text="'· 고침 ' + ${#temporals.format(post.updatedAt, 'MM-dd HH:mm')}"></span>
        </p>
        <!-- th:text 는 < > 같은 글자를 그대로 글자로 보여 준다 (HTML 로 해석하지 않아 안전하다). 줄바꿈은 CSS(pre-line)로 -->
        <div class="content" th:text="${post.content}">내용</div>
    </article>

    <div class="actions">
        <a class="button light" th:href="@{/posts}">목록</a>
        <!-- @{/posts/{id}/edit(id=3)} → /posts/3/edit -->
        <a class="button" th:href="@{/posts/{id}/edit(id=${post.id})}">고치기</a>
        <!-- 지우기는 POST 폼으로 보낸다. onsubmit 의 confirm 이 "정말?" 을 묻고, 취소하면 보내지 않는다 -->
        <form th:action="@{/posts/{id}/delete(id=${post.id})}" method="post" onsubmit="return confirm('정말 지울까요?')">
            <button type="submit" class="danger">지우기</button>
        </form>
    </div>
</main>
<footer th:replace="~{fragments/layout :: footer}"></footer>
</body>
</html>
```

![글 읽기 - 위쪽 초록 띠가 flash 알림](../images/b7_detail.png)

**지우기**는 링크(GET)가 아니라 **POST 폼**이다. 지우기처럼 데이터를 바꾸는 일을 GET 으로 만들면, 검색 엔진의 로봇이나 브라우저의 미리 불러오기가 링크를 따라가기만 해도 글이 지워질 수 있다. **데이터를 바꾸는 요청은 POST(또는 PUT·DELETE)** 로 만든다.

## 7-5. 글쓰기·고치기 - 하나의 폼

<!-- file: board-ch07/src/main/resources/templates/posts/form.html -->

```html
<!DOCTYPE html>
<!-- 글쓰기·고치기 화면 (7장). postId 가 있으면 고치기, 없으면 글쓰기 -->
<html xmlns:th="http://www.thymeleaf.org">
<!-- 창 제목도 삼항 연산으로: postId 가 있으면(null 이 아니면) '글 고치기' -->
<head th:replace="~{fragments/layout :: head(${postId} ? '글 고치기' : '글쓰기')}"></head>
<body>
<header th:replace="~{fragments/layout :: header}"></header>
<main>
    <h1 th:text="${postId} ? '글 고치기' : '글쓰기'">글쓰기</h1>

    <!-- th:action 도 두 갈래: 고치기면 POST /posts/3/edit, 글쓰기면 POST /posts -->

    <!-- th:object: 이 폼과 짝이 되는 객체 (컨트롤러가 넣어 준 postForm)
         th:field="*{title}": 그 객체의 title 과 연결 → name="title", id="title", value="지금 값" 을 만들어 준다 -->
    <form th:action="${postId} ? @{/posts/{id}/edit(id=${postId})} : @{/posts}" th:object="${postForm}" method="post" class="form">
        <!-- label 의 for 와 입력 칸의 id 가 같으면, 글자를 눌러도 입력 칸으로 간다 (th:field 가 id="title" 을 만든다) -->
        <label for="title">제목</label>
        <input type="text" th:field="*{title}" placeholder="제목을 쓰세요">

        <label for="author">글쓴이</label>
        <!-- 고칠 때는 글쓴이를 바꾸지 못하게 readonly -->
        <input type="text" th:field="*{author}" th:readonly="${postId != null}" placeholder="이름">

        <label for="content">내용</label>
        <!-- textarea 도 th:field 로: 고칠 때는 지금 내용이 태그 안에 채워진다 -->
        <textarea th:field="*{content}" rows="10" placeholder="내용을 쓰세요"></textarea>

        <div class="actions">
            <!-- 취소: 고치기면 그 글 보기로, 글쓰기면 목록으로 돌아간다 -->
            <a class="button light" th:href="${postId} ? @{/posts/{id}(id=${postId})} : @{/posts}">취소</a>
            <button type="submit" th:text="${postId} ? '고치기' : '등록'">등록</button>
        </div>
    </form>
</main>
<footer th:replace="~{fragments/layout :: footer}"></footer>
</body>
</html>
```

- **`th:object="${postForm}"`** - 이 폼과 짝이 되는 객체. 컨트롤러가 `model.addAttribute("postForm", ...)` 로 넣어 준 것이다.
- **`th:field="*{title}"`** - `*{...}` 는 `th:object` 객체의 값. `name="title"`, `id="title"`, `value="지금 값"` 을 한꺼번에 만들어 준다. 그래서 고치기 화면에서는 원래 글이 칸에 채워져 있다.
- 글쓰기는 빈 `PostForm`, 고치기는 `postService.getForm(id)` 로 채운 `PostForm` 을 넘긴다. 템플릿은 `postId` 가 있는지로 둘을 구별한다.

![글쓰기 화면](../images/b7_form.png)

컨트롤러의 **`@ModelAttribute PostForm postForm`** 은 폼에서 온 `title=..&content=..&author=..` 를 `PostForm` 객체의 setter 로 채워 준다. 4장의 `@RequestParam` 을 칸마다 쓰는 것보다 간단하다.

## 7-6. PRG 와 flash 알림

저장하고 나면 **redirect** 로 읽기 화면에 보낸다 (4-5). 이 흐름을 **PRG(Post-Redirect-Get)** 라고 한다.

redirect 하면 새 요청이 시작되므로 `Model` 에 담은 값은 사라진다. "글을 등록했습니다" 같은 알림을 다음 화면에 넘기려면 **`RedirectAttributes.addFlashAttribute`** 를 쓴다. flash 값은 **다음 요청 한 번만** 모델에 들어가고 사라진다. 그래서 새로고침하면 알림 띠가 없어진다.

```java
redirect.addFlashAttribute("message", "글을 등록했습니다.");
return "redirect:/posts/" + id;
```

`fragments/layout.html` 의 `flash` 조각이 `${message}` 가 있을 때만 초록 띠를 그린다.

![flash 값은 redirect 너머 다음 화면에 딱 한 번 전해지고, 새로고침하면 사라진다](../images/fig_flash.png)

## 7-7. 연습용 데이터 - CommandLineRunner

목록의 쪽 나누기를 보려면 글이 많아야 한다. `DataInitializer` 가 서버가 켜질 때 글이 하나도 없으면 23개를 넣는다.

<!-- file: board-ch07/src/main/java/com/example/board/DataInitializer.java -->

```java
package com.example.board;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.board.post.Post;
import com.example.board.post.PostRepository;

/**
 * 연습용 글 넣기 (7장). 서버가 켜질 때 한 번 실행된다 (CommandLineRunner).
 * 글이 하나도 없을 때만 23개를 넣어서, 목록의 쪽 나누기(10개씩 3쪽)를 바로 볼 수 있게 한다.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final PostRepository postRepository;

    public DataInitializer(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Override
    public void run(String... args) {
        if (postRepository.count() > 0) {
            return;   // 이미 글이 있으면 아무것도 하지 않는다
        }
        // 제목 여덟 가지를 돌려 가며 쓴다
        String[] topics = {"Spring Boot 시작하기", "의존성 주입이란", "JPA 엔티티 만들기", "Thymeleaf 반복문",
                "PostgreSQL 을 Docker 로", "REST API 설계", "입력 검증", "트랜잭션 이야기"};
        for (int i = 1; i <= 23; i++) {
            // % (나머지): 0~7 을 되풀이 → topics[0], topics[1] ... topics[7], topics[0] ...
            String title = topics[(i - 1) % topics.length] + " (" + i + ")";
            String author = i % 3 == 0 ? "kim" : "hong";   // 3, 6, 9 ... 번째 글은 kim, 나머지는 hong
            postRepository.save(new Post(title, i + "번째 연습용 글입니다.\n여러 줄도 그대로 보입니다.", author));
        }
    }
}
```

`CommandLineRunner` 를 구현한 빈은 **서버 준비가 끝난 직후 한 번** `run` 이 실행된다.

## 7-8. 실습

1. 목록 표에 "고친 날" 열을 더하시오. 고친 적이 없으면(작성 시각과 같으면) `-` 를 보이게 하자.
2. 목록 한 쪽에 5개씩 보이게 바꾸시오. (`@PageableDefault(size = 5 ...)`) 주소에 `&size=20` 을 붙이면 어떻게 되나?
3. 글 읽기 화면에 "이전 글", "다음 글" 링크를 더해 보시오. (힌트: 저장소에 `findFirstByIdLessThanOrderByIdDesc(Long id)` 같은 쿼리 메서드)
4. 지금은 제목을 비워도 저장된다. 비우고 등록해 보시오. 그리고 없는 글 `/posts/999` 를 열어 보시오. 8장에서 이 두 문제를 고친다.

## 정리

- 화면용 CRUD 주소: 목록·읽기·글쓰기(GET 화면 + POST 저장)·고치기(GET + POST)·지우기(POST).
- `Pageable` 로 받아 `Page` 로 돌려받는다. 쪽 번호는 0 부터.
- 폼은 `th:object` + `th:field="*{필드}"`, 컨트롤러는 `@ModelAttribute` 로 받는다.
- POST 뒤에는 redirect(PRG), 알림은 `addFlashAttribute`.

## 확인 문제

1. `/posts?page=2` 는 몇 번째 쪽을 보여 주나? (한 쪽에 10개)
2. 지우기를 `<a href="/posts/3/delete">` 링크(GET)로 만들면 왜 위험한가?
3. `th:field="*{title}"` 이 만들어 주는 HTML 속성 세 가지는?
4. `model.addAttribute` 와 `redirect.addFlashAttribute` 의 차이는?
5. 고치기 화면에서 입력 칸에 원래 글이 채워져 있는 까닭은?
