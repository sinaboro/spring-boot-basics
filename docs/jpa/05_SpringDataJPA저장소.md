# 5장. Spring Data JPA 저장소

## 학습 목표

- 쿼리 메서드 이름 규칙을 알고, 이름에서 어떤 SQL 이 나오는지 예측한다.
- `Pageable`, `Sort`, `Page` 로 쪽 나누기와 정렬을 한다.
- `@Query` 로 JPQL 을 직접 쓰고, DTO 로 바로 받고, 네이티브 SQL 도 쓴다.
- 벌크 연산(`@Modifying`)이 영속성 컨텍스트를 건너뛴다는 것을 실험으로 확인한다.

## 5-1. 저장소 인터페이스

<!-- file: jpa-lab/src/main/java/com/example/jpalab/post/PostRepository.java -->

```java
package com.example.jpalab.post;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 게시글 저장소 (JPA 교안 5·7장).
 */
public interface PostRepository extends JpaRepository<Post, Long> {

    // ---------------- 5장: 쿼리 메서드 (이름을 읽고 SQL 을 만든다) ----------------
    List<Post> findByTitleContaining(String keyword);              // WHERE title LIKE '%keyword%'

    List<Post> findByAuthor_Username(String username);             // 글쓴이(Member)의 username → 회원 테이블과 JOIN

    List<Post> findTop3ByOrderByViewCountDesc();                   // 조회수 많은 순 3개 (FETCH FIRST 3 ROWS)

    List<Post> findByViewCountBetweenOrderByIdAsc(int min, int max);   // WHERE view_count BETWEEN ? AND ? ORDER BY id

    Page<Post> findByTitleContaining(String keyword, Pageable pageable);   // 쪽 나누기 + 정렬 (Pageable 을 주면 된다)

    // ---------------- 5장: @Query - JPQL 을 직접 쓴다 ----------------
    // JPQL 은 테이블이 아니라 "엔티티와 필드" 이름으로 쓴다: Post p, p.author.name
    @Query("select p from Post p where p.author.name = :name order by p.id desc")
    List<Post> findByAuthorName(@Param("name") String name);

    // 엔티티 대신 DTO(PostTitle)로 바로 받는다. new 패키지.클래스(...) 모양
    @Query("select new com.example.jpalab.post.PostTitle(p.id, p.title, p.author.name) from Post p order by p.id")
    List<PostTitle> findTitles();

    // nativeQuery = true : 진짜 SQL (테이블·열 이름). DB 마다 다른 기능을 꼭 써야 할 때만
    @Query(value = "select * from jpa_lab.posts where view_count >= :min order by id", nativeQuery = true)
    List<Post> findPopularNative(@Param("min") int min);

    // 여러 행을 한 번에 고치는 UPDATE (벌크 연산). @Modifying 이 꼭 있어야 한다
    // clearAutomatically = true : 실행 뒤 영속성 컨텍스트를 비워서, 옛 값이 남아 있는 엔티티를 버린다 (3장)
    @Modifying(clearAutomatically = true)
    @Query("update Post p set p.viewCount = 0")
    int resetAllViewCounts();

    // ---------------- 7장: N+1 해결 ----------------
    // fetch join: 글과 글쓴이를 SELECT 한 번에 함께 읽는다
    @Query("select p from Post p join fetch p.author order by p.id")
    List<Post> findAllWithAuthor();

    // @EntityGraph: JPQL 에 join fetch 를 쓰지 않고 "author 도 함께" 라고만 적는다
    @EntityGraph(attributePaths = "author")
    @Query("select p from Post p order by p.id")
    List<Post> findAllWithAuthorGraph();

    // 글 하나 + 댓글 목록까지 한 번에
    @Query("select p from Post p left join fetch p.comments where p.id = :id")
    Optional<Post> findWithComments(@Param("id") Long id);
}
```

본 과정 5장에서 본 것처럼 **인터페이스만 만들면** Spring Data JPA 가 실행할 때 구현 객체를 만들어 빈으로 등록한다. `JpaRepository<Post, Long>` 을 물려받아 `save` `findById` `findAll` `count` `delete` … 를 공짜로 얻고, 필요한 조회는 메서드를 더한다. 방법은 세 가지다.

| 방법 | 쓰는 때 |
|---|---|
| **쿼리 메서드** (이름 규칙) | 조건이 한두 개인 간단한 조회 |
| **`@Query` (JPQL)** | 이름이 너무 길어질 때, JOIN·DTO·fetch join 이 필요할 때 |
| **`@Query(nativeQuery = true)`** | DB 만의 기능이 꼭 필요할 때 (되도록 피한다) |

