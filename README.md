# Spring Boot 기초 학습 교안

Java 기초 문법을 배운 학생이 **Spring Boot 로 웹 서비스를 처음 만들어 보는 40시간(5일) 과정**의 교안과 실습 코드입니다.
작은 예제로 스프링의 원리(빈·의존성 주입·MVC)를 익힌 뒤, **회원 가입·로그인이 되는 게시판**을 완성합니다.
코드 편집·실행은 **IntelliJ IDEA**, 데이터베이스는 Docker 로 띄운 **PostgreSQL** 을 씁니다.

**웹 교안: https://sinaboro.github.io/spring-boot-basics/** (PC·휴대폰에서 장별로 읽기, 코드 복사 단추)

**교안 PDF: [docs/SpringBoot_기초_학습교안.pdf](docs/SpringBoot_기초_학습교안.pdf)**

**보충 교안** (본 과정에서 짧게 지나간 두 주제를 따로 깊게, 실습 프로젝트 포함)

| 교안 | 실습 프로젝트 | 내용 |
|---|---|---|
| [Thymeleaf 보충 교안 PDF](docs/SpringBoot_Thymeleaf_교안.pdf) | `thymeleaf-lab` | 표현식 `${}` `*{}` `#{}` `@{}` `~{}`, 속성, `th:each` 상태 변수, 유틸리티 객체, 폼 `th:object`·`th:field`·검증 오류, 레이아웃, 자주 하는 실수 |
| [JPA 보충 교안 PDF](docs/SpringBoot_JPA_교안.pdf) | `jpa-lab` | 엔티티 매핑, 영속성 컨텍스트(1차 캐시·변경 감지·flush), 트랜잭션, 쿼리 메서드·`@Query`·쪽 나누기, 연관관계, 지연 로딩과 N+1 - 장별 테스트로 실제 SQL 확인 |

| 장 | 내용 | 프로젝트 |
|---|---|---|
| 0 | 과정 안내, JDK 21·IntelliJ·Docker 설치, 저장소 받기 | |
| 1 | Spring Boot 시작하기 - 웹 서버, start.spring.io, 프로젝트 구조, 첫 컨트롤러 | `hello` |
| 2 | 스프링의 핵심 - 빈, 생성자 주입, `application.yml` 과 `@Value`, `@Bean` | `hello` |
| 3 | 요청과 응답 - HTTP, REST API, `@PathVariable` `@RequestParam` `@RequestBody`, curl | `hello` |
| 4 | Thymeleaf 화면 - Model, `th:each` `th:if`, 폼과 redirect, fragment | `hello` |
| 5 | 데이터베이스와 JPA - Docker PostgreSQL, 엔티티, `JpaRepository`, 쿼리 메서드 | `board-ch07` |
| 6 | 계층 나누기 - 컨트롤러·서비스·저장소, DTO, `@Transactional`, 변경 감지 | `board-ch07` |
| 7 | 프로젝트: 게시판 CRUD 화면 - 쪽 나누기, 검색, PRG, flash | `board-ch07` |
| 8 | 입력 검증과 오류 화면 - `@Valid`, `BindingResult`, `@ControllerAdvice`, 404 | `board-ch08` |
| 9 | REST API 와 테스트 - JSON CRUD, springdoc `/docs`, JUnit·MockMvc·H2 | `board-ch09` |
| 10 | 로그인과 권한 - Spring Security, BCrypt, `@ManyToOne`, 글쓴이만 고치기 | `board-ch10` |
| 부록 | A 오류 해결 · B 어노테이션 한눈에 보기 · C 용어 풀이 · D 확인 문제 풀이 | |

교안의 실행 결과와 화면은 모두 **실제로 실행해서 얻은 것**입니다 (`tools/run_outputs.py`, `tools/shots.py`).

## 폴더 구성

```text
hello/                1~4장 예제 (인사 API, 의존성 주입, 메뉴 API, 메뉴 화면)
board-ch07/           5~7장 완성본: 게시판 CRUD (JPA + Thymeleaf)
board-ch08/           8장 완성본: + 입력 검증, 오류 화면
board-ch09/           9장 완성본: + REST API, springdoc, 테스트(H2)
board-ch10/           10장 완성본: + 회원 가입·로그인(Spring Security), 글쓴이만 고치기
thymeleaf-lab/        Thymeleaf 보충 교안 실습 (DB 없음, 장별 연습 화면)
jpa-lab/              JPA 보충 교안 실습 (장별 테스트로 SQL 확인, PostgreSQL 의 jpa_lab 스키마)
docker-compose.yml    PostgreSQL 18 (localhost:5435, DB board / board / board1234, 컨테이너 spring-basic-db)
requests/             3·9·10장 curl 로 보내는 JSON
docs/
  guide/              교안 원고 (Markdown)
  thymeleaf/ jpa/     보충 교안 원고
  images/             개념 그림, 브라우저·IntelliJ 화면
  SpringBoot_기초_학습교안.pdf  SpringBoot_Thymeleaf_교안.pdf  SpringBoot_JPA_교안.pdf
tools/
  run_outputs.py      결과 상자를 실제로 실행해 채운다 (C:\study\spring-boot-basics 에서)
  shots.py            Playwright 로 브라우저 화면을 찍는다 (shots_lab.py: Thymeleaf 교안 화면)
  lab_outputs.py      jpa-lab 테스트 출력을 메서드별로 잘라 결과 상자에 넣는다
  grab_window.ps1     IntelliJ 창을 원래 해상도로 찍는다 (ij_* 화면)
  make_figures.py     개념 그림 (figures_spring.py, figures_lab.py)
  build_guide.py      원고 → PDF 세 권 (코드 상자는 저장소의 실제 파일로 자동 채움)
  build_site.py       원고 → GitHub Pages 웹 교안 (보충 교안 포함)
```

## 실행 환경

- **JDK 21** (Eclipse Temurin), **IntelliJ IDEA**, **Docker Desktop**, Git
- 확인한 버전: Spring Boot 4.2.0, Gradle 9.9.3, PostgreSQL 18, springdoc 3.2.1

## 빠르게 실행해 보기

```powershell
cd C:\study
git clone https://github.com/sinaboro/spring-boot-basics.git
cd spring-boot-basics
docker compose up -d                     # 5장부터 필요한 PostgreSQL
```

IntelliJ IDEA 에서 **파일 → 열기 → `board-ch10`** → Gradle 내려받기가 끝나면 `BoardApplication` 의 ▶ 실행 →
http://localhost:8080 (연습용 회원 `hong` / `1234`, `kim` / `1234`), API 문서 http://localhost:8080/docs

> 9장까지의 데이터가 남은 DB 로 `board-ch10` 을 켜면 글쓴이 열 때문에 오류가 납니다. `docker compose down -v` 후 `docker compose up -d`.

## 교안 다시 만들기 (강사용)

```powershell
pip install reportlab matplotlib pillow playwright
python tools\run_outputs.py          # 결과 상자·화면 다시 만들기 (Docker, JDK 21 필요, 몇 분 걸림)
$env:D2CODING_DIR = "D2Coding 글꼴 폴더"
python tools\make_figures.py
python tools\build_guide.py          # PDF 세 권 (spring, thymeleaf, jpa)
python tools\build_site.py           # 웹 교안
```

강사 김대철
