# 6장. 계층 나누기 - 컨트롤러, 서비스, 저장소

## 학습 목표

- 컨트롤러·서비스·저장소가 각각 무슨 일을 맡는지 말할 수 있다.
- 엔티티를 바로 내보내지 않고 **DTO** 로 바꿔 화면·API 에 넘긴다.
- `@Transactional` 과 **변경 감지**로 데이터를 고친다.
- 없는 데이터를 찾을 때 예외를 던진다.

## 6-1. 세 계층

게시판의 요청 하나는 세 계층을 차례로 지나간다.

![요청은 컨트롤러 → 서비스 → 저장소 → DB 로, 결과는 거꾸로 돌아온다](../images/fig_layers.png)

| 계층 | 클래스 | 맡는 일 | 하지 않는 일 |
|---|---|---|---|
| 웹 | `PostController` | 요청 값 받기, 서비스 부르기, 화면/응답 정하기 | DB 직접 다루기 |
| 서비스 | `PostService` | 업무 규칙(조회수 올리기, 권한 검사), **트랜잭션** | HTML·JSON 모양 신경 쓰기 |
| 저장소 | `PostRepository` | DB 에 저장·조회 | 업무 판단 |

왜 나눌까? **같은 서비스를 여러 입구에서 다시 쓸 수 있기 때문이다.** 9장에서 JSON API 컨트롤러를 더할 때, 서비스는 한 줄도 고치지 않고 그대로 쓴다. 그리고 각 계층을 따로 시험(테스트)하기도 쉽다.

## 6-2. DTO - 엔티티 대신 내보내는 상자

**DTO(Data Transfer Object)** 는 계층 사이에서 값을 나르는 단순한 상자다. 게시판에는 두 종류가 있다.

| DTO | 방향 | 쓰는 곳 |
|---|---|---|
| `PostForm` | 화면 → 서버 | 글쓰기·고치기 폼의 입력 값 |
| `PostResponse` | 서버 → 화면 | 목록·읽기 화면에 보여 줄 값 |

<!-- file: board-ch07/src/main/java/com/example/board/post/PostResponse.java -->

```java
package com.example.board.post;

import java.time.LocalDateTime;

/**
 * 화면과 API 로 내보내는 게시글 DTO (6장).
 * 엔티티(Post)를 그대로 내보내지 않고, 보여 줄 값만 골라 담는다.
 *   - 엔티티를 고쳐도 화면·API 모양이 따라 바뀌지 않는다
 *   - 화면에서 실수로 엔티티를 고치는 일이 없다
 */
public record PostResponse(Long id, String title, String content, String author, int viewCount,
                           LocalDateTime createdAt, LocalDateTime updatedAt) {

    // 엔티티 → DTO 로 바꾸는 정적 메서드.  PostResponse.from(post)
    public static PostResponse from(Post post) {
        return new PostResponse(post.getId(), post.getTitle(), post.getContent(), post.getAuthor(),
                post.getViewCount(), post.getCreatedAt(), post.getUpdatedAt());
    }
}
```

<!-- file: board-ch07/src/main/java/com/example/board/post/PostForm.java -->

```java
package com.example.board.post;

/**
 * 글쓰기·글 고치기 화면의 입력 칸과 짝이 되는 DTO (6·7장).
 * 화면의 th:field="*{title}" 이 getTitle / setTitle 로 값을 읽고 넣으므로
 * record 가 아니라 getter·setter 가 있는 보통 클래스로 만든다.
 */
public class PostForm {

    private String title;     // 입력 칸 name="title" 의 값이 들어온다
    private String content;   // <textarea name="content">
    private String author;    // 글쓴이 (10장에서 로그인한 회원으로 바뀐다)

    // 빈 생성자: 글쓰기 화면을 처음 열 때 빈 폼을 만들고, 폼을 보낼 때 Spring 이 이것으로 만든 뒤 setter 로 값을 넣는다
    public PostForm() {
    }

    // 고치기 화면: 이미 쓴 글의 값을 채운 폼을 만들 때 (PostService.getForm)
    public PostForm(String title, String content, String author) {
        this.title = title;
        this.content = content;
        this.author = author;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
}
```

엔티티(`Post`)를 그대로 화면에 넘기지 않는 까닭:

- **엔티티를 고쳐도 화면·API 모양이 흔들리지 않는다.** 10장에서 글쓴이가 회원(Member) 객체로 바뀌어도, 화면은 `PostResponse` 의 이름만 보면 된다.
- 화면에서 실수로 엔티티를 고치거나, 보여 주면 안 되는 값(비밀번호 등)이 새어 나가는 일을 막는다.
- `application.yml` 의 `open-in-view: false` 덕분에 DB 연결은 서비스 안에서 끝난다. 화면을 그릴 때 엔티티를 건드리면 오류가 나므로, 서비스가 DTO 로 바꿔서 넘겨야 한다.

