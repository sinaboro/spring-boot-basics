# 5장. 데이터베이스와 JPA

## 학습 목표

- Docker 로 PostgreSQL 을 켜고, Spring Boot 가 접속하도록 설정한다.
- **엔티티**(클래스)와 **테이블**의 짝을 이해하고 `@Entity` `@Id` `@Column` 으로 만든다.
- `JpaRepository` 를 물려받은 **저장소**로 저장·조회·삭제한다.
- 메서드 이름으로 쿼리를 만드는 **쿼리 메서드**를 쓴다.

## 5-1. 게시판 프로젝트와 데이터베이스

4장까지의 메뉴는 메모리에 있어서 서버를 끄면 사라졌다. 이제 게시판을 만들며 데이터를 **데이터베이스(PostgreSQL)** 에 저장한다.

이 장부터는 `board-ch07` 프로젝트를 연다 (5~7장 완성본). IntelliJ 의 **파일 → 열기** 로 `C:\study\spring-boot-basics\board-ch07` 을 연다. `hello` 를 켜 둔 채라면 ■ 로 먼저 끈다 (둘 다 8080 번을 쓴다).

`build.gradle` 에는 데이터베이스에 필요한 스타터가 더 들어 있다.

<!-- file: board-ch07/build.gradle -->

```gradle
// 게시판 빌드 설정 (5장). hello 와 같은 모양에 데이터베이스(JPA, PostgreSQL)와 검증 스타터가 더해졌다.
plugins {
	id 'java'
	id 'org.springframework.boot' version '4.2.0'                // Spring Boot 버전
	id 'io.spring.dependency-management' version '1.1.7'         // 라이브러리 버전을 Spring Boot 에 맞춰 준다
}

group = 'com.example'
version = '0.0.1-SNAPSHOT'
description = 'Spring Boot basic board'

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)   // JDK 21
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation 'org.springframework.boot:spring-boot-starter-data-jpa'     // JPA(Hibernate) + Spring Data JPA - 객체로 DB 를 다룬다 (5장)
	implementation 'org.springframework.boot:spring-boot-starter-thymeleaf'    // HTML 화면 (7장)
	implementation 'org.springframework.boot:spring-boot-starter-validation'   // @NotBlank 같은 입력 검증 (8장)
	implementation 'org.springframework.boot:spring-boot-starter-webmvc'       // 웹 서버 + Spring MVC
	runtimeOnly 'org.postgresql:postgresql'                                    // PostgreSQL 접속 드라이버. 컴파일에는 필요 없고 실행할 때만
	testImplementation 'org.springframework.boot:spring-boot-starter-data-jpa-test'     // 테스트용 (9장)
	testImplementation 'org.springframework.boot:spring-boot-starter-thymeleaf-test'
	testImplementation 'org.springframework.boot:spring-boot-starter-validation-test'
	testImplementation 'org.springframework.boot:spring-boot-starter-webmvc-test'
	testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}

tasks.named('test') {
	useJUnitPlatform()   // JUnit 5 로 테스트
}
```

| 의존성 | 하는 일 |
|---|---|
| `spring-boot-starter-data-jpa` | JPA(Hibernate) + Spring Data JPA - 객체로 DB 를 다룬다 |
| `postgresql` (runtimeOnly) | PostgreSQL 접속 드라이버. 실행할 때만 필요하다 |
| `spring-boot-starter-validation` | 입력 검증 (8장) |

## 5-2. Docker 로 PostgreSQL 켜기

PostgreSQL 을 PC 에 설치하지 않고 **Docker 컨테이너**로 띄운다. 저장소 맨 위의 `docker-compose.yml` 을 보자.

<!-- file: docker-compose.yml -->

```yaml
# 게시판 실습용 PostgreSQL (5장부터). 저장소 맨 위 폴더에서:
#   docker compose up -d      켜기 (-d: 뒤에서 실행)
#   docker compose down       끄기 (데이터는 볼륨에 남는다)
#   docker compose down -v    끄고 데이터까지 지우기 (-v: 볼륨 삭제. 10장 시작 전에 한 번 한다)
name: spring-boot-basics          # 프로젝트 이름. 다른 교안의 DB 컨테이너와 섞이지 않게 정해 둔다

services:
  db:
    image: postgres:18
    container_name: spring-basic-db
    environment:
      POSTGRES_DB: board          # 처음 켤 때 만들 데이터베이스 이름
      POSTGRES_USER: board        # 접속 사용자
      POSTGRES_PASSWORD: board1234
      TZ: Asia/Seoul
    ports:
      - "5435:5432"               # 내 PC 5435 번 → 컨테이너 5432 번 (다른 PostgreSQL 과 겹치지 않게 5435)
    volumes:
      - board-data:/var/lib/postgresql   # 컨테이너를 지워도 데이터가 남도록 볼륨에 저장

volumes:
  board-data:
```

