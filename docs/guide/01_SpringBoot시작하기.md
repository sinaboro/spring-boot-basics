# 1장. Spring Boot 시작하기

## 학습 목표

- 웹 서버가 하는 일과 Spring Boot 가 무엇을 대신해 주는지 말할 수 있다.
- start.spring.io 로 프로젝트를 만들고, 프로젝트 폴더 구조를 읽을 수 있다.
- IntelliJ 에서 서버를 켜고 끄고, 브라우저로 첫 컨트롤러의 응답을 확인한다.

## 1-1. 웹 서버와 Spring Boot

브라우저 주소 창에 주소를 치면 브라우저는 **서버**에게 **요청(request)** 을 보내고, 서버는 HTML 이나 JSON 같은 **응답(response)** 을 돌려준다. 우리가 만드는 것은 이 **서버 프로그램**이다.

![브라우저가 요청을 보내면 Spring Boot 서버가 알맞은 메서드를 실행해 응답한다](../images/fig_request.png)

Java 로 서버를 처음부터 만들려면 할 일이 아주 많다. 네트워크로 요청 받기, 주소에 맞는 코드 찾기, JSON 바꾸기, 데이터베이스 연결 ... **Spring** 은 이런 일을 대신해 주는 Java 프레임워크이고, **Spring Boot** 는 Spring 을 **설정 없이 바로 쓸 수 있게** 묶어 준 것이다.

| 직접 하면 | Spring Boot 에서는 |
|---|---|
| 웹 서버(톰캣)를 따로 설치하고 설정 | 프로젝트 안에 **내장**되어 `main` 만 실행하면 켜진다 |
| 필요한 라이브러리 수십 개의 버전을 맞추기 | **스타터**(starter) 하나만 넣으면 맞는 버전이 함께 들어온다 |
| XML 설정 파일 작성 | 넣은 라이브러리를 보고 **자동 설정**. 바꿀 것만 `application.yml` 에 |

## 1-2. 프로젝트 만들기 - start.spring.io

Spring Boot 프로젝트는 **https://start.spring.io** (Spring Initializr) 에서 만든다. 이 과정의 `hello` 프로젝트는 아래처럼 골라서 만든 것이다. (이미 저장소에 있으므로 따라 만들지 않아도 된다. 새 프로젝트를 만들 때 이렇게 한다)

| 항목 | 고른 값 | 뜻 |
|---|---|---|
| Project | **Gradle - Groovy** | 빌드 도구. 라이브러리를 내려받고, 컴파일하고, 실행 파일을 만든다 |
| Language | Java | |
| Spring Boot | 4.2.0 | 가장 최근 정식 버전 (SNAPSHOT·M 이 붙은 것은 시험판) |
| Group / Artifact | `com.example` / `hello` | 패키지 이름은 둘을 이은 `com.example.hello` 가 된다 |
| Packaging | Jar | 실행 파일 하나(.jar)로 묶는다 |
| Java | 21 | 설치한 JDK 버전 |
| Dependencies | **Spring Web**, **Thymeleaf** | 웹 서버 + REST API, HTML 화면 (4장) |

**GENERATE** 를 누르면 `hello.zip` 이 내려받아진다. 압축을 풀고 IntelliJ 로 열면 된다.

## 1-3. 프로젝트 구조

0-4 의 방법으로 `C:\study\spring-boot-basics\hello` 를 IntelliJ 로 연다. 왼쪽 **프로젝트** 창에서 폴더를 펼쳐 보자.

![hello 프로젝트 구조](../images/fig_project.png)

| 파일 / 폴더 | 하는 일 |
|---|---|
| `build.gradle` | **어떤 라이브러리를 쓸지** 적는 곳 (`dependencies`). Gradle 이 읽는다 |
| `gradlew`, `gradlew.bat`, `gradle/` | Gradle 을 설치하지 않아도 쓸 수 있게 해 주는 실행 파일 (Gradle Wrapper) |
| `src/main/java` | Java 코드. 패키지 `com.example.hello` 아래에 둔다 |
| `src/main/resources` | 설정(`application.yml`), HTML 템플릿(`templates`), CSS·그림(`static`) |
| `src/test/java` | 테스트 코드 (9장) |
| `build/` | 컴파일한 결과. Gradle 이 만든다 (Git 에 올리지 않는다) |

`build.gradle` 의 `dependencies` 를 보자.

<!-- file: hello/build.gradle -->