## 6-3. 서비스와 트랜잭션

<!-- file: board-ch07/src/main/java/com/example/board/post/PostService.java -->

```java
package com.example.board.post;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 게시글 업무 로직 (6장). 컨트롤러는 요청·응답만, 저장소는 DB 만, 그 사이의 "일" 은 서비스가 한다.
 * @Transactional: 메서드 하나를 한 묶음(트랜잭션)으로 실행한다. 중간에 예외가 나면 모두 되돌린다(rollback).
 *   클래스에 readOnly = true 를 걸어 두고, 데이터를 바꾸는 메서드에만 @Transactional 을 다시 붙인다.
 */
@Service
@Transactional(readOnly = true)
public class PostService {

    private final PostRepository postRepository;   // DB 일은 저장소에 맡긴다

    public PostService(PostRepository postRepository) {   // 생성자 주입 (2장)
        this.postRepository = postRepository;
    }

    // 목록: 검색어가 비어 있으면 "" 로 찾으므로 모든 글이 나온다 (LIKE '%%')
    public Page<PostResponse> list(String keyword, Pageable pageable) {
        String word = keyword == null ? "" : keyword.trim();   // 검색어가 없으면(null) 빈 글자, 앞뒤 빈칸은 지운다
        // Page<Post> → Page<PostResponse>: map 으로 글마다 DTO 로 바꾼다 (쪽 정보는 그대로)
        return postRepository.findByTitleContaining(word, pageable).map(PostResponse::from);
    }

    // 읽기: 조회수를 1 올리고 돌려준다. 값이 바뀌므로 readOnly 가 아닌 @Transactional
    @Transactional
    public PostResponse read(Long id) {
        Post post = findPost(id);
        post.increaseViewCount();   // save 를 부르지 않아도 된다: 트랜잭션이 끝날 때 바뀐 값을 JPA 가 UPDATE 한다 (변경 감지)
        return PostResponse.from(post);
    }

    // 고치기 화면에 채울 값 (조회수는 올리지 않는다)
    public PostForm getForm(Long id) {
        Post post = findPost(id);
        return new PostForm(post.getTitle(), post.getContent(), post.getAuthor());
    }

    // 글쓰기: 폼(DTO) → 엔티티로 바꿔 저장하고, 새 글 번호를 돌려준다 (컨트롤러가 그 번호로 redirect)
    @Transactional
    public Long create(PostForm form) {
        Post saved = postRepository.save(new Post(form.getTitle(), form.getContent(), form.getAuthor()));   // INSERT
        return saved.getId();   // DB 가 매긴 번호
    }

    // 고치기: 찾아서 값만 바꾼다. save() 가 없다

    @Transactional
    public void update(Long id, PostForm form) {
        findPost(id).update(form.getTitle(), form.getContent());   // 역시 변경 감지로 UPDATE
    }

    // 지우기
    @Transactional
    public void delete(Long id) {
        postRepository.delete(findPost(id));   // 없는 번호면 findPost 에서 예외
    }

    // 번호로 글을 찾는다. 없으면 PostNotFoundException (여러 메서드가 함께 쓰므로 따로 뺐다)
    private Post findPost(Long id) {
        // findById 는 Optional<Post>. orElseThrow: 비어 있으면 괄호 안에서 만든 예외를 던진다
        return postRepository.findById(id).orElseThrow(() -> new PostNotFoundException(id));
    }
}
```

### @Transactional

**트랜잭션**은 "모두 성공하거나, 모두 없던 일로" 하는 작업 묶음이다. 예를 들어 계좌 이체에서 출금은 됐는데 입금 중 오류가 나면 출금도 되돌려야 한다.

- 메서드에 `@Transactional` 을 붙이면 메서드가 시작할 때 트랜잭션을 열고, 끝나면 **커밋**(확정), 예외가 나면 **롤백**(되돌리기)한다.
- 클래스에 `@Transactional(readOnly = true)` 를 붙이면 모든 메서드가 읽기 전용이 된다. 데이터를 바꾸는 메서드에만 `@Transactional` 을 다시 붙인다.

### 변경 감지 - save 없이 고치기

`update` 와 `read` 를 보면 엔티티를 고친 뒤 `save` 를 부르지 않는다.

```java
@Transactional
public void update(Long id, PostForm form) {
    findPost(id).update(form.getTitle(), form.getContent());   // 고치기만 했다
}
```

트랜잭션 안에서 읽어 온 엔티티는 JPA 가 지켜보고 있다가, **트랜잭션이 끝날 때 바뀐 값이 있으면 알아서 `UPDATE` 를 실행**한다. 이것을 **변경 감지(dirty checking)** 라 한다. 글을 읽을 때 로그를 보면 조회수를 올리는 `UPDATE` 가 실행되는 것을 볼 수 있다.

