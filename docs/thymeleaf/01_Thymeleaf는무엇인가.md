# 1장. Thymeleaf 는 무엇인가

## 학습 목표

- 서버 사이드 렌더링(SSR)과 클라이언트 사이드 렌더링(CSR)의 차이를 안다.
- 요청 → 컨트롤러 → 템플릿 → HTML 응답의 흐름을 그림으로 설명할 수 있다.
- Thymeleaf 가 `th:` 속성을 값으로 바꾸고 지운다는 것을 실제 HTML 로 확인한다.
- **내추럴 템플릿**의 뜻을 알고, 미리보기 글자를 왜 남겨 두는지 안다.

## 1-1. 화면은 누가 만드나

웹 화면(HTML)을 만드는 방법은 크게 두 가지다.

![서버가 HTML 을 다 만들어 보내는 방식(왼쪽)과, 서버는 JSON 만 주고 브라우저가 화면을 만드는 방식(오른쪽)](../images/fig_t_ssr.png)

- **서버 사이드 렌더링(SSR)** - 서버가 데이터를 채워 **완성된 HTML** 을 보낸다. 브라우저는 받은 그대로 보여 준다. Thymeleaf, JSP 가 이 방식이다.
- **클라이언트 사이드 렌더링(CSR)** - 서버는 **데이터(JSON)** 만 보낸다. 브라우저에서 돌아가는 자바스크립트(React, Vue 등)가 화면을 만든다. 본 과정 3·9장의 REST API 가 이쪽에 데이터를 준다.

둘 중 무엇이 더 좋다기보다 쓰임새가 다르다. SSR 은 **자바만 알아도 화면까지 만들 수 있고**, 화면이 처음부터 완성되어 오므로 단순한 관리 화면·게시판에 잘 맞는다. 본 과정의 게시판도 SSR(Thymeleaf)로 만든다.

## 1-2. 템플릿 엔진이 하는 일

**템플릿(template)** 은 "빈칸이 있는 HTML" 이다. **템플릿 엔진**은 그 빈칸에 값을 채워 완성된 HTML 을 만든다.

![템플릿 + Model 의 값 → Thymeleaf → 완성된 HTML. th:text 는 지워지고 값만 남는다](../images/fig_t_engine.png)

Thymeleaf 의 빈칸 표시는 **`th:` 로 시작하는 속성**이다. `<span th:text="${name}">김학생</span>` 은 "이 태그 안의 글을 Model 의 `name` 값으로 바꿔라" 라는 뜻이다. 그리면서 `th:text` 속성 자체는 지운다. 그래서 브라우저가 받는 HTML 에는 `th:` 가 하나도 남지 않는다.

## 1-3. 요청에서 화면까지

Spring MVC 에서 화면 하나가 만들어지는 과정을 따라가 보자.

![① 컨트롤러가 Model 에 값을 담고 템플릿 이름을 돌려준다 ② 그 이름으로 파일을 찾는다 ③ 값을 채운다 ④ HTML 응답](../images/fig_t_flow.png)

1. 브라우저가 `GET /hello` 를 보낸다. `@GetMapping("/hello")` 가 붙은 메서드가 불린다.
2. 메서드는 `Model` 에 값을 담고 **템플릿 이름** `"hello"` 를 돌려준다.
3. Spring 은 `classpath:/templates/` + `hello` + `.html`, 곧 `src/main/resources/templates/hello.html` 을 찾는다.
4. Thymeleaf 가 그 파일의 `th:` 속성을 Model 값으로 바꿔 HTML 을 완성하고, 그 HTML 이 응답으로 나간다.

템플릿을 찾는 앞뒤 글자(`prefix`, `suffix`)는 설정 파일에 적혀 있다. 기본값과 같지만 눈으로 보도록 일부러 적어 두었다.

<!-- file: thymeleaf-lab/src/main/resources/application.yml -->

