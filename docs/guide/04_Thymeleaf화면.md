# 4장. Thymeleaf 로 화면 만들기

## 학습 목표

- `@Controller` 와 `@RestController` 의 차이를 안다.
- 컨트롤러가 `Model` 에 담은 값을 Thymeleaf 템플릿에서 꺼내 HTML 을 만든다.
- `th:text` `th:each` `th:if` `th:href` 와 `@{...}` `${...}` 를 쓴다.
- 폼으로 값을 받고, 저장한 뒤 `redirect:` 로 다른 주소로 보낸다.
- 여러 화면이 함께 쓰는 머리·꼬리를 조각(fragment)으로 나눈다.

## 4-1. 서버가 HTML 을 만든다

3장의 API 는 JSON 을 돌려주었다. 이번에는 **서버가 HTML 화면을 만들어** 돌려준다. 이렇게 서버가 화면을 그려 보내는 방식을 **서버 사이드 렌더링(SSR)** 이라 하고, Spring Boot 에서는 **Thymeleaf** (타임리프) 템플릿을 많이 쓴다.

![@Controller 는 템플릿 이름을 돌려주고, Thymeleaf 가 Model 의 값을 채워 HTML 을 만든다](../images/fig_mvc.png)

| | `@RestController` (3장) | `@Controller` (4장) |
|---|---|---|
| 메서드가 돌려주는 것 | 응답 본문 그 자체 (글자, 객체→JSON) | **템플릿 이름** (`"menus/list"`) |
| 결과 | JSON | `templates/menus/list.html` 을 그린 HTML |
| 쓰는 곳 | 앱·프론트엔드가 부르는 API | 사람이 브라우저로 보는 화면 |

## 4-2. 컨트롤러 - Model 에 값을 담는다

<!-- file: hello/src/main/java/com/example/hello/menu/MenuPageController.java -->

```java
package com.example.hello.menu;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 메뉴 화면 (4장). 3장의 API 와 같은 MenuStore 를 쓰고, JSON 대신 HTML 화면을 돌려준다.
 * @Controller: 메서드가 돌려준 문자열을 "템플릿 이름" 으로 보고
 *              src/main/resources/templates/그이름.html 을 찾아 그린다.
 */
@Controller
public class MenuPageController {

    private final MenuStore menuStore;

    public MenuPageController(MenuStore menuStore) {
        this.menuStore = menuStore;
    }

    @GetMapping("/menus")
    public String list(Model model) {
        model.addAttribute("menus", menuStore.findAll()); // 템플릿에서 ${menus} 로 꺼내 쓴다
        return "menus/list";                               // templates/menus/list.html
    }

    @GetMapping("/menus/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("menu", menuStore.findById(id).orElse(null)); // 없으면 null → 템플릿의 th:if 가 처리
        return "menus/detail";
    }

    // 폼에서 보낸 값(name=..&price=..)이 @RequestParam 으로 들어온다
    @PostMapping("/menus")
    public String create(@RequestParam String name, @RequestParam int price) {
        menuStore.save(name, price);
        return "redirect:/menus"; // 저장한 뒤에는 목록 주소로 "다시 가라" 고 응답한다 (새로고침해도 두 번 저장되지 않게)
    }
}
```

`Model` 은 컨트롤러가 템플릿에 넘겨줄 값을 담는 상자다. `model.addAttribute("menus", 목록)` 으로 담으면 템플릿에서 `${menus}` 로 꺼낸다.

## 4-3. 템플릿 - 목록 화면

템플릿은 `src/main/resources/templates` 아래에 둔다. 컨트롤러가 `"menus/list"` 를 돌려주면 `templates/menus/list.html` 을 쓴다.

<!-- file: hello/src/main/resources/templates/menus/list.html -->