```gradle
// Gradle 빌드 설정 (1장). 이 프로젝트가 쓰는 Java 버전과 라이브러리(의존성)를 적는다.
// 고친 뒤에는 IntelliJ 오른쪽 위의 코끼리 단추(Gradle 변경 사항 불러오기)를 눌러야 반영된다.
plugins {
	id 'java'                                                     // Java 프로젝트로 빌드한다
	id 'org.springframework.boot' version '4.2.0'                // Spring Boot 버전. bootRun·bootJar 작업이 생긴다
	id 'io.spring.dependency-management' version '1.1.7'         // 아래 라이브러리들의 버전을 Spring Boot 에 맞춰 준다 (그래서 버전을 안 쓴다)
}

group = 'com.example'              // 만든 곳 (보통 회사 도메인을 거꾸로)
version = '0.0.1-SNAPSHOT'         // 이 프로젝트의 버전
description = 'Spring Boot first steps'

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)   // JDK 21 로 컴파일한다
	}
}

repositories {
	mavenCentral()   // 라이브러리를 내려받는 인터넷 저장소
}

dependencies {
	// implementation: 프로그램을 만들고 실행할 때 쓰는 라이브러리
	implementation 'org.springframework.boot:spring-boot-starter-thymeleaf'   // HTML 템플릿 엔진 (4장)
	implementation 'org.springframework.boot:spring-boot-starter-webmvc'      // 웹 서버(톰캣) + Spring MVC + JSON (1·3장)
	// testImplementation: 테스트 코드에서만 쓰는 라이브러리 (9장)
	testImplementation 'org.springframework.boot:spring-boot-starter-thymeleaf-test'
	testImplementation 'org.springframework.boot:spring-boot-starter-webmvc-test'
	testRuntimeOnly 'org.junit.platform:junit-platform-launcher'              // 테스트를 실행하는 도구 (JUnit)
}

tasks.named('test') {
	useJUnitPlatform()   // 테스트는 JUnit 5 로 돌린다
}
```

`spring-boot-starter-webmvc` 한 줄이 웹 서버(톰캣), 요청 처리(Spring MVC), JSON 변환(Jackson)을 모두 가져온다. 이것이 **스타터**다. `testImplementation` 은 테스트할 때만 쓰는 라이브러리다.

## 1-4. 시작점 - main 메서드

<!-- file: hello/src/main/java/com/example/hello/HelloApplication.java -->

```java
package com.example.hello;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 프로그램의 시작점 (1장).
 * @SpringBootApplication 하나가 세 가지를 켠다.
 *   1) 이 패키지(com.example.hello)와 그 아래 패키지에서 @Component·@Controller 등을 찾아 객체(빈)로 만든다
 *   2) 넣어 둔 라이브러리(web, thymeleaf ...)에 맞는 설정을 자동으로 한다 (내장 톰캣 서버 등)
 *   3) 이 클래스도 설정 클래스로 쓴다
 */
@SpringBootApplication
public class HelloApplication {

    // Java 프로그램의 시작 메서드. IntelliJ 에서 왼쪽의 ▶ 를 누르면 여기서부터 실행된다
    public static void main(String[] args) {
        SpringApplication.run(HelloApplication.class, args); // 내장 서버를 켜고 요청을 기다린다
    }
}
```

Spring Boot 프로그램도 보통의 Java 프로그램처럼 `main` 에서 시작한다. `SpringApplication.run` 이 스프링을 준비하고 내장 웹 서버를 켠다.

**@SpringBootApplication** 이 붙은 클래스는 패키지의 맨 위(`com.example.hello`)에 둔다. 스프링은 **이 클래스가 있는 패키지와 그 아래**에서만 `@Controller` 같은 클래스를 찾기 때문이다. 다른 패키지(예: `com.other`)에 만든 컨트롤러는 동작하지 않는다.

## 1-5. 첫 컨트롤러

**컨트롤러(controller)** 는 요청을 받아 처리하는 클래스다. `HelloController.java` 를 보자. (직접 만들 때는 `com.example.hello` 패키지에서 오른쪽 클릭 → **새로 만들기(New) → Java 클래스**)

<!-- file: hello/src/main/java/com/example/hello/HelloController.java -->

```java
package com.example.hello;   // 이 파일이 들어 있는 폴더(패키지). HelloApplication 과 같은 곳이라 자동으로 찾아진다

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 첫 컨트롤러 (1장).
 * @RestController: 메서드가 돌려준 값을 "그대로" 응답 본문으로 보낸다 (글자, JSON).
 *                  화면(HTML 템플릿)을 돌려주는 @Controller 와 다르다 (4장).
 * 스프링이 시작할 때 이 클래스의 객체를 하나 만들어(빈) 두고, 요청이 오면 알맞은 메서드를 부른다.
 */
@RestController
public class HelloController {

    // 브라우저에서 http://localhost:8080/hello 를 열면 이 메서드가 실행된다
    // @GetMapping("/hello"): "GET 방식으로 /hello 주소가 오면 이 메서드" 라는 표시
    @GetMapping("/hello")
    public String hello() {
        return "안녕하세요, Spring Boot!";   // 이 글자가 그대로 응답 본문이 된다 (Content-Type: text/plain)
    }

    // Map 이나 객체를 돌려주면 Spring 이 JSON 으로 바꿔서 보낸다 (Jackson 라이브러리)
    @GetMapping("/hello/json")
    public Map<String, Object> helloJson() {
        // Map.of(키, 값, 키, 값 ...) → {"message":"안녕하세요", "framework":"Spring Boot", "time":"..."}
        return Map.of(
                "message", "안녕하세요",
                "framework", "Spring Boot",
                "time", LocalDateTime.now().withNano(0).toString());   // 지금 시각. withNano(0): 소수점 아래 초는 버린다
    }
}
```