```yaml
# Thymeleaf 실습 설정. 데이터베이스는 쓰지 않는다.
spring:
  application:
    name: thymeleaf-lab
  thymeleaf:
    cache: false            # 템플릿을 매번 새로 읽는다 → html 을 고치고 브라우저 새로고침만 하면 바로 보인다 (연습용)
    prefix: classpath:/templates/   # 템플릿을 찾는 폴더 (기본값. 일부러 적어 두었다)
    suffix: .html                   # 컨트롤러가 "expr" 을 돌려주면 templates/expr.html
  messages:
    basename: messages      # #{...} 메시지를 messages.properties 에서 찾는다 (2장)
  web:
    error:
      include-message: always   # 오류 화면에 오류 글(message)도 보여 준다 (8장 실수 모음용. 실제 서비스에서는 never)

server:
  port: 8080
```

| 설정 | 뜻 |
|---|---|
| `spring.thymeleaf.cache: false` | 템플릿을 읽어 둔 것(캐시)을 쓰지 않고 요청마다 다시 읽는다. **공부할 때는 false**, 실제 서비스에서는 기본값 true (빠르다) |
| `prefix`, `suffix` | 템플릿 이름 앞뒤에 붙일 글자. `"books/list"` → `classpath:/templates/books/list.html` |
| `spring.messages.basename` | `#{...}` 메시지를 찾을 파일 이름 (2장) |

## 1-4. 컨트롤러 - 값을 담고 이름을 돌려준다

1~5장의 연습 화면은 모두 `LabController` 하나에 있다. 메서드마다 하는 일은 **Model 에 값 담기 → 템플릿 이름 돌려주기** 두 가지뿐이다.

<!-- file: thymeleaf-lab/src/main/java/com/example/thymeleaf/lab/LabController.java -->

```java
package com.example.thymeleaf.lab;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.thymeleaf.book.BookStore;

/**
 * Thymeleaf 문법 연습 화면들 (1~5장). 장마다 메서드 하나, 템플릿 하나.
 * 메서드가 하는 일은 "Model 에 값 담기 → 템플릿 이름 돌려주기" 두 가지뿐이다.
 */
@Controller
public class LabController {

    private final BookStore bookStore;

    public LabController(BookStore bookStore) {
        this.bookStore = bookStore;
    }

    /** 첫 화면: 연습 화면으로 가는 링크 모음 */
    @GetMapping("/")
    public String index() {
        return "index";                              // Model 에 담을 것이 없으면 Model 매개변수를 안 써도 된다
    }

    /** 1장: 처음 만드는 Thymeleaf 화면 (내추럴 템플릿) */
    @GetMapping("/hello")
    public String hello(Model model) {
        model.addAttribute("name", "김자바");
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("count", bookStore.findAll().size());
        return "hello";                              // templates/hello.html
    }

    /** 2장: 표현식 ${} *{} #{} @{} ~{} */
    @GetMapping("/expr")
    public String expressions(Model model) {
        model.addAttribute("user", new User("hong", "홍길동", 27, null));   // 이메일은 일부러 null
        model.addAttribute("book", bookStore.findAll().get(0));
        model.addAttribute("bookId", 2);
        model.addAttribute("keyword", "스프링 부트");                      // 주소에 넣으면 알아서 %EC%8A%A4... 로 바뀐다
        return "expr";
    }

    /** 3장: 속성 바꾸기 th:text th:utext th:value th:classappend ... */
    @GetMapping("/attr")
    public String attributes(Model model) {
        model.addAttribute("plain", "<b>굵게</b> 쓴 글");
        model.addAttribute("script", "<script>alert('해킹')</script>안녕하세요");   // 사용자가 이런 글을 썼다면?
        model.addAttribute("books", bookStore.findAll());
        model.addAttribute("agree", true);
        model.addAttribute("level", "warning");                            // CSS 클래스 이름으로 쓸 값
        return "attr";
    }

    /** 4장: 반복과 조건 th:each th:if th:switch */
    @GetMapping("/loop")
    public String loops(Model model) {
        model.addAttribute("books", bookStore.findAll());
        model.addAttribute("empty", List.of());                            // 빈 목록
        Map<String, Integer> scores = new LinkedHashMap<>();               // 넣은 순서를 지키는 Map
        scores.put("국어", 90);
        scores.put("영어", 75);
        scores.put("수학", 58);
        model.addAttribute("scores", scores);
        model.addAttribute("role", "ADMIN");
        return "loop";
    }

    /** 5장: 유틸리티 객체 #strings #numbers #temporals #lists ... */
    @GetMapping("/util")
    public String utilities(Model model) {
        model.addAttribute("title", "  Spring Boot 와 Thymeleaf  ");       // 앞뒤 빈칸이 있는 글
        model.addAttribute("longText", "Thymeleaf 는 서버에서 HTML 을 만드는 템플릿 엔진입니다. 글이 길면 줄여서 보여 줍니다.");
        model.addAttribute("price", 1234567);
        model.addAttribute("rate", 0.0825);
        model.addAttribute("now", LocalDateTime.of(2026, 12, 3, 14, 5, 9));   // 화면이 늘 같게 시각을 정해 둔다
        model.addAttribute("books", bookStore.findAll());
        model.addAttribute("tags", List.of("자바", "스프링", "웹"));
        return "util";
    }

    /** 2장에서 쓰는 작은 record */
    public record User(String id, String name, int age, String email) {
    }
}
```