```html
<!DOCTYPE html>
<!-- 메뉴 목록 화면 (4장). xmlns:th 를 적어 두면 IntelliJ 가 th: 속성을 알아보고 자동 완성해 준다 -->
<html xmlns:th="http://www.thymeleaf.org">
<head th:replace="~{fragments/layout :: head('메뉴 목록')}"></head>
<body>
<header th:replace="~{fragments/layout :: header}"></header>

<main>
    <h1>메뉴 목록</h1>
    <!-- th:text: 태그 안의 글을 값으로 바꾼다. ${#lists.size(...)} 는 Thymeleaf 가 주는 도움 기능 -->
    <p class="muted">모두 <b th:text="${#lists.size(menus)}">0</b>개</p>

    <table>
        <thead><tr><th>번호</th><th>이름</th><th>가격</th></tr></thead>
        <tbody>
        <!-- th:each: 목록의 원소 수만큼 이 <tr> 을 되풀이한다. menu 에 하나씩 들어온다 -->
        <tr th:each="menu : ${menus}">
            <td th:text="${menu.id}">1</td>
            <!-- @{/menus/{id}(id=${menu.id})} → /menus/1 처럼 주소 안의 {id} 를 채운다 -->
            <td><a th:href="@{/menus/{id}(id=${menu.id})}" th:text="${menu.name}">아메리카노</a></td>
            <!-- #numbers.formatInteger: 3000 → 3,000 처럼 세 자리마다 쉼표 -->
            <td th:text="${#numbers.formatInteger(menu.price, 1, 'COMMA')} + '원'">3,000원</td>
        </tr>
        </tbody>
    </table>
    <!-- th:if: 조건이 참일 때만 이 태그를 그린다 -->
    <p th:if="${#lists.isEmpty(menus)}">등록된 메뉴가 없습니다.</p>

    <h2>새 메뉴 등록</h2>
    <!-- method="post" → MenuPageController 의 @PostMapping("/menus") 로 간다. 입력 칸의 name 이 @RequestParam 이름 -->
    <form th:action="@{/menus}" method="post" class="inline-form">
        <input type="text" name="name" placeholder="이름 (예: 카푸치노)" required>
        <input type="number" name="price" placeholder="가격" min="0" step="100" required>
        <button type="submit">등록</button>
    </form>
</main>

<footer th:replace="~{fragments/layout :: footer}"></footer>
</body>
</html>
```

서버를 다시 시작하고 http://localhost:8080/menus 를 열어 보자.

![메뉴 목록 화면 - th:each 가 메뉴 수만큼 줄을 만들었다](../images/h4_list.png)

![템플릿 + Model 의 값 → Thymeleaf → 완성된 HTML. th: 속성은 값으로 바뀌고 지워진다](../images/fig_t_engine.png)

Thymeleaf 는 **보통의 HTML 에 `th:` 속성을 더한** 모양이다. 서버가 그릴 때 `th:` 속성의 값으로 바꿔치기하고, `th:` 속성은 지운다. 그래서 `<td th:text="${menu.id}">1</td>` 의 `1` 은 미리보기용 글자일 뿐, 실제로는 메뉴 번호로 바뀐다.

![Thymeleaf 표현식 다섯 가지 - 기호마다 값을 가져오는 곳이 다르다](../images/fig_t_expr.png)

| 문법 | 뜻 | 예 |
|---|---|---|
| `${...}` | Model 의 값 꺼내기 | `${menu.name}` → `menu.name()` (record) 또는 `getName()` 을 부른다 |
| `@{...}` | 앱 안의 주소 만들기 | `@{/menus/{id}(id=${menu.id})}` → `/menus/3` |
| `th:text` | 태그 안의 글을 바꾼다 | `<b th:text="${count}">0</b>` |
| `th:each` | 되풀이 | `th:each="menu : ${menus}"` |
| `th:if` / `th:unless` | 조건이 참 / 거짓일 때만 그리기 | `th:if="${#lists.isEmpty(menus)}"` |
| `th:href` `th:action` | 링크 주소 / 폼 보낼 주소 | `th:href="@{/menus}"` |
| `#numbers` `#lists` `#temporals` | 도움 기능 (숫자 모양, 목록 크기, 날짜 모양) | `#numbers.formatInteger(3000, 1, 'COMMA')` → `3,000` |

> **th:text 는 안전하다.** 값에 `<script>` 같은 글이 들어 있어도 HTML 로 해석하지 않고 글자 그대로 보여 준다. 사용자가 쓴 글을 보여 줄 때 늘 `th:text` 를 쓴다.