실험 코드는 `sampleData()` 로 회원 3명(홍길동·김철수·관리자)과 글 6개를 넣고 시작한다.

<!-- file: jpa-lab/src/test/java/com/example/jpalab/ch5/RepositoryTest.java -->

```java
package com.example.jpalab.ch5;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.example.jpalab.LabTestSupport;
import com.example.jpalab.post.Post;
import com.example.jpalab.post.PostTitle;

/**
 * JPA 교안 5장 - Spring Data JPA 저장소: 쿼리 메서드, 쪽 나누기, @Query, 벌크 연산.
 */
class RepositoryTest extends LabTestSupport {

    @BeforeEach
    void data() {
        sampleData();   // 회원 3명, 글 6개, 댓글 4개 (LabTestSupport 참고)
    }

    private void print(List<Post> posts) {
        posts.forEach(p -> System.out.println("  " + p));
    }

    @Test
    void 쿼리_메서드() {
        step("findByTitleContaining(\"JPA\")");
        print(postRepository.findByTitleContaining("JPA"));

        step("findByAuthor_Username(\"kim\") - 글쓴이의 username 으로");
        print(postRepository.findByAuthor_Username("kim"));

        step("findTop3ByOrderByViewCountDesc() - 조회수 많은 3개");
        List<Post> top3 = postRepository.findTop3ByOrderByViewCountDesc();
        print(top3);
        assertThat(top3).extracting(Post::getViewCount).containsExactly(200, 120, 80);
    }

    @Test
    void 쪽_나누기와_정렬() {
        // 0번 쪽(첫 쪽), 한 쪽에 2개, id 큰 것부터
        PageRequest pageable = PageRequest.of(0, 2, Sort.by("id").descending());
        step("findByTitleContaining(\"\", " + pageable + ")");
        Page<Post> page = postRepository.findByTitleContaining("", pageable);   // "" 는 모든 제목에 들어 있다

        print(page.getContent());
        step("전체 " + page.getTotalElements() + "개, " + page.getTotalPages() + "쪽 중 " + (page.getNumber() + 1)
                + "쪽, 다음 쪽 있나? " + page.hasNext());
        assertThat(page.getTotalPages()).isEqualTo(3);
    }

    @Test
    void Query_로_JPQL_직접_쓰기() {
        step("@Query findByAuthorName(\"홍길동\")");
        print(postRepository.findByAuthorName("홍길동"));

        step("@Query findTitles() - DTO 로 바로 받기");
        List<PostTitle> titles = postRepository.findTitles();
        titles.forEach(t -> System.out.println("  " + t));

        step("nativeQuery findPopularNative(100)");
        print(postRepository.findPopularNative(100));
    }

    @Test
    void 벌크_연산은_영속성_컨텍스트를_건너뛴다() {
        tx.executeWithoutResult(status -> {
            Post post = postRepository.findById(6L).orElseThrow();
            step("벌크 UPDATE 전 6번 글 조회수 = " + post.getViewCount());

            int changed = postRepository.resetAllViewCounts();   // UPDATE posts SET view_count = 0 (DB 에 바로)
            step("바꾼 행 수 = " + changed);

            step("손에 든 객체 post.getViewCount() = " + post.getViewCount() + "  ← 옛 값! (DB 만 바뀌었다)");
            Post again = postRepository.findById(6L).orElseThrow();   // clearAutomatically 로 비웠으니 새로 SELECT
            step("다시 찾은 조회수 = " + again.getViewCount());
            assertThat(again.getViewCount()).isZero();
        });
    }
}
```

## 5-2. 쿼리 메서드 - 이름이 곧 쿼리

![메서드 이름을 조각조각 읽어서 SQL 을 만든다](../images/fig_j_query_method.png)

<!-- run: jlab/쿼리_메서드 -->