- `@Controller` - 메서드가 돌려주는 글자를 **템플릿 이름**으로 본다. (`@RestController` 는 그 글자를 그대로 응답 본문에 쓴다 - 본 과정 4장)
- `Model model` - 매개변수로 적어 두면 Spring 이 빈 Model 을 넣어 준다. `addAttribute("이름", 값)` 으로 담는다.
- `return "hello";` - `templates/hello.html` 을 그려라.

## 1-5. 첫 템플릿 hello.html

<!-- file: thymeleaf-lab/src/main/resources/templates/hello.html -->

```html
<!DOCTYPE html>
<!--
  1장: 처음 만드는 Thymeleaf 템플릿.
  보통 HTML 에 th: 속성만 더했다. 이 파일을 탐색기에서 더블 클릭해 브라우저로 열어도 "미리보기 글자" 로 잘 보인다.
  (그래서 "내추럴 템플릿" 이라 한다) 서버를 거쳐 열면 th: 속성의 값으로 바뀐다.
  일부러 조각(fragment)과 CSS 파일을 쓰지 않고 <style> 을 안에 두었다 → 파일만 열어도 모양이 같다.
-->
<html lang="ko" xmlns:th="http://www.thymeleaf.org">   <!-- xmlns:th: IntelliJ 가 th: 속성을 알아보고 자동 완성해 준다 -->
<head>
    <meta charset="UTF-8">
    <title>첫 Thymeleaf 화면</title>
    <style>
        body { font-family: "Malgun Gothic", sans-serif; background: #f5f6f8; margin: 0; padding: 32px; }
        .card { max-width: 560px; margin: auto; background: #fff; padding: 24px 30px; border-radius: 10px;
                box-shadow: 0 1px 4px rgba(0,0,0,.1); border-top: 6px solid #6db33f; }
        b { color: #1d6b0b; }
    </style>
</head>
<body>
<div class="card">
    <!-- th:text: 태그 안의 글(김학생)을 Model 의 name 값으로 바꾼다 -->
    <h1>안녕하세요, <span th:text="${name}">김학생</span> 님!</h1>

    <!-- #{welcome(${name})}: messages.properties 의 welcome=어서 오세요, {0} 님! 에서 {0} 자리에 name 을 넣는다 -->
    <p th:text="#{welcome(${name})}">어서 오세요, 손님 님!</p>

    <!-- 값이 숫자·날짜여도 글자로 바꿔 넣는다 -->
    <p>오늘은 <b th:text="${today}">2000-01-01</b> 입니다.</p>
    <p>책방에는 책이 <b th:text="${count}">0</b>권 있습니다.</p>

    <!-- @{/books}: 앱 안의 주소. th:href 가 있으면 서버에서는 href 대신 이것을 쓴다 -->
    <p><a href="books.html" th:href="@{/books}">책 목록 보러 가기 →</a></p>
</div>
</body>
</html>
```