## 4-4. 상세 화면과 조건

<!-- file: hello/src/main/resources/templates/menus/detail.html -->

```html
<!DOCTYPE html>
<!-- 메뉴 한 개 화면 (4장). 메뉴가 없으면(null) 안내 글을 보여 준다 -->
<html xmlns:th="http://www.thymeleaf.org">
<!-- th:replace: 이 태그를 fragments/layout.html 의 head 조각으로 바꾼다. '메뉴 보기' 는 창 제목 -->
<head th:replace="~{fragments/layout :: head('메뉴 보기')}"></head>
<body>
<header th:replace="~{fragments/layout :: header}"></header>   <!-- 공통 머리 메뉴 -->

<main>
    <!-- th:if / th:unless: 조건이 참일 때 / 거짓일 때만 그린다 -->
    <div th:if="${menu != null}" class="card">
        <h1 th:text="${menu.name}">아메리카노</h1>   <!-- ${menu.name}: Model 의 menu 에서 name() 을 꺼낸다 -->
        <p>가격: <b th:text="${#numbers.formatInteger(menu.price, 1, 'COMMA')} + '원'">3,000원</b></p>
        <!-- 삼항 연산: 조건 ? 참일 때 : 거짓일 때 -->
        <p th:text="${menu.price >= 4000} ? '조금 비싼 메뉴예요' : '부담 없는 메뉴예요'">설명</p>
    </div>
    <p th:unless="${menu != null}" class="error">그런 메뉴가 없습니다.</p>

    <p><a th:href="@{/menus}">← 목록으로</a></p>   <!-- @{/menus}: 앱 안의 주소 /menus 를 만든다 -->
</main>

<footer th:replace="~{fragments/layout :: footer}"></footer>
</body>
</html>
```

목록에서 메뉴 이름을 누르면 `/menus/1` 처럼 이동한다. `/menus/99` 처럼 없는 번호를 열면 `th:unless` 쪽의 안내가 보인다.

![메뉴 보기 화면 - 가격에 따라 다른 설명이 나온다](../images/h4_detail.png)

## 4-5. 폼 보내기와 redirect

목록 화면 아래의 폼을 다시 보자.

```html
<form th:action="@{/menus}" method="post">
    <input type="text" name="name" ...>
    <input type="number" name="price" ...>
```

**등록** 을 누르면 브라우저가 `POST /menus` 요청을 보낸다. 본문에는 `name=카푸치노&price=4500` 처럼 입력 칸의 **name** 과 값이 들어 있다. 컨트롤러의 `@RequestParam String name`, `@RequestParam int price` 가 이 값을 받는다.

저장한 뒤 `"redirect:/menus"` 를 돌려주면, 서버는 HTML 대신 "**`/menus` 로 다시 가라**" 는 응답(302)을 보낸다. 브라우저는 곧바로 `GET /menus` 를 요청해서 새 목록을 보여 준다.

![POST 후 redirect - 새로고침해도 다시 저장되지 않는다](../images/fig_prg.png)

> redirect 를 쓰지 않고 POST 의 응답으로 바로 목록 화면을 그려 보내면, 사용자가 **새로고침(F5)** 할 때 브라우저가 POST 를 다시 보내 **같은 메뉴가 두 번** 저장된다. "POST 다음에는 redirect" 는 꼭 지키는 규칙이다 (PRG 패턴, 7장).

## 4-6. 화면 조각 나누기 - fragment

모든 화면에 같은 머리(header)와 꼬리(footer)가 있다. 화면마다 똑같이 쓰지 않고 **한 파일에 조각으로** 만들어 끼워 넣는다.

<!-- file: hello/src/main/resources/templates/fragments/layout.html -->