- **@RestController** - 이 클래스는 요청을 처리하는 컨트롤러이고, 메서드가 돌려준 값을 그대로 응답으로 보낸다.
- **@GetMapping("/hello")** - 주소 `/hello` 로 GET 요청(브라우저 주소 창으로 여는 것)이 오면 이 메서드를 실행한다.
- 메서드가 `String` 을 돌려주면 그 글자가, `Map` 이나 객체를 돌려주면 **JSON** 이 응답 본문이 된다.

## 1-6. 서버 켜기

1. `HelloApplication.java` 를 연다.
2. `main` 왼쪽(또는 클래스 이름 왼쪽)의 **초록색 ▶** 를 누르고 **'HelloApplication.main()' 실행** 을 고른다.

    ![▶ 를 누르면 나오는 메뉴 - 맨 위의 실행 (그림은 5장 게시판의 BoardApplication 에서 찍은 것)](../images/ij_b9_run_menu.jpg)

3. 아래쪽 **실행** 창에 로그가 올라온다. 마지막 즈음에 아래 두 줄이 보이면 서버가 켜진 것이다.

<!-- run: hello/start-log -->

```text
2026-12-01T10:48:48  INFO 932 --- [hello] [main] o.s.boot.tomcat.TomcatWebServer          : Tomcat started on port 8080 (http) with context path '/'
2026-12-01T10:48:48  INFO 932 --- [hello] [main] com.example.hello.HelloApplication       : Started HelloApplication in 1.78 seconds (process running for 2.25)
```

- `Tomcat started on port 8080` - 내장 웹 서버(톰캣)가 **8080 번 포트**에서 요청을 기다린다.
- `Started HelloApplication in 1.8 seconds` - 준비 끝.

한 번 실행한 뒤에는 위쪽 도구 막대의 ▶ (실행), ■ (중지), ↻ (다시 시작) 단추를 쓰면 된다.

![위쪽 도구 막대 - 실행 구성 이름과 ▶ ■ 단추](../images/ij_run_toolbar.jpg)

> **코드를 고치면 서버를 다시 시작**해야 반영된다 (↻ 또는 ■ 후 ▶). 다시 시작하지 않고 "왜 안 바뀌지?" 하는 일이 가장 흔하다.

> **`Port 8080 was already in use`** 로 실패하면 이미 다른 서버(전에 켠 것)가 8080 을 쓰고 있다. 실행 창의 ■ 로 이전 것을 끄거나, 부록 A 를 본다.

## 1-7. 브라우저로 확인

브라우저 주소 창에 다음을 열어 보자.

- http://localhost:8080/hello

![/hello 의 응답 - 메서드가 돌려준 글자가 그대로 보인다](../images/h1_hello.png)

- http://localhost:8080/hello/json

![/hello/json 의 응답 - Map 이 JSON 으로 바뀌었다](../images/h1_json.png)

`localhost` 는 "내 컴퓨터", `8080` 은 포트 번호다. 아무 주소(예: `/abc`)를 열면 `Whitelabel Error Page` 와 **404** 가 나온다. 그 주소를 처리하는 메서드가 없다는 뜻이다.

> Chrome 에서 JSON 이 한 줄로 길게 보이면 위쪽의 **보기 좋게 표시(Pretty-print)** 를 체크한다.

## 1-8. 실습

1. `HelloController` 에 `/bye` 로 오면 `"안녕히 가세요!"` 를 돌려주는 메서드를 더하고, 서버를 다시 시작해 확인하시오.
2. `/me` 로 오면 내 이름과 나이를 JSON 으로 돌려주는 메서드를 더하시오. (`Map.of("name", "홍길동", "age", 20)`)
3. `application.yml` 의 `server.port` 를 `9090` 으로 바꾸고 다시 시작하면 주소는 어떻게 바뀌나? 확인한 뒤 8080 으로 되돌리자.

## 정리

- Spring Boot = Spring + 내장 서버 + 스타터 + 자동 설정. `main` 하나로 서버가 켜진다.
- 코드는 `src/main/java`, 설정·템플릿은 `src/main/resources`, 라이브러리는 `build.gradle`.
- `@RestController` + `@GetMapping("/주소")` 메서드가 돌려준 값이 응답이 된다 (객체는 JSON).
- 코드를 고치면 서버를 다시 시작한다.

## 확인 문제

1. Spring Boot 프로젝트를 실행할 때 별도로 톰캣을 설치하지 않아도 되는 이유는?
2. `build.gradle` 의 `dependencies` 에는 무엇을 적나?
3. `com.example.hello` 에 `@SpringBootApplication` 이 있을 때, `com.example.controller` 패키지에 만든 컨트롤러는 동작할까?
4. 메서드가 `Map.of("a", 1)` 을 돌려주면 브라우저에는 무엇이 보이나?
5. 컨트롤러를 고쳤는데 브라우저 결과가 그대로다. 무엇을 잊었을까?