서버를 켜고 http://localhost:8080/hello 를 연다.

![/hello - Model 의 값(김자바, 오늘 날짜, 책 5권)이 채워졌다](../images/t1_hello.png)

템플릿의 `김학생`, `2000-01-01`, `0` 은 사라지고 Model 의 값이 들어갔다. 브라우저가 실제로 받은 HTML 을 확인해 보자. 브라우저에서 **마우스 오른쪽 → 페이지 소스 보기**(Ctrl+U)를 해도 되고, 터미널에서 curl 로 받아 봐도 된다.

**[PS]**

```powershell
chcp 65001                              # 터미널 글자판을 UTF-8 로 (한글이 깨지지 않게)
curl.exe http://localhost:8080/hello    # 서버가 보낸 HTML 을 그대로 찍는다
```

<!-- run: tlab/curl-hello -->

```text
PS C:\study\spring-boot-basics> chcp 65001
Active code page: 65001
PS C:\study\spring-boot-basics> curl.exe http://localhost:8080/hello
<!DOCTYPE html>
<!--
  1장: 처음 만드는 Thymeleaf 템플릿.
  보통 HTML 에 th: 속성만 더했다. 이 파일을 탐색기에서 더블 클릭해 브라우저로 열어도 "미리보기 글자" 로 잘 보인다.
  (그래서 "내추럴 템플릿" 이라 한다) 서버를 거쳐 열면 th: 속성의 값으로 바뀐다.
  일부러 조각(fragment)과 CSS 파일을 쓰지 않고 <style> 을 안에 두었다 → 파일만 열어도 모양이 같다.
-->
<html lang="ko">   <!-- xmlns:th: IntelliJ 가 th: 속성을 알아보고 자동 완성해 준다 -->
<head>
    <meta charset="UTF-8">
    <title>첫 Thymeleaf 화면</title>
    <style>
        body { font-family: "Malgun Gothic", sans-serif; background: #f5f6f8; margin: 0; padding: 32px; }
        .card { max-width: 560px; margin: auto; background: #fff; padding: 24px 30px; border-radius: 10px;
                box-shadow: 0 1px 4px rgba(0,0,0,.1); border-top: 6px solid #6db33f; }
        b { color: #1d6b0b; }
    </style>
</head>
<body>
<div class="card">
    <!-- th:text: 태그 안의 글(김학생)을 Model 의 name 값으로 바꾼다 -->
    <h1>안녕하세요, <span>김자바</span> 님!</h1>

    <!-- #{welcome(${name})}: messages.properties 의 welcome=어서 오세요, {0} 님! 에서 {0} 자리에 name 을 넣는다 -->
    <p>어서 오세요, 김자바 님!</p>

    <!-- 값이 숫자·날짜여도 글자로 바꿔 넣는다 -->
    <p>오늘은 <b>2026-12-03</b> 입니다.</p>
    <p>책방에는 책이 <b>5</b>권 있습니다.</p>

    <!-- @{/books}: 앱 안의 주소. th:href 가 있으면 서버에서는 href 대신 이것을 쓴다 -->
    <p><a href="/books">책 목록 보러 가기 →</a></p>
</div>
</body>
</html>
```

`th:text`, `th:href` 같은 속성이 **하나도 남지 않았다.** 그리고 `href="books.html"` 은 `th:href` 의 값 `/books` 로 바뀌었다. 브라우저는 Thymeleaf 를 전혀 모른다. 그냥 완성된 HTML 을 받을 뿐이다.

> **HTML 주석은 그대로 나간다.** 결과에 `<!-- th:text: ... -->` 같은 주석이 보인다. 화면에는 안 보이지만 "페이지 소스 보기" 로는 누구나 읽을 수 있으므로, 비밀번호나 내부 정보를 HTML 주석에 적으면 안 된다. 서버에만 남기고 싶은 주석은 `<!--/* 이렇게 */-->` 로 쓰면 Thymeleaf 가 지운다.

## 1-6. 내추럴 템플릿 - 파일만 열어도 보인다