```html
<!DOCTYPE html>
<!-- 여러 화면이 함께 쓰는 조각(fragment) 모음 (4장). th:fragment 로 이름을 붙이고, 다른 화면에서 th:replace 로 끼워 넣는다 -->
<html xmlns:th="http://www.thymeleaf.org">
<!-- head(title): 괄호 안 title 은 쓰는 쪽이 넘겨주는 값. th:replace="~{fragments/layout :: head('메뉴 목록')}" -->
<head th:fragment="head(title)">
    <meta charset="UTF-8">   <!-- 한글이 깨지지 않도록 글자판을 UTF-8 로 -->
    <title th:text="${title} + ' - 카페 메뉴'">제목</title>
    <link rel="stylesheet" th:href="@{/css/style.css}">  <!-- @{...}: 앱의 주소를 만들어 준다 (static/css/style.css) -->
</head>
<body>
<!-- 모든 화면 위쪽의 초록 띠. 메뉴를 더하려면 여기 한 곳만 고치면 된다 -->
<header th:fragment="header">
    <a class="logo" th:href="@{/menus}">☕ 카페 메뉴</a>
    <nav><a th:href="@{/menus}">메뉴 목록</a> <a th:href="@{/api/menus}">JSON 보기</a></nav>
</header>
<footer th:fragment="footer">Spring Boot 기초 · 4장 Thymeleaf 예제</footer>
</body>
</html>
```

쓰는 쪽에서는 `th:replace="~{파일 :: 조각이름}"` 으로 그 자리를 조각으로 바꾼다.

```html
<head th:replace="~{fragments/layout :: head('메뉴 목록')}"></head>   <!-- 괄호 안은 조각에 넘기는 값 -->
<header th:replace="~{fragments/layout :: header}"></header>
```

CSS 같은 파일은 `src/main/resources/static` 에 둔다. `static/css/style.css` 는 주소 `/css/style.css` 로 그대로 내려간다.

![th:insert 는 내 태그 안에 조각을 넣고, th:replace 는 내 태그를 조각으로 바꾼다. 보통 th:replace 를 쓴다](../images/fig_t_insert_replace.png)

> **더 깊이 공부하려면 - Thymeleaf 보충 교안** 이 장은 게시판을 만드는 데 꼭 필요한 문법만 다뤘다. 저장소의 **`thymeleaf-lab`** 프로젝트와 **Thymeleaf 교안**(`docs/SpringBoot_Thymeleaf_교안.pdf`, 웹 교안 첫 화면의 "보충 교안")에서 표현식 다섯 가지, `th:each` 상태 변수, `#numbers`·`#temporals`, 폼 `th:object`/`th:field` 와 검증 오류, 레이아웃, 자주 하는 실수를 화면과 함께 하나씩 익힐 수 있다. 7·8장(게시판 폼·검증)을 하기 전에 보충 교안 1~6장을 보면 좋다.

## 4-7. 실습

1. 목록 표에 "구분" 열을 더해, 가격이 4000원 이상이면 `프리미엄`, 아니면 `기본` 을 보이게 하시오. (`th:text="${조건} ? '...' : '...'"`)
2. 상세 화면에 "같은 가격의 메뉴" 를 찾는 링크를 더하시오. 3장의 검색 API 주소를 `th:href` 로 만들어 보자. (`@{/api/menus/search(keyword=${menu.name})}`)
3. 폼에서 가격을 비우고 등록하면 어떻게 되나? 화면의 `required` 를 지우고 다시 해 보면? (8장에서 서버 쪽 검증을 배운다)

## 정리

- `@Controller` 메서드는 템플릿 이름을 돌려주고, `Model` 에 담은 값은 템플릿에서 `${이름}` 으로 꺼낸다.
- Thymeleaf: `th:text` `th:each` `th:if` `th:href` `th:action`, 주소는 `@{...}`.
- 폼은 `name` 속성의 이름으로 값이 간다. 저장(POST) 뒤에는 `redirect:` 로 보낸다.
- 공통 부분은 `th:fragment` 로 만들고 `th:replace` 로 끼운다. 정적 파일은 `static/`.

## 확인 문제

1. `@Controller` 메서드가 `"posts/list"` 를 돌려주면 어떤 파일을 쓰나?
2. `<span th:text="${user.name}">홍길동</span>` 에서 `홍길동` 은 언제 보이나?
3. `menus` 목록의 각 원소를 `<li>` 로 그리는 Thymeleaf 코드를 쓰시오.
4. 저장한 뒤 화면을 바로 그리지 않고 `redirect:` 하는 까닭은?
5. `static/img/logo.png` 파일은 어떤 주소로 열 수 있나?