```text
▶ findByTitleContaining("JPA")
Hibernate: select p1_0.id,p1_0.author_id,p1_0.content,p1_0.created_at,p1_0.title,p1_0.updated_at,p1_0.view_count from jpa_lab.posts p1_0 where p1_0.title like ? escape '\'
  Post(id=2, title=JPA 엔티티 만들기, viewCount=120)
  Post(id=4, title=JPA 연관관계, viewCount=80)
▶ findByAuthor_Username("kim") - 글쓴이의 username 으로
Hibernate: select p1_0.id,p1_0.author_id,p1_0.content,p1_0.created_at,p1_0.title,p1_0.updated_at,p1_0.view_count from jpa_lab.posts p1_0 join jpa_lab.members a1_0 on a1_0.id=p1_0.author_id where a1_0.username=?
  Post(id=3, title=Thymeleaf 반복문, viewCount=30)
  Post(id=4, title=JPA 연관관계, viewCount=80)
▶ findTop3ByOrderByViewCountDesc() - 조회수 많은 3개
Hibernate: select p1_0.id,p1_0.author_id,p1_0.content,p1_0.created_at,p1_0.title,p1_0.updated_at,p1_0.view_count from jpa_lab.posts p1_0 order by p1_0.view_count desc fetch first ? rows only
  Post(id=6, title=N+1 문제 잡기, viewCount=200)
  Post(id=2, title=JPA 엔티티 만들기, viewCount=120)
  Post(id=4, title=JPA 연관관계, viewCount=80)
```

- `findByTitleContaining("JPA")` → `where title like ?` (값은 `%JPA%`). `escape '\'` 는 검색어에 `%` 가 들어 있어도 글자로 다루려는 장치다.
- `findByAuthor_Username("kim")` → **연관된 엔티티의 속성**으로 찾으면 `join members` 를 만들어 준다. `_` 는 "author 의 username" 이라고 끊어 읽으라는 표시다.
- `findTop3ByOrderByViewCountDesc()` → `order by view_count desc fetch first ? rows only` (위에서 3개).

**자주 쓰는 이름 조각**

| 조각 | SQL | 예 |
|---|---|---|
| `findBy`, `countBy`, `existsBy`, `deleteBy` | SELECT / count / 있나? / DELETE | `existsByUsername(String u)` |
| `And`, `Or` | AND, OR | `findByAuthorAndTitle(...)` |
| `Containing`, `StartingWith`, `EndingWith` | LIKE `%x%`, `x%`, `%x` | `findByTitleStartingWith("공지")` |
| `GreaterThan`, `LessThanEqual`, `Between` | `>`, `<=`, BETWEEN | `findByViewCountBetween(10, 100)` |
| `In`, `IsNull`, `IsNotNull` | IN (…), IS NULL | `findByRoleIn(List<Role> roles)` |
| `IgnoreCase` | 대소문자 무시 | `findByUsernameIgnoreCase(...)` |
| `OrderBy필드Asc/Desc` | ORDER BY | `findByAuthorOrderByIdDesc(...)` |
| `Top3`, `First` | 앞에서 몇 개 | `findFirstByOrderByIdDesc()` |

돌려주는 타입은 하나면 `Optional<Post>` (또는 `Post`), 여럿이면 `List<Post>`, 쪽 나누기면 `Page<Post>` 로 정한다.

> 이름이 규칙에 맞지 않으면(없는 필드 `findByTitel`) **프로그램이 켜질 때** `No property 'titel' found for type 'Post'` 오류로 멈춘다. 실행 중에 터지는 것보다 훨씬 낫다.

## 5-3. 쪽 나누기와 정렬

![Pageable 로 "몇 쪽, 한 쪽에 몇 개, 무엇으로 정렬" 을 주면 Page 에 내용과 쪽 정보가 담겨 온다](../images/fig_j_page.png)

<!-- run: jlab/쪽_나누기와_정렬 -->

```text
▶ findByTitleContaining("", Page request [number: 0, size 2, sort: id: DESC])
Hibernate: select p1_0.id,p1_0.author_id,p1_0.content,p1_0.created_at,p1_0.title,p1_0.updated_at,p1_0.view_count from jpa_lab.posts p1_0 where p1_0.title like ? escape '\' order by p1_0.id desc fetch first ? rows only
Hibernate: select count(p1_0.id) from jpa_lab.posts p1_0 where p1_0.title like ? escape '\'
  Post(id=6, title=N+1 문제 잡기, viewCount=200)
  Post(id=5, title=트랜잭션 이야기, viewCount=10)
▶ 전체 6개, 3쪽 중 1쪽, 다음 쪽 있나? true
```

