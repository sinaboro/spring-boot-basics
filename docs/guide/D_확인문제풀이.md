# 부록 D. 확인 문제와 실습 풀이

## 1장

1. Spring Boot 의 웹 스타터에 톰캣이 **내장**되어 있어서 `main` 을 실행하면 함께 켜지기 때문이다.
2. 프로젝트에서 쓸 **라이브러리(의존성)**. Gradle 이 읽고 내려받는다.
3. 동작하지 않는다. 스프링은 `@SpringBootApplication` 이 있는 패키지(`com.example.hello`)와 **그 아래**만 찾는다. `com.example.hello.controller` 라면 동작한다.
4. JSON `{"a":1}`
5. 서버 다시 시작 (↻).

**1-8 실습 풀이** (`HelloController` 에 더한다)

```java
@GetMapping("/bye")
public String bye() {
    return "안녕히 가세요!";
}

@GetMapping("/me")
public Map<String, Object> me() {
    return Map.of("name", "홍길동", "age", 20);
}
```

3번: `server.port: 9090` 이면 주소가 `http://localhost:9090/hello` 가 된다.

## 2장

1. 필요한 객체를 내가 `new` 하지 않고 스프링(컨테이너)이 만들어 넣어 주는 것.
2. 하는 일은 같다(둘 다 빈 등록). `@Service` 는 "업무 로직" 이라는 역할을 이름으로 드러낸다.
3. 한 번 주입된 뒤 바뀌지 않게 하려고. 실수로 다른 객체를 넣는 일을 컴파일러가 막아 준다.
4. 기본값 `10`.
5. **하나.** 빈은 기본적으로 하나만 만들어 여러 곳에 같은 객체를 넣어 준다 (싱글톤).

**2-6 실습 풀이**

```java
@Component
public class Greeter {
    public String greet(String name) {
        return "반갑습니다, " + name + "님";
    }
}
```

```java
// DiController: 생성자에 Greeter 를 더한다
public DiController(ReportService reportService, Greeter greeter) {
    this.reportService = reportService;
    this.greeter = greeter;
}

@GetMapping("/di/greet")
public String greet(@RequestParam String name) {
    return greeter.greet(name);
}
```

## 3장

1. `DELETE /api/posts/3`
2. `@PathVariable` / `@RequestParam`
3. `201 Created`
4. `415 Unsupported Media Type` (서버가 본문이 JSON 인지 모른다)
5. PowerShell 의 `Invoke-WebRequest` 가 실행되어 옵션(`-i`, `-X` ...)이 맞지 않는다는 오류가 나거나 다른 모양으로 나온다.

**3-5 실습 풀이**

```java
// MenuStore
public List<Menu> findCheaperThan(int max) {
    return menus.stream().filter(m -> m.price() <= max).toList();
}

// MenuApiController
@GetMapping("/cheap")
public List<Menu> cheap(@RequestParam int max) {
    return menuStore.findCheaperThan(max);
}
```

3번: `400 Bad Request`. `abc` 를 `Long` 으로 바꿀 수 없어서 요청이 잘못됐다고 본다.

## 4장

1. `src/main/resources/templates/posts/list.html`
2. 서버를 거치지 않고 HTML 파일을 그대로 열었을 때만 (미리보기). 서버가 그리면 `user.name` 의 값으로 바뀐다.
3. `<ul><li th:each="menu : ${menus}" th:text="${menu.name}">메뉴</li></ul>`
4. 새로고침할 때 POST 가 다시 보내져 같은 데이터가 두 번 저장되는 것을 막으려고 (PRG).
5. `http://localhost:8080/img/logo.png`

**4-7 실습 1 풀이**

```html
<td th:text="${menu.price >= 4000} ? '프리미엄' : '기본'">기본</td>
```

3번: 가격 칸이 비면 `price` 를 `int` 로 바꿀 수 없어 400 오류가 난다. `required` 를 지우면 브라우저가 막지 않으므로 이 오류를 볼 수 있다.

## 5장

1. 엔티티를 보고 테이블을 만들고 고친다. 실제 서비스에서는 열을 지우거나 바꾸면서 **데이터를 잃을 수 있고**, 언제 테이블이 바뀌었는지 기록이 남지 않아 쓰지 않는다.
2. Spring Data JPA 가 실행할 때 만들어 빈으로 등록한다.
3. 그 번호의 글이 **없을 수도 있기** 때문이다. 없을 때 할 일을 쓰는 쪽에서 정하게 한다 (`orElseThrow` 등).
4. `findByTitleStartingWith(String prefix)`
5. 값이 바뀌는 곳을 이름이 드러나는 메서드로만 제한해서, 어디서 왜 바뀌는지 알기 쉽게 하려고.