Docker Desktop 을 켠 뒤 (작업 표시줄에 고래 아이콘), 터미널에서:

**[PS]** `C:\study\spring-boot-basics` 에서

```powershell
docker compose up -d         # docker-compose.yml 대로 DB 를 켠다 (-d: 뒤에서 실행)
docker compose ps            # 켜졌는지 확인 (STATUS 가 Up)
```

<!-- run: board/compose-up -->

```text
PS C:\study\spring-boot-basics> docker compose up -d
 Network spring-boot-basics_default Creating 
 Volume spring-boot-basics_board-data Creating 
 Volume spring-boot-basics_board-data Created 
 Network spring-boot-basics_default Created 
 Container spring-basic-db Creating 
 Container spring-basic-db Created 
 Container spring-basic-db Starting 
 Container spring-basic-db Started
PS C:\study\spring-boot-basics> docker compose ps
NAME              IMAGE         COMMAND                  SERVICE   CREATED                  STATUS                  PORTS
spring-basic-db   postgres:18   "docker-entrypoint.s…"   db        Less than a second ago   Up Less than a second   0.0.0.0:5435->5432/tcp, [::]:5435->5432/tcp
```

> `port is already allocated` 오류가 나면 5435 번을 다른 프로그램이 쓰고 있다. `docker-compose.yml` 의 `"5435:5432"` 앞쪽 숫자를 바꾸고, 아래 `application.yml` 의 주소도 같은 번호로 바꾼다.

## 5-3. 접속 설정 - application.yml

<!-- file: board-ch07/src/main/resources/application.yml -->

```yaml
# 게시판 설정 (5장). 저장소 맨 위의 docker-compose.yml 로 띄운 PostgreSQL 에 접속한다.
spring:
  application:
    name: board
  datasource:
    url: jdbc:postgresql://localhost:5435/board   # jdbc:postgresql://주소:포트/DB이름
    username: board
    password: board1234
  jpa:
    hibernate:
      ddl-auto: update        # 엔티티 클래스를 보고 테이블을 만들거나 고친다 (연습용. 실제 서비스에서는 쓰지 않는다)
    show-sql: true            # 실행하는 SQL 을 콘솔에 보여 준다 (공부할 때 켜 둔다)
    properties:
      hibernate:
        format_sql: true      # SQL 을 줄을 나눠 보기 좋게
    open-in-view: false       # DB 연결은 서비스 안에서만 쓴다 (화면에는 DTO 로 넘긴다 - 6장)

server:
  port: 8080
  servlet:
    session:
      tracking-modes: cookie   # 로그인·알림용 세션 번호를 쿠키로만 (주소에 ;jsessionid= 가 붙지 않게)
```

- `url` 의 `localhost:5435/board` - 내 PC 의 5435 번 포트(= 컨테이너의 PostgreSQL), 데이터베이스 이름 `board`.
- `ddl-auto: update` - 엔티티 클래스를 보고 **테이블을 알아서 만들고 고친다.** 공부할 때는 편하지만, 실제 서비스에서는 데이터를 잃을 수 있어 쓰지 않는다 (`validate` 나 `none` 을 쓰고, 테이블은 SQL 로 따로 관리한다).
- `show-sql`, `format_sql` - JPA 가 만든 SQL 을 콘솔에 보여 준다. JPA 가 무슨 일을 하는지 볼 수 있어 공부할 때 꼭 켜 두자.

## 5-4. 엔티티 - 클래스와 테이블의 짝

**JPA** 는 Java 객체와 데이터베이스 테이블을 짝지어 주는 기술이다. SQL 을 직접 쓰지 않아도 객체를 저장하면 `INSERT` 가, 찾으면 `SELECT` 가 실행된다.

![JDBC 로 직접 하면 SQL 과 옮겨 담기를 모두 손으로, JPA 는 객체를 맡기면 SQL 을 만들어 준다](../images/fig_j_jdbc_vs_jpa.png)