- 메서드 마지막 매개변수로 `Pageable` 을 받고 `Page<Post>` 를 돌려주면 된다.
- `PageRequest.of(0, 2, Sort.by("id").descending())` → **0번 쪽**(첫 쪽), 한 쪽에 2개, id 큰 것부터.
- SQL 이 **두 번** 나갔다. 첫 번째는 이번 쪽의 내용(`order by id desc fetch first ? rows only`), 두 번째는 **전체 개수**(`select count`). 전체 개수가 있어야 "모두 3쪽" 을 알 수 있기 때문이다.
- `Page` 에서 꺼낼 수 있는 것: `getContent()` `getNumber()` `getTotalElements()` `getTotalPages()` `hasNext()` `isEmpty()`. 본 과정 7장 목록 화면이 `${page.totalPages}` 처럼 이것을 쓴다.

> 컨트롤러에서는 `Pageable` 을 매개변수로 받기만 하면 Spring 이 주소의 `?page=1&size=10&sort=id,desc` 를 읽어 만들어 준다. 본 과정 7장의 `@PageableDefault(size = 10, sort = "id", direction = DESC)` 는 주소에 값이 없을 때의 기본값이다.

## 5-4. @Query - JPQL 직접 쓰기

<!-- run: jlab/Query_로_JPQL_직접_쓰기 -->

```text
▶ @Query findByAuthorName("홍길동")
Hibernate: select p1_0.id,p1_0.author_id,p1_0.content,p1_0.created_at,p1_0.title,p1_0.updated_at,p1_0.view_count from jpa_lab.posts p1_0 join jpa_lab.members a1_0 on a1_0.id=p1_0.author_id where a1_0.name=? order by p1_0.id desc
  Post(id=6, title=N+1 문제 잡기, viewCount=200)
  Post(id=2, title=JPA 엔티티 만들기, viewCount=120)
  Post(id=1, title=Spring Boot 시작하기, viewCount=50)
▶ @Query findTitles() - DTO 로 바로 받기
Hibernate: select p1_0.id,p1_0.title,a1_0.name from jpa_lab.posts p1_0 join jpa_lab.members a1_0 on a1_0.id=p1_0.author_id order by p1_0.id
  PostTitle[id=1, title=Spring Boot 시작하기, authorName=홍길동]
  PostTitle[id=2, title=JPA 엔티티 만들기, authorName=홍길동]
  PostTitle[id=3, title=Thymeleaf 반복문, authorName=김철수]
  PostTitle[id=4, title=JPA 연관관계, authorName=김철수]
  PostTitle[id=5, title=트랜잭션 이야기, authorName=관리자]
  PostTitle[id=6, title=N+1 문제 잡기, authorName=홍길동]
▶ nativeQuery findPopularNative(100)
Hibernate: select * from jpa_lab.posts where view_count >= ? order by id
  Post(id=2, title=JPA 엔티티 만들기, viewCount=120)
  Post(id=6, title=N+1 문제 잡기, viewCount=200)
```

**JPQL** 은 SQL 과 닮았지만 **테이블·열이 아니라 엔티티·필드 이름**으로 쓴다.

| JPQL | 만들어진 SQL |
|---|---|
| `select p from Post p where p.author.name = :name` | `from jpa_lab.posts p1_0 join jpa_lab.members a1_0 on ... where a1_0.name=?` |
| `Post` (클래스 이름, 대소문자 구별) | `jpa_lab.posts` (테이블) |
| `p.author.name` (점으로 연관 따라가기) | `join members ... a1_0.name` (JOIN 을 만들어 줌) |
| `:name` + `@Param("name")` | `?` 자리에 값 |

- **DTO 로 바로 받기** - `select new com.example.jpalab.post.PostTitle(p.id, p.title, p.author.name) from Post p`. SQL 을 보면 **필요한 열 세 개만** `select p1_0.id,p1_0.title,a1_0.name` 한다. 목록 화면처럼 많은 행에서 몇 열만 필요할 때 좋다. 패키지까지 다 써야 하는 것이 조금 불편하다.
- **네이티브 쿼리** - `nativeQuery = true` 면 쓴 SQL 이 **그대로** 나간다(`select * from jpa_lab.posts ...`). 테이블 이름을 직접 쓰니 스키마·DB 가 바뀌면 고쳐야 한다. JPQL 로 안 되는 DB 기능이 꼭 필요할 때만 쓴다.

## 5-5. 벌크 연산 - 영속성 컨텍스트를 건너뛴다

