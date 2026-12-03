# 1장. JPA 한눈에 보기

## 학습 목표

- JDBC 로 직접 SQL 을 다룰 때의 불편함과 JPA 가 해 주는 일을 비교한다.
- JPA · Hibernate · Spring Data JPA 가 각각 무엇인지, 어떻게 겹쳐 있는지 안다.
- show-sql 로 JPA 가 만든 SQL 을 보는 방법을 익힌다.
- jpa-lab 을 실행해 테이블이 만들어지는 과정을 확인한다.

## 1-1. 객체와 테이블 사이의 일

자바 프로그램은 **객체**로 일하고, 데이터베이스는 **테이블의 행**으로 저장한다. 둘 사이에서 누군가는 "객체 → INSERT 문", "SELECT 결과 → 객체" 로 옮겨 담아야 한다.

![JDBC 로 직접 하면 SQL 과 옮겨 담기를 모두 손으로, JPA 는 객체를 맡기면 SQL 을 만들어 준다](../images/fig_j_jdbc_vs_jpa.png)

**JDBC** 로 직접 하면 테이블마다 INSERT·SELECT·UPDATE·DELETE 문을 쓰고, `?` 자리에 값을 하나씩 넣고, 읽을 때는 `rs.getString("title")` 로 하나씩 꺼내 객체에 담아야 한다. 열이 하나 늘면 이 모든 곳을 고친다. 지루하고, 틀리기 쉽다.

**JPA**(Jakarta Persistence API)는 이 옮겨 담기를 맡는다. 클래스에 `@Entity` 를 붙여 "이 클래스는 이 테이블과 짝" 이라고 알려 주면, `save(post)` 한 줄로 INSERT 를 만들어 보낸다. 이런 기술을 **ORM**(Object-Relational Mapping, 객체-관계 매핑)이라 한다.

> **JPA 를 쓰면 SQL 을 몰라도 될까?** 아니다. JPA 는 SQL 을 **대신 써 줄 뿐**이고, DB 에는 여전히 SQL 이 간다. 느린 화면, 너무 많은 쿼리(7장 N+1) 같은 문제는 **JPA 가 만든 SQL 을 읽을 줄 알아야** 고칠 수 있다. 이 교안이 내내 SQL 을 보여 주는 까닭이다.

## 1-2. JPA · Hibernate · Spring Data JPA

이름이 셋이라 헷갈린다. 층으로 쌓여 있다고 생각하자.

![위에서 아래로: 내 코드 → Spring Data JPA → JPA(표준) → Hibernate(구현) → JDBC → PostgreSQL](../images/fig_j_stack.png)

| 이름 | 무엇 | 우리가 쓰는 것 |
|---|---|---|
| **JPA** | 자바 표준 **규칙**(인터페이스와 어노테이션). 혼자서는 동작하지 않는다 | `@Entity` `@Id` `@Column` `EntityManager` (`jakarta.persistence.*`) |
| **Hibernate** | JPA 규칙을 실제로 구현한 라이브러리 (가장 많이 쓴다) | 콘솔의 `Hibernate: select ...` |
| **Spring Data JPA** | JPA 를 더 쉽게 쓰게 해 주는 Spring 의 도구 | `JpaRepository`, 쿼리 메서드 `findByTitle...` |

본 과정 5장의 `PostRepository extends JpaRepository<Post, Long>` 은 Spring Data JPA 이고, 그 안에서는 JPA 의 `EntityManager` 가, 그 안에서는 Hibernate 가 SQL 을 만들어 JDBC 로 보낸다. `spring-boot-starter-data-jpa` 하나가 이 세 층을 모두 가져온다.

## 1-3. 프로젝트 설정

<!-- file: jpa-lab/build.gradle -->

```gradle
// JPA 실습 프로젝트 (JPA 교안). 웹 화면 없이 테스트 코드로 JPA 의 동작(SQL)을 눈으로 확인한다.
plugins {
	id 'java'
	id 'org.springframework.boot' version '4.2.0'
	id 'io.spring.dependency-management' version '1.1.7'
}

group = 'com.example'
version = '0.0.1-SNAPSHOT'
description = 'JPA lab'

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation 'org.springframework.boot:spring-boot-starter-data-jpa'   // JPA(Hibernate) + Spring Data JPA
	runtimeOnly 'org.postgresql:postgresql'                                  // PostgreSQL 접속 드라이버 (실행할 때만 필요)
	testImplementation 'org.springframework.boot:spring-boot-starter-data-jpa-test'
	testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}

tasks.named('test') {
	useJUnitPlatform()
	// 테스트는 같은 PostgreSQL 을 함께 쓰므로 한 번에 하나씩 차례로 돌린다
	maxParallelForks = 1
}
```

