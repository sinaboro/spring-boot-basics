# 부록 A. 확인 문제 풀이

## 1장

1. SSR 은 값이 채워진 **완성된 HTML**, CSR 은 **데이터(JSON)** 를 보낸다. CSR 에서는 브라우저의 자바스크립트가 화면을 만든다.
2. `src/main/resources/templates/admin/users.html`
3. 파일을 서버 없이 그냥 열 때(미리보기). 서버를 거치면 `${count}` 값으로 바뀐다.
4. Thymeleaf 가 `th:` 속성을 처리하면서 값으로 바꾸고 속성 자체는 지우기 때문이다.
5. 템플릿을 캐시하지 않고 요청마다 다시 읽는다. 공부·개발할 때는 false, 실제 서비스에서는 기본값 true(빠르다).

## 2장

1. `getAuthor()` 메서드 (record 라면 `author()`). 필드를 직접 읽지 않는다.
2. `${book.price}`
3. `/posts/7/edit`
4. `/posts?page=0&size=10`
5. `손님`
6. 같은 글을 여러 화면에서 쓸 때 한 곳만 고치면 된다. 언어별 파일(`messages_en.properties`)을 더해 여러 언어 화면을 낼 수 있다.

## 3장

1. `th:text`. 사용자가 쓴 글에 `<script>` 가 들어 있어도 글자로만 보여 주므로 XSS 를 막는다.
2. `<input type="checkbox">` - false 면 `checked` 속성이 빠진다.
3. true: `class="btn on"`, false: `class="btn"`
4. 감싸는 태그 없이 여러 태그를 함께 되풀이하거나 조건을 걸 때 (`<dl>` 안의 `<dt>`·`<dd>` 등).
5. `th:if` 가 먼저다. 조건이 거짓이면 태그째 사라지므로 `th:text` 는 처리되지 않는다.

## 4장

1. `th:each` 가 붙은 **태그 자체**가 되풀이되기 때문이다. `<table>` 에 붙이면 표가 여러 개 생긴다.
2. `stat.count`
3. 빈 목록도 th:if 에서는 **참**이라 글이 없어도 보인다. `th:if="${!#lists.isEmpty(posts)}"` 로 쓴다.
4. `th:if="${!a}"` (또는 `th:if="${not a}"`)
5. `<p th:case="*">...</p>`

## 5장

1. `th:text="${#numbers.formatInteger(price, 1, 'COMMA')} + '원'"`
2. `2026-12-03T14:05:09` 처럼 날짜와 시각 사이에 `T` 가 들어간 모양.
3. 앞은 "연-월-일 시(0~23):분". 뒤는 `mm` 이 **분**, `hh` 가 1~12시, `MM` 이 **월** 이라 뜻이 뒤죽박죽이 된다.
4. `#numbers.sequence(1, 10)` (또는 0 부터 세면 `sequence(0, 9)`)
5. `th:text="${#strings.abbreviate(post.title, 30)}"`

## 6장

1. `id="price" name="price" value="(price 값)"`
2. 화면을 그릴 때 **getter** 로 값을 읽고, 폼을 보낼 때 **setter** 로 값을 넣기 때문이다. record 에는 setter 가 없다.
3. redirect 하면 새 요청이 되어 사용자가 입력한 값과 오류 정보가 사라진다. 같은 요청 안에서 폼 화면을 다시 그려야 값과 오류를 보여 줄 수 있다.
4. 체크 상자를 하나도 고르지 않으면 브라우저가 그 이름을 보내지 않는다. `_tags` 가 오면 Spring 이 "칸은 있었는데 비었다" 로 알고 빈 목록(또는 false)을 넣는다.
5. 칸을 비워 보내면 `int` 에는 null 을 넣을 수 없어 형 변환 오류가 난다. `Integer` 는 null 이 들어오고 `@NotNull` 의 알기 쉬운 오류 글을 보여 줄 수 있다.

실습 2 (매개변수 순서): `BindingResult` 를 폼 객체 앞에 두면 Spring 이 "BindingResult 는 폼 객체 바로 뒤에 와야 한다" 는 `IllegalStateException` 을 내고 500 오류가 된다.

## 7장

1. insert: `<div><footer>…</footer></div>` (div 가 남는다). replace: `<footer>…</footer>` (div 가 사라진다).
2. header 조각의 매개변수 `menu` 에 넘기는 값. 같은 이름의 메뉴에 `active` 클래스가 붙는다.
3. 지금 템플릿 파일 안의 `<main>` 태그 (와 그 안의 모든 것).
4. 머리·메뉴·꼬리 같은 틀이 한 파일에만 있어서, 고칠 때 한 곳만 고치면 20개 화면이 함께 바뀐다. 화면 파일에는 내용만 있어 짧고 읽기 쉽다.
5. `<head>` 안에 조각의 `<head>` 가 또 들어가 HTML 구조가 망가진다. `th:replace` 를 써야 한다.

## 8장

1. IntelliJ 아래쪽 **실행 창**의 오류 로그. 템플릿 이름·줄 번호와 맨 아래 `Caused by:` 를 본다.
2. Model 에 `postForm` 이라는 객체가 없다는 뜻. 폼을 여는 GET 메서드에서 `model.addAttribute("postForm", new PostForm())` 을 하고, POST 메서드의 `@ModelAttribute` 이름이 템플릿과 같은지 확인한다.
3. `getTitle()` 메서드가 없는지(getter 를 만들지 않았는지), 또는 이름 오타를 의심한다.
4. 검색한 채로 쪽을 넘겨도 검색어가 유지되도록.
5. `3` (번호는 0 부터, 화면에는 +1 해서 보여 준다)