이름이 비슷한 것이 셋 있다. **JPA** 는 자바의 표준 규칙(`@Entity`, `@Id` 같은 어노테이션), **Hibernate** 는 그 규칙을 실제로 구현해 SQL 을 만드는 라이브러리, **Spring Data JPA** 는 저장소 인터페이스(`JpaRepository`)만 만들면 구현을 만들어 주는 Spring 의 도구다. `spring-boot-starter-data-jpa` 하나가 셋을 모두 가져온다.

![내 코드 → Spring Data JPA → JPA → Hibernate → JDBC → PostgreSQL](../images/fig_j_stack.png)

![엔티티 클래스 Post 와 posts 테이블 - 필드 하나가 열 하나](../images/fig_entity.png)

<!-- file: board-ch07/src/main/java/com/example/board/post/Post.java -->

```java
package com.example.board.post;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * 게시글 엔티티 (5장). 이 클래스 하나가 DB 의 posts 테이블 하나와 짝이 된다.
 * 객체 하나 = 테이블의 행(row) 하나, 필드 하나 = 열(column) 하나.
 */
@Entity                      // JPA 가 관리하는 클래스라는 표시
@Table(name = "posts")       // 짝이 되는 테이블 이름 (안 쓰면 클래스 이름 post)
public class Post {

    @Id                                                   // 기본 키 (행을 구별하는 번호)
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // 번호는 DB 가 1, 2, 3 ... 으로 매긴다
    private Long id;

    @Column(nullable = false, length = 100)   // NOT NULL, varchar(100)
    private String title;

    @Column(nullable = false, length = 4000)
    private String content;

    @Column(nullable = false, length = 30)
    private String author;

    @Column(nullable = false)
    private int viewCount;                     // 자바 이름 viewCount → 열 이름 view_count (자동 변환)

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected Post() {
        // JPA 가 DB 에서 읽어 온 값으로 객체를 만들 때 쓰는 빈 생성자. 우리는 쓰지 않으므로 protected
    }

    public Post(String title, String content, String author) {
        this.title = title;
        this.content = content;
        this.author = author;
    }

    @PrePersist   // 처음 저장(INSERT)하기 직전에 JPA 가 불러 준다
    void onCreate() {
        // PostgreSQL 은 마이크로초(6자리)까지 저장하므로 미리 잘라 둔다 (저장 전후 값이 같게)
        createdAt = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        updatedAt = createdAt;
    }

    // setter 대신 "무엇을 하는지" 이름이 드러나는 메서드로만 바꾼다
    public void update(String title, String content) {
        this.title = title;
        this.content = content;
        // 고친 시각은 여기서 바꾼다. (@PreUpdate 를 쓰면 조회수만 올라가도 "고친 것" 이 되어 버린다)
        this.updatedAt = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
    }

    public void increaseViewCount() {
        this.viewCount++;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getAuthor() { return author; }
    public int getViewCount() { return viewCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
```

| 어노테이션 | 뜻 |
|---|---|
| `@Entity` | JPA 가 관리하는 클래스 (테이블과 짝) |
| `@Table(name = "posts")` | 짝이 되는 테이블 이름 |
| `@Id` | 기본 키 (행마다 다른 번호) |
| `@GeneratedValue(strategy = IDENTITY)` | 번호를 DB 가 자동으로 매긴다 |
| `@Column(nullable = false, length = 100)` | NOT NULL, 최대 길이 |
| `@PrePersist` | 처음 저장(INSERT)하기 직전에 실행할 메서드 (`@PreUpdate` 는 UPDATE 직전. 이 교안은 쓰지 않는다 - 6-3) |

> **setter 를 만들지 않았다.** 아무 데서나 `post.setTitle(...)` 로 바꿀 수 있으면 언제 누가 바꿨는지 알기 어렵다. 대신 `update(title, content)`, `increaseViewCount()` 처럼 **하는 일이 이름에 드러나는 메서드**로만 바꾼다.

## 5-5. 저장소 - JpaRepository

<!-- file: board-ch07/src/main/java/com/example/board/post/PostRepository.java -->