<!-- file: jpa-lab/src/main/resources/application.yml -->

```yaml
# JPA 실습 설정. 본 과정 5장에서 켠 PostgreSQL(docker compose)을 함께 쓴다.
# 게시판(board) 테이블과 섞이지 않도록 jpa_lab 이라는 스키마(테이블을 담는 폴더 같은 것)를 따로 쓴다.
spring:
  application:
    name: jpa-lab
  datasource:
    url: jdbc:postgresql://localhost:5435/board   # 5장과 같은 DB (docker compose up -d 로 켜 둔다)
    username: board
    password: board1234
  jpa:
    hibernate:
      ddl-auto: create        # 실행할 때마다 테이블을 지우고 새로 만든다 (실습용: 늘 빈 테이블에서 시작)
    show-sql: true            # JPA 가 만든 SQL 을 콘솔에 찍는다 → 이 실습의 핵심!
    properties:
      hibernate:
        format_sql: false                # SQL 한 문장을 한 줄로 (true 면 여러 줄로 나눠 찍는다. 긴 SQL 볼 때 켜 보자)
        default_schema: jpa_lab          # 테이블을 jpa_lab 스키마에 만든다 (jpa_lab.posts ...)
        hbm2ddl.create_namespaces: true  # jpa_lab 스키마가 없으면 만든다

logging:
  level:
    root: warn                 # 스프링이 찍는 안내 로그는 줄이고
    com.example.jpalab: info   # 우리 코드의 로그만 보인다
```

본 과정 5장의 `board-ch07` 설정과 거의 같다. 다른 곳만 보자.

| 설정 | 이 프로젝트의 값 | 뜻 |
|---|---|---|
| `ddl-auto` | `create` | 실행할 때마다 **테이블을 지우고 새로 만든다.** 실습이 늘 빈 테이블에서 시작하도록. 본 과정 게시판은 `update`(있으면 두고 고칠 것만 고친다) |
| `show-sql` | `true` | JPA 가 보내는 SQL 을 `Hibernate: ...` 로 찍는다. **이 교안의 핵심** |
| `format_sql` | `false` | SQL 한 문장을 한 줄로. `true` 로 바꾸면 여러 줄로 나눠 보기 좋게 찍는다 (긴 SQL 볼 때) |
| `default_schema` | `jpa_lab` | 테이블을 `jpa_lab.posts` 처럼 jpa_lab 스키마 안에 만든다 |
| `logging.level.root` | `warn` | Spring 의 안내 로그를 줄여서 SQL 이 잘 보이게 |

**`ddl-auto` 의 값들**

| 값 | 하는 일 | 쓰는 곳 |
|---|---|---|
| `create` | 시작할 때 지우고 새로 만든다 | 실습, 테스트 |
| `create-drop` | create + 끝날 때 지운다 | 테스트 (본 과정 9장 H2) |
| `update` | 엔티티와 비교해 없는 테이블·열을 더한다 (지우지는 않는다) | 공부용 프로젝트 |
| `validate` | 엔티티와 테이블이 맞는지 **검사만** 한다 | 실제 서비스 |
| `none` | 아무것도 안 한다 | 실제 서비스 (테이블은 SQL 로 따로 관리) |

## 1-4. 실행해 보기

<!-- file: jpa-lab/src/main/java/com/example/jpalab/JpaLabApplication.java -->