여러 행을 한 번에 고치는 `update ... set` 을 **벌크 연산**이라 한다. 글 1,000개의 조회수를 0 으로 만들 때, 엔티티를 하나씩 찾아 바꾸면(변경 감지) UPDATE 가 1,000번 나간다. 벌크 연산은 한 번이다.

```java
@Modifying(clearAutomatically = true)
@Query("update Post p set p.viewCount = 0")
int resetAllViewCounts();     // 바꾼 행 수를 돌려준다
```

<!-- run: jlab/벌크_연산은_영속성_컨텍스트를_건너뛴다 -->

```text
Hibernate: select p1_0.id,p1_0.author_id,p1_0.content,p1_0.created_at,p1_0.title,p1_0.updated_at,p1_0.view_count from jpa_lab.posts p1_0 where p1_0.id=?
▶ 벌크 UPDATE 전 6번 글 조회수 = 200
Hibernate: update jpa_lab.posts p1_0 set view_count=0
▶ 바꾼 행 수 = 6
▶ 손에 든 객체 post.getViewCount() = 200  ← 옛 값! (DB 만 바뀌었다)
Hibernate: select p1_0.id,p1_0.author_id,p1_0.content,p1_0.created_at,p1_0.title,p1_0.updated_at,p1_0.view_count from jpa_lab.posts p1_0 where p1_0.id=?
▶ 다시 찾은 조회수 = 0
```

여기서 함정이 하나 있다. 벌크 연산은 **영속성 컨텍스트를 거치지 않고 DB 에 바로** 간다. 그래서 이미 손에 들고 있던 `post` 객체는 여전히 **옛 값 200** 이다 (DB 는 0). 이대로 두면 화면에 틀린 값이 나가거나, 이 객체의 다른 값을 고쳤을 때 변경 감지가 UPDATE 를 만들면서 옛 조회수 200 을 다시 써 버릴 수도 있다. (Hibernate 는 고칠 수 있는 열을 모두 UPDATE 하기 때문이다 - 2장)

![벌크 UPDATE 는 DB 로 곧장 가고, 1차 캐시의 엔티티는 옛 값 그대로다. clearAutomatically 로 캐시를 비워 다시 읽게 한다](../images/fig_j_bulk.png)

`clearAutomatically = true` 는 벌크 연산 뒤에 **영속성 컨텍스트를 비운다.** 그래서 다시 `findById` 하면 1차 캐시에 없으니 새로 SELECT 해서 0 을 얻는다. **벌크 연산 뒤에는 들고 있던 엔티티를 믿지 말자.**

> `@Modifying` 을 빠뜨리면 "이것은 SELECT 가 아니다" 라는 오류(`Query executed via 'getResultList()' or 'getSingleResult()' must be a 'select' query`)가 난다. 그리고 벌크 연산은 트랜잭션 안에서 불러야 한다.

## 5-6. 실습

1. `PostRepository` 에 "제목이 `JPA` 로 시작하고 조회수가 50 이상인 글" 을 찾는 쿼리 메서드를 쓰고 테스트하시오.
2. `findByTitleContaining("", PageRequest.of(1, 4))` 의 결과 개수와 `hasNext()` 는?
3. `@Query` 로 "글쓴이 username 별 글 수" 를 세는 JPQL 을 써 보시오. (힌트: `select p.author.username, count(p) from Post p group by p.author.username` → `List<Object[]>`)
4. `resetAllViewCounts` 의 `clearAutomatically = true` 를 지우면 "다시 찾은 조회수" 는? 왜?

## 정리

- 쿼리 메서드: `findBy` + 필드 + 조건 조각. 연관 속성은 `Author_Username`.
- 쪽 나누기: `Pageable` 을 받고 `Page` 를 돌려준다. 내용 SQL + count SQL 두 번.
- `@Query`: JPQL(엔티티 이름) 직접, `select new` 로 DTO, `nativeQuery` 는 최후의 수단.
- 벌크 연산은 `@Modifying` + 영속성 컨텍스트 건너뜀 → `clearAutomatically = true`.

## 확인 문제

1. `countByAuthor_Username(String username)` 은 어떤 SQL 이 되나?
2. `Page` 를 돌려주는 메서드는 왜 SQL 을 두 번 보내나?
3. JPQL `select m from Member m` 에서 `Member` 는 테이블 이름인가?
4. `select new ...PostTitle(...)` 처럼 DTO 로 받을 때 좋은 점은?
5. 벌크 UPDATE 뒤에 이미 읽어 둔 엔티티의 값이 틀릴 수 있는 까닭은?