![JPA 는 트랜잭션마다 영속성 컨텍스트를 두고, 처음 읽은 값(스냅샷)과 지금 값을 비교해 다르면 UPDATE 를 만든다](../images/fig_j_pc.png)

> 변경 감지가 어떻게 동작하는지, 트랜잭션이 없으면 어떻게 되는지는 **JPA 보충 교안 3·4장**에서 SQL 출력으로 하나씩 확인한다.

<!-- run: board/dirty-check -->

```text
Hibernate: 
    select
        p1_0.id,
        p1_0.author,
        p1_0.content,
        p1_0.created_at,
        p1_0.title,
        p1_0.updated_at,
        p1_0.view_count 
    from
        posts p1_0 
    where
        p1_0.id=?
Hibernate: 
    update
        posts 
    set
        author=?,
        content=?,
        title=?,
        updated_at=?,
        view_count=? 
    where
        id=?
```

`select` 로 글을 읽고, 트랜잭션이 끝날 때 `update` 가 저절로 실행됐다. (Hibernate 는 기본으로 바뀌지 않은 열까지 모두 `set` 에 넣는다)

> **고친 시각(updatedAt) 은 어디서 바꿀까?** JPA 에는 UPDATE 직전에 불리는 `@PreUpdate` 가 있지만, 쓰면 **조회수만 올라가도** UPDATE 가 일어나 "고친 글" 이 되어 버린다. 그래서 `Post` 는 고친 시각을 `update(title, content)` 메서드 안에서만 바꾼다. 무엇이 "고친 것" 인지는 업무 규칙이므로 코드에 드러나게 쓰는 편이 낫다.

![@Transactional 이 있으면 예외 때 모두 되돌리고, 없으면 앞에서 저장한 것이 남는다](../images/fig_j_tx.png)

## 6-4. 없는 글 - 예외 던지기

`findPost` 는 글이 없으면 예외를 던진다.

<!-- file: board-ch07/src/main/java/com/example/board/post/PostNotFoundException.java -->

```java
package com.example.board.post;

/**
 * 없는 글 번호를 찾을 때 던지는 예외 (6장).
 * RuntimeException 을 물려받으면 메서드마다 throws 를 쓰지 않아도 된다.
 * 7장까지는 이 예외가 나면 Spring Boot 의 기본 오류 화면(500)이 나오고, 8장에서 404 화면으로 바꾼다.
 */
public class PostNotFoundException extends RuntimeException {

    public PostNotFoundException(Long id) {
        super(id + "번 글이 없습니다.");
    }
}
```

`Optional.orElseThrow(...)` 는 값이 있으면 꺼내고, 없으면 주어진 예외를 던진다. `null` 을 돌려주고 쓰는 쪽마다 `if (post == null)` 을 검사하는 것보다 안전하다.

7장까지는 이 예외를 잡는 곳이 없어서 `/posts/999` 를 열면 Spring Boot 의 기본 오류 화면(500)이 나온다. 8장에서 "글이 없습니다" 404 화면으로 바꾼다.

## 6-5. 실습

1. `PostService` 에 `long countByAuthor(String author)` 를 더하시오. 5장의 쿼리 메서드 `countByAuthor` 를 부르면 된다. (읽기만 하므로 `@Transactional` 을 따로 붙이지 않는다)
2. `PostResponse` 에 글 내용의 앞 20글자만 담는 `summary` 값을 더하려면 어디를 고쳐야 하나? (`from` 메서드)
3. `read` 메서드에서 `@Transactional` 을 지우면 조회수가 올라갈까? 해 보고 까닭을 생각해 보자. (확인 후 되돌린다)

## 정리

- 컨트롤러(요청·응답) → 서비스(업무·트랜잭션) → 저장소(DB). 서비스는 여러 컨트롤러가 함께 쓴다.
- 화면·API 에는 엔티티 대신 DTO(`PostResponse`)를, 입력은 DTO(`PostForm`)로 받는다.
- `@Transactional`: 성공하면 커밋, 예외면 롤백. 트랜잭션 안에서 고친 엔티티는 변경 감지로 저장된다.
- 없는 데이터는 `orElseThrow` 로 예외를 던진다.

## 확인 문제

1. 계층을 나누면 좋은 점 두 가지는?
2. `PostResponse` 를 record 로, `PostForm` 을 getter·setter 클래스로 만든 까닭은?
3. 변경 감지란 무엇인가? 언제 `UPDATE` 가 실행되나?
4. `@Transactional` 메서드 안에서 예외가 나면 그 메서드에서 바꾼 데이터는 어떻게 되나?
5. 서비스 클래스에 `@Transactional(readOnly = true)` 를 붙이고, 일부 메서드에 `@Transactional` 을 다시 붙이는 까닭은?