```java
package com.example.jpalab;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import com.example.jpalab.member.Member;
import com.example.jpalab.member.MemberRepository;
import com.example.jpalab.member.Role;

/**
 * JPA 실습 프로젝트의 시작점 (JPA 교안 1장).
 * 웹 서버가 없는 프로젝트라, 실행하면 테이블을 만들고 회원 한 명을 저장해 본 뒤 끝난다.
 * 나머지 실습은 src/test 의 테스트 코드로 한다 (장마다 테스트 클래스 하나).
 */
@SpringBootApplication
@EnableJpaAuditing   // @CreatedDate·@LastModifiedDate 가 동작하도록 켠다 (2장 BaseTimeEntity)
public class JpaLabApplication {

    public static void main(String[] args) {
        SpringApplication.run(JpaLabApplication.class, args);
    }

    /**
     * CommandLineRunner: 스프링이 다 켜진 뒤 한 번 실행되는 코드.
     * 저장(save) 한 줄이 어떤 SQL 이 되는지 콘솔에서 보자.
     * @Profile("!test"): 테스트(@ActiveProfiles("test"))를 돌릴 때는 실행하지 않는다.
     */
    @Bean
    @Profile("!test")
    CommandLineRunner hello(MemberRepository memberRepository) {
        return args -> {
            System.out.println("▶ 회원 한 명 저장");
            Member saved = memberRepository.save(new Member("hong", "홍길동", Role.USER));   // INSERT
            System.out.println("▶ 저장된 번호(id) = " + saved.getId());
            System.out.println("▶ 전체 회원 수 = " + memberRepository.count());                // SELECT count(*)
        };
    }
}
```

`JpaLabApplication` 의 `main` 왼쪽 ▶ 를 눌러 실행한다. 웹 서버가 없는 프로젝트라 할 일을 마치면 저절로 끝난다. 실행 창에서 `Hibernate:` 줄과 `▶` 줄을 보자.

<!-- run: jlab/app-run -->

```text
Hibernate: set client_min_messages = WARNING
Hibernate: alter table if exists jpa_lab.comments drop constraint if exists FKh4c7lvsc298whoyd4w9ta25cr
Hibernate: alter table if exists jpa_lab.posts drop constraint if exists FKi5bu1f3ok7idxb9a83e2ebru8
Hibernate: drop table if exists jpa_lab.comments cascade
Hibernate: drop table if exists jpa_lab.members cascade
Hibernate: drop table if exists jpa_lab.posts cascade
Hibernate: drop schema jpa_lab
Hibernate: create schema jpa_lab
Hibernate: create table jpa_lab.comments (id bigint generated by default as identity, post_id bigint, writer varchar(30) not null, content varchar(500) not null, primary key (id))
Hibernate: create table jpa_lab.members (created_at timestamp(6) not null, id bigint generated by default as identity, updated_at timestamp(6) not null, role varchar(10) not null check ((role in ('USER','ADMIN'))), username varchar(20) not null unique, name varchar(30) not null, primary key (id))
Hibernate: create table jpa_lab.posts (view_count integer not null, author_id bigint not null, created_at timestamp(6) not null, id bigint generated by default as identity, updated_at timestamp(6) not null, title varchar(100) not null, content varchar(4000) not null, primary key (id))
Hibernate: alter table if exists jpa_lab.comments add constraint FKh4c7lvsc298whoyd4w9ta25cr foreign key (post_id) references jpa_lab.posts
Hibernate: alter table if exists jpa_lab.posts add constraint FKi5bu1f3ok7idxb9a83e2ebru8 foreign key (author_id) references jpa_lab.members
2026-12-03T10:29:57  INFO 20304 --- [jpa-lab] [           main] com.example.jpalab.JpaLabApplication     : Started JpaLabApplication in 3.588 seconds (process running for 4.004)
▶ 회원 한 명 저장
Hibernate: insert into jpa_lab.members (created_at,name,role,updated_at,username) values (?,?,?,?,?)
▶ 저장된 번호(id) = 1
Hibernate: select count(*) from jpa_lab.members m1_0
▶ 전체 회원 수 = 1
```

순서대로 읽어 보면

1. `drop table if exists ...` - `ddl-auto: create` 라서 지난번 테이블을 지운다 (처음에는 없으므로 아무 일도 없다).
2. `create schema jpa_lab`, `create table jpa_lab.members (...)` - **엔티티 클래스를 보고** 테이블을 만든다. 클래스 3개(Member, Post, Comment) → 테이블 3개.
3. `alter table ... add constraint ... foreign key` - 외래 키 (6장).
4. `▶ 회원 한 명 저장` 다음에 `insert into jpa_lab.members ...` - `save()` 한 줄이 INSERT 가 되었다.
5. `values (?,?,?,?,?)` - 값은 `?` 로 따로 보낸다 (SQL 에 값을 직접 붙이지 않아 SQL 주입 공격을 막는다).
6. `count()` → `select count(*) from ...`.

DB 에 정말 들어갔는지 psql 로 물어보자.

**[PS]**