```java
package com.example.board.post;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 게시글 저장소 (5장). 인터페이스만 만들면 Spring Data JPA 가 구현 객체를 만들어 준다.
 * JpaRepository<엔티티, 기본 키 타입> 을 물려받기만 해도
 * save, findById, findAll, deleteById, count ... 를 바로 쓸 수 있다.
 */
public interface PostRepository extends JpaRepository<Post, Long> {

    // 메서드 이름으로 쿼리를 만든다 (쿼리 메서드):
    //   findBy + Title + Containing  →  WHERE title LIKE '%keyword%'
    //   Pageable 을 주면 페이지 나누기·정렬까지 해서 Page 로 돌려준다 (7장 목록 화면)
    Page<Post> findByTitleContaining(String keyword, Pageable pageable);

    // 작성자로 찾기 (5장 연습용)  →  WHERE author = ?
    long countByAuthor(String author);
}
```

**인터페이스만 만들고 구현 클래스는 만들지 않는다.** Spring Data JPA 가 실행할 때 구현 객체를 만들어 빈으로 등록해 준다. `JpaRepository` 를 물려받기만 해도 아래 메서드를 바로 쓸 수 있다.

| 메서드 | SQL |
|---|---|
| `save(post)` | 번호가 없으면 `INSERT`, 있으면 `UPDATE` |
| `findById(id)` | `SELECT ... WHERE id = ?` → `Optional<Post>` |
| `findAll()`, `findAll(pageable)` | `SELECT ...` (쪽 나누기·정렬까지) |
| `count()` | `SELECT count(*) ...` |
| `delete(post)`, `deleteById(id)` | `DELETE ... WHERE id = ?` |

### 쿼리 메서드 - 이름으로 쿼리 만들기

`findByTitleContaining` 처럼 **정해진 규칙대로 메서드 이름을 지으면** Spring Data JPA 가 이름을 읽고 SQL 을 만든다.

| 메서드 이름 | 만들어지는 조건 |
|---|---|
| `findByAuthor(String author)` | `WHERE author = ?` |
| `findByTitleContaining(String word)` | `WHERE title LIKE '%word%'` |
| `findByViewCountGreaterThan(int n)` | `WHERE view_count > ?` |
| `findByAuthorOrderByIdDesc(String a)` | `WHERE author = ? ORDER BY id DESC` |
| `countByAuthor(String author)` | `SELECT count(*) ... WHERE author = ?` |
| `existsByTitle(String title)` | 있으면 `true` |

![메서드 이름을 조각조각 읽어서 SQL 을 만든다](../images/fig_j_query_method.png)

이름이 규칙에 맞지 않으면(예: 없는 필드 이름) **서버가 켜질 때 오류**가 난다. 오타를 일찍 알 수 있어서 좋다.

## 5-6. 실행하고 테이블 확인하기

`BoardApplication` 을 실행하면 로그에 JPA 가 만든 SQL 이 보인다. 처음 실행할 때 `posts` 테이블을 만든다.

<!-- run: board/create-table -->

```text
Hibernate: 
    create table posts (
        id bigint generated by default as identity,
        author varchar(30) not null,
        content varchar(4000) not null,
        created_at timestamp(6) not null,
        title varchar(100) not null,
        updated_at timestamp(6) not null,
        view_count integer not null,
        primary key (id)
    )
2026-12-01T10:52:24.760+09:00  INFO 12764 --- [board] [           main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
2026-12-01T10:52:24.820+09:00  INFO 12764 --- [board] [           main] o.s.d.j.r.query.QueryEnhancerFactories   : Hibernate is in classpath; If applicable, HQL parser will be used.
2026-12-01T10:52:25.321+09:00  INFO 12764 --- [board] [           main] o.s.boot.tomcat.TomcatWebServer          : Tomcat started on port 8080 (http) with context path '/'
2026-12-01T10:52:25.346+09:00  INFO 12764 --- [board] [           main] com.example.board.BoardApplication       : Started BoardApplication in 3.504 seconds (process running for 3.925)
```

이어서 `DataInitializer` 가 연습용 글 23개를 저장한다 (7장에서 본다). 데이터베이스에 정말 들어갔는지 PostgreSQL 에 직접 물어보자. 컨테이너 안의 `psql` (PostgreSQL 터미널 도구)을 쓴다.

**[PS]**

```powershell
docker exec spring-basic-db psql -U board -d board -c "\d posts"
docker exec spring-basic-db psql -U board -d board -c "SELECT id, title, author, view_count FROM posts ORDER BY id LIMIT 5"
```

- `docker exec 컨테이너 명령` - 돌고 있는 컨테이너 안에서 명령을 실행한다.
- `psql -U 사용자 -d DB -c "SQL"` - SQL 한 줄을 실행하고 결과를 보여 준다. `\d 테이블` 은 테이블 구조 보기.