이번에는 서버를 거치지 않고 **파일을 그냥** 열어 보자. 탐색기에서 `thymeleaf-lab\src\main\resources\templates\hello.html` 을 더블 클릭하면 브라우저가 파일을 연다.

![같은 hello.html 을 파일로 연 화면 - th: 속성은 무시되고 미리보기 글자가 보인다](../images/t1_hello_file.png)

브라우저는 `th:text` 를 모르는 속성이라 무시하고, 태그 안의 **미리보기 글자**(김학생, 2000-01-01)를 보여 준다. 이처럼 **서버 없이 열어도 그럴듯한 화면이 되는 템플릿**을 **내추럴 템플릿(natural template)** 이라 한다. 디자이너가 만든 HTML 에 `th:` 속성만 더하면 되고, 화면 모양을 서버 없이 확인할 수 있는 것이 Thymeleaf 의 장점이다.

| | 파일로 열면 | 서버(`/hello`)로 열면 |
|---|---|---|
| `<span th:text="${name}">김학생</span>` | 김학생 | 김자바 |
| `<a href="books.html" th:href="@{/books}">` | `books.html` 로 가는 링크 | `/books` 로 가는 링크 |
| `th:` 속성 | 브라우저가 무시 | Thymeleaf 가 처리하고 지움 |

> 그래서 미리보기 글자는 **비워 두지 말고 그럴듯한 값**을 넣어 두는 것이 좋다. 어차피 서버에서는 바뀌므로 무엇을 넣어도 결과는 같다.

## 1-7. 템플릿 파일의 규칙

- 위치는 `src/main/resources/templates` 아래. 폴더를 나눠도 된다 (`books/list.html` → 이름 `"books/list"`).
- 맨 위 `<html xmlns:th="http://www.thymeleaf.org">` 는 **IntelliJ 가 `th:` 속성을 알아보게** 하는 표시다. 없어도 동작은 하지만 자동 완성과 오류 표시가 안 된다.
- Thymeleaf 는 HTML 을 꼼꼼히 읽는다. `<input>` 같은 빈 태그는 괜찮지만, **여는 태그와 닫는 태그의 짝이 틀리면** 오류가 난다 (8장).
- CSS·그림 같은 파일은 `templates` 가 아니라 `static` 폴더에 둔다. `static/css/lab.css` → 주소 `/css/lab.css`.

## 1-8. 실습

1. `LabController.hello()` 에 `model.addAttribute("hobby", "독서");` 를 더하고, `hello.html` 에 `<p>취미: <b th:text="${hobby}">취미</b></p>` 를 넣어 보시오. (Java 를 고쳤으니 서버를 다시 켠다)
2. `hello.html` 의 미리보기 글자 `김학생` 을 `아무개` 로 바꾸고 Ctrl+F9 → 새로고침. 서버 화면은 바뀌나? 파일로 열면?
3. `return "hello";` 를 `return "helo";` 로 틀리게 쓰면 브라우저에 무엇이 보이나? (8장에서 자세히)

## 정리

- Thymeleaf 는 서버에서 HTML 을 완성하는 **템플릿 엔진**이다 (SSR).
- 컨트롤러: `Model` 에 값을 담고 **템플릿 이름**을 돌려준다 → `templates/이름.html`.
- `th:` 속성은 값으로 바뀐 뒤 지워진다. 브라우저는 완성된 HTML 만 받는다.
- 미리보기 글자가 있는 **내추럴 템플릿**이라 파일만 열어도 모양을 볼 수 있다.

## 확인 문제

1. SSR 과 CSR 에서 서버가 보내는 것은 각각 무엇인가?
2. 컨트롤러가 `"admin/users"` 를 돌려주면 어떤 파일을 쓰나?
3. `<b th:text="${count}">0</b>` 에서 `0` 은 언제 보이나?
4. 브라우저가 받은 HTML 에 `th:text` 가 남아 있지 않은 까닭은?
5. `spring.thymeleaf.cache: false` 는 무엇을 하며, 실제 서비스에서는 어떻게 두나?