```powershell
docker exec spring-basic-db psql -U board -d board -c "\dt jpa_lab.*"          # jpa_lab 스키마의 테이블 목록
docker exec spring-basic-db psql -U board -d board -c "\d jpa_lab.posts"       # posts 테이블 구조
docker exec spring-basic-db psql -U board -d board -c "SELECT id, username, name, role FROM jpa_lab.members"
```

<!-- run: jlab/psql -->

```text
PS C:\study\spring-boot-basics> docker exec spring-basic-db psql -U board -d board -c "\dt jpa_lab.*"
           List of tables
 Schema  |   Name   | Type  | Owner 
---------+----------+-------+-------
 jpa_lab | comments | table | board
 jpa_lab | members  | table | board
 jpa_lab | posts    | table | board
(3 rows)
PS C:\study\spring-boot-basics> docker exec spring-basic-db psql -U board -d board -c "\d jpa_lab.posts"
                                         Table "jpa_lab.posts"
   Column   |              Type              | Collation | Nullable |             Default              
------------+--------------------------------+-----------+----------+----------------------------------
 view_count | integer                        |           | not null | 
 author_id  | bigint                         |           | not null | 
 created_at | timestamp(6) without time zone |           | not null | 
 id         | bigint                         |           | not null | generated by default as identity
 updated_at | timestamp(6) without time zone |           | not null | 
 title      | character varying(100)         |           | not null | 
 content    | character varying(4000)        |           | not null | 
Indexes:
    "posts_pkey" PRIMARY KEY, btree (id)
Foreign-key constraints:
    "fki5bu1f3ok7idxb9a83e2ebru8" FOREIGN KEY (author_id) REFERENCES jpa_lab.members(id)
Referenced by:
    TABLE "jpa_lab.comments" CONSTRAINT "fkh4c7lvsc298whoyd4w9ta25cr" FOREIGN KEY (post_id) REFERENCES jpa_lab.posts(id)
PS C:\study\spring-boot-basics> docker exec spring-basic-db psql -U board -d board -c "SELECT id, username, name, role FROM jpa_lab.members"
 id | username |  name  | role 
----+----------+--------+------
  1 | hong     | 홍길동 | USER
(1 row)
```

- 자바 필드 `viewCount`, `createdAt` 이 열 `view_count`, `created_at` 이 되었다 (낙타 모양 → 밑줄 이름).
- `role` 열에 `USER` 라는 **글자**가 들어갔다. 2장에서 `@Enumerated(EnumType.STRING)` 을 본다.
- `Foreign-key constraints` 와 `Referenced by` - posts 는 members 를 가리키고, comments 는 posts 를 가리킨다 (6장).

> IntelliJ 오른쪽의 **데이터베이스** 창이나 DBeaver 로 접속해도 된다. `localhost:5435`, DB `board`, 사용자 `board` / `board1234`, 스키마 `jpa_lab`.

## 1-5. 실습

1. `application.yml` 의 `format_sql` 을 `true` 로 바꾸고 다시 실행해 보시오. SQL 모양이 어떻게 바뀌나? (확인 뒤 되돌린다)
2. `JpaLabApplication` 의 러너에 `memberRepository.save(new Member("kim", "김철수", Role.ADMIN));` 를 더하고 실행한 뒤, psql 로 회원 수를 확인하시오.
3. `ddl-auto` 를 `update` 로 바꾸고 두 번 실행하면 두 번째에 어떻게 되나? `create` 일 때와 왜 다른가? (확인 뒤 `create` 로 되돌린다)

## 정리

- JPA 는 객체 ↔ 테이블 옮겨 담기를 맡는 자바 표준(ORM). 구현체는 Hibernate, 편하게 쓰는 도구는 Spring Data JPA.
- JPA 를 써도 DB 에는 SQL 이 간다. **show-sql 로 늘 SQL 을 보자.**
- `ddl-auto` - 실습은 create/update, 실제 서비스는 validate/none.

## 확인 문제

1. ORM 은 무엇의 줄임말이고 무엇을 하나?
2. `@Entity` 는 JPA·Hibernate·Spring Data JPA 중 어디에 속하나? `JpaRepository` 는?
3. `ddl-auto: create` 와 `update` 의 차이는?
4. 실제 서비스에서 `ddl-auto: create` 를 쓰면 무슨 일이 일어나나?
5. SQL 에 값을 `?` 로 따로 보내는 까닭은?