<!-- run: board/psql -->

```text
PS C:\study\spring-boot-basics> docker exec spring-basic-db psql -U board -d board -c "\d posts"
                                         Table "public.posts"
   Column   |              Type              | Collation | Nullable |             Default              
------------+--------------------------------+-----------+----------+----------------------------------
 id         | bigint                         |           | not null | generated by default as identity
 author     | character varying(30)          |           | not null | 
 content    | character varying(4000)        |           | not null | 
 created_at | timestamp(6) without time zone |           | not null | 
 title      | character varying(100)         |           | not null | 
 updated_at | timestamp(6) without time zone |           | not null | 
 view_count | integer                        |           | not null | 
Indexes:
    "posts_pkey" PRIMARY KEY, btree (id)
PS C:\study\spring-boot-basics> docker exec spring-basic-db psql -U board -d board -c "SELECT id, title, author, view_count FROM posts ORDER BY id LIMIT 5"
 id |            title            | author | view_count 
----+-----------------------------+--------+------------
  1 | Spring Boot 시작하기 (1)    | hong   |          0
  2 | 의존성 주입이란 (2)         | hong   |          0
  3 | JPA 엔티티 만들기 (3)       | kim    |          0
  4 | Thymeleaf 반복문 (4)        | hong   |          0
  5 | PostgreSQL 을 Docker 로 (5) | hong   |          0
(5 rows)
```

자바 필드 `viewCount`, `createdAt` 이 열 이름 `view_count`, `created_at` 으로 바뀐 것을 보자. Spring Boot 는 자바의 낙타 모양 이름을 **밑줄 이름**으로 바꿔 준다.

> IntelliJ 오른쪽의 **데이터베이스** 창이나 DBeaver 같은 프로그램으로 접속해도 된다. 접속 정보는 `localhost`, 포트 `5435`, DB `board`, 사용자 `board`, 비밀번호 `board1234`.

> **더 깊이 공부하려면 - JPA 보충 교안** 이 장과 6장은 게시판에 필요한 만큼만 JPA 를 다룬다. 저장소의 **`jpa-lab`** 프로젝트와 **JPA 교안**(`docs/SpringBoot_JPA_교안.pdf`)에서는 장마다 테스트를 ▶ 로 돌리면서 영속성 컨텍스트, 변경 감지, 트랜잭션, 쿼리 메서드·`@Query`·쪽 나누기, 연관관계(`@ManyToOne`·`@OneToMany`), 지연 로딩과 N+1 문제를 **실제로 나가는 SQL** 로 확인한다. 이 장을 마친 뒤 보충 교안 1~3장, 10장 전에 6·7장을 보면 좋다.

## 5-7. 실습

1. `PostRepository` 에 `List<Post> findByAuthor(String author);` 를 더하시오. 서버를 다시 켰을 때 오류가 없는지 확인하자.
2. `findByAuthr` 처럼 일부러 오타를 내고 서버를 켜 보시오. 어떤 오류가 나오나? (확인했으면 되돌린다)
3. psql 로 `SELECT author, count(*) FROM posts GROUP BY author;` 를 실행해 글쓴이별 글 수를 보시오.

## 정리

- DB 는 `docker compose up -d` 로 켜고, 접속 정보는 `application.yml` 의 `spring.datasource`.
- 엔티티(`@Entity`) 하나 = 테이블 하나, 필드 하나 = 열 하나. 기본 키는 `@Id` + `@GeneratedValue`.
- 저장소는 `JpaRepository<엔티티, ID타입>` 을 물려받은 **인터페이스**. `save` `findById` `findAll` `delete` 를 바로 쓴다.
- `findBy필드조건` 처럼 이름을 지으면 쿼리가 만들어진다.

## 확인 문제

1. `ddl-auto: update` 는 무엇을 하나? 실제 서비스에서 쓰지 않는 까닭은?
2. `PostRepository` 의 구현 클래스는 누가 만드나?
3. `findById` 가 `Post` 가 아니라 `Optional<Post>` 를 돌려주는 까닭은?
4. `title` 이 `"공지"` 로 시작하는 글을 찾는 쿼리 메서드 이름은? (힌트: `StartingWith`)
5. 엔티티에 setter 를 만들지 않고 `update(...)` 같은 메서드를 두는 까닭은?