**5-7 실습 2**: `No property 'authr' found for type 'Post'` 같은 오류로 서버가 켜지지 않는다.

## 6장

1. 같은 서비스를 여러 컨트롤러(화면·API)가 다시 쓸 수 있다. 계층마다 따로 시험하기 쉽다. 할 일이 나뉘어 코드를 찾기 쉽다.
2. `PostResponse` 는 내보내기만 하므로 바뀌지 않는 record 가 알맞다. `PostForm` 은 `th:field` 가 getter·setter 로 값을 읽고 넣기 때문이다.
3. 트랜잭션 안에서 읽은 엔티티를 고치면, 트랜잭션이 **끝날 때(커밋 직전)** JPA 가 바뀐 것을 찾아 `UPDATE` 를 실행하는 것.
4. 롤백되어 없던 일이 된다.
5. 대부분의 메서드는 읽기만 하므로 기본을 읽기 전용으로 두고(실수 방지, 성능), 바꾸는 메서드만 쓰기 트랜잭션으로 연다.

**6-5 실습 3**: 조회수가 올라가지 않는다. 클래스의 `readOnly = true` 트랜잭션에서는 변경 감지로 UPDATE 하지 않기 때문이다.

## 7장

1. 3번째 쪽 (21~23번째 글). 쪽 번호는 0 부터.
2. 링크를 따라가기만 해도 지워진다. 검색 로봇, 미리 불러오기, 다른 사이트의 `<img src="...">` 로도 지워질 수 있다.
3. `name`, `id`, `value`
4. `model` 은 지금 그리는 화면에만 쓰이고, flash 는 **redirect 다음 요청**에 한 번 전달된다.
5. 컨트롤러가 `postService.getForm(id)` 로 원래 값을 채운 `PostForm` 을 모델에 넣고, `th:field` 가 그 값을 `value` 로 넣기 때문이다.

## 8장

1. 브라우저 검사는 curl, 개발자 도구 등으로 쉽게 건너뛸 수 있다.
2. `@NotEmpty` 는 `null` 과 `""` 만 막고, `@NotBlank` 는 빈칸만 있는 글까지 막는다. `"   "` 은 `@NotBlank` 에서만 걸린다.
3. 검증에 실패하면 메서드가 실행되지 않고 400 오류가 응답된다.
4. 어느 컨트롤러에서든(서비스 안에서 던져져 올라온 것 포함) `PostNotFoundException` 이 던져졌을 때.
5. 코드 구조나 라이브러리 버전 같은 정보가 공격의 단서가 될 수 있기 때문이다.

## 9장

1. 화면은 HTML, API 는 JSON 을 돌려주므로 응답 방식이 다르다. 업무 로직은 같으므로 서비스는 그대로 함께 쓴다 (6장 계층 나누기 덕분).
2. `204 No Content`, 본문 없음.
3. `@RestControllerAdvice` 는 처리 메서드가 돌려준 값을 JSON 본문으로 보낸다 (`@ControllerAdvice` + `@ResponseBody`).
4. Docker 없이 빠르게 돌고, 매번 빈 DB 에서 시작해 테스트끼리 섞이지 않는다.
5. 응답 JSON 의 `errors` 객체 안의 `title` 값.

**9-7 실습 1 풀이**

```java
// PostService
public long count() {
    return postRepository.count();
}

// PostApiController - "/{id}" 보다 위에 두지 않아도 된다 ("count" 는 Long 으로 바뀌지 않지만,
// 스프링은 글자 그대로인 경로를 {id} 보다 먼저 맞춘다)
@GetMapping("/count")
public Map<String, Long> count() {
    return Map.of("count", postService.count());
}
```

```java
@Test
void 글_수를_돌려준다() throws Exception {
    mockMvc.perform(get("/api/posts/count"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.count").value(23));
}
```

## 10장

1. 로그인하지 않았으면 Security 가 로그인 화면(`/login`)으로 보낸다. kim 이 hong 의 글을 지우려 하면 서비스가 `AccessDeniedException` 을 던져 403 이 된다.
2. DB 가 새어 나가도 비밀번호를 알 수 없게 하려고. BCrypt 가 해시마다 무작위 소금(salt)을 섞기 때문이다.
3. `/posts/*` 는 `/posts/new` 에도 맞아서, 로그인하지 않은 사람도 글쓰기 화면을 열 수 있게 된다.
4. 단추가 없어도 주소를 직접 치거나 curl 로 요청을 보낼 수 있기 때문이다. 화면은 편의, 검사는 서버.
5. 글 N개를 읽은 뒤 글쓴이를 위해 회원을 N번 더 조회하는 것. 저장소 메서드에 `@EntityGraph(attributePaths = "author")` 를 붙여 JOIN 으로 한 번에 읽었다.
