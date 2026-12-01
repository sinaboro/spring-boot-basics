# 부록 A. 오류 해결

오류가 나면 IntelliJ 실행 창의 로그를 **아래에서 위로** 읽는다. 가장 아래쪽의 `Caused by:` 줄이 진짜 원인인 경우가 많다.

## A-1. 서버가 켜지지 않을 때

**`Web server failed to start. Port 8080 was already in use.`**

8080 번을 다른 서버가 쓰고 있다. 대부분 **전에 켜 둔 서버**(다른 프로젝트 창의 실행 포함)다. IntelliJ 실행 창의 ■ 로 끈다. 어디서 켰는지 모르겠으면:

**[PS]**

```powershell
netstat -ano | findstr :8080          # 8080 을 쓰는 프로그램의 PID (맨 오른쪽 숫자)
taskkill /PID 12345 /F                # 그 PID 를 끝낸다 (12345 자리에 위에서 본 숫자)
```

**`Connection to localhost:5435 refused`** / **`Failed to initialize JPA EntityManagerFactory`**

DB 에 접속하지 못했다. 1) Docker Desktop 이 켜져 있나 2) `docker compose ps` 로 `spring-basic-db` 가 `Up` 인가 3) `application.yml` 의 포트(5435)·사용자·비밀번호가 `docker-compose.yml` 과 같은가.

**`password authentication failed for user "board"`**

`docker-compose.yml` 의 비밀번호를 바꿨는데 예전 데이터(볼륨)가 남아 있으면 예전 비밀번호가 그대로다. 처음 켤 때의 값만 쓰이기 때문이다. `docker compose down -v` 후 `up -d`.

**`column "author_id" ... contains null values`** (10장)

9장까지의 글이 남아 있는데 글쓴이 열이 바뀌었다. `docker compose down -v` 후 `up -d` 로 DB 를 새로 시작한다 (10장 첫머리).

**`No qualifying bean of type '...' available`**

주입받으려는 빈이 없다. 1) 그 클래스에 `@Component`/`@Service`/`@Repository` 를 붙였나 2) 그 클래스가 `@SpringBootApplication` 클래스와 **같은 패키지 또는 그 아래**에 있나 (1-4).

**`No property 'titel' found for type 'Post'`**

쿼리 메서드 이름(`findByTitel...`)의 필드 이름이 엔티티와 다르다. 철자를 고친다.

**`Unsupported class file major version`** / **`invalid source release: 21`**

JDK 버전이 맞지 않는다. IntelliJ **파일 → 프로젝트 구조 → SDK** 를 21 로, **설정 → 빌드 도구 → Gradle → Gradle JVM** 도 21 로 맞춘다.

## A-2. 화면과 요청

| 증상 | 원인과 해결 |
|---|---|
| 코드를 고쳤는데 그대로다 | 서버를 다시 시작하지 않았다 (↻) |
| `Whitelabel Error Page` 404 | 그 주소의 컨트롤러 메서드가 없다. 주소 철자, `@GetMapping` 경로, 컨트롤러 패키지 위치 확인 |
| `Error resolving template [posts/lsit]` | 컨트롤러가 돌려준 템플릿 이름의 파일이 `templates` 에 없다 (철자, 폴더) |
| 템플릿에서 `Property or field 'titel' cannot be found` | `${post.titel}` 처럼 필드 이름이 틀렸다 |
| 400 `Bad Request` (폼 제출) | `@Valid` 다음에 `BindingResult` 가 없다 (8-3), 또는 숫자 칸에 글자가 들어갔다 |
| 405 `Method Not Allowed` | GET 으로 만든 주소에 POST 를 보냈거나 그 반대 (`method="post"`, `@PostMapping` 확인) |
| 415 `Unsupported Media Type` | API 에 JSON 을 보낼 때 `-H "Content-Type: application/json"` 을 빠뜨렸다 |
| 403 (폼 제출, 10장) | 폼에 `th:action` 을 쓰지 않아 CSRF 값이 빠졌다. `action=` 대신 `th:action=` |
| 로그인했는데 계속 로그인 화면 | 로그인 화면의 입력 칸 `name` 이 `username`, `password` 가 아니다 |

## A-3. curl 과 터미널

**한글이 `?쒕ぉ` 처럼 깨진다** - PowerShell 의 글자판이 UTF-8 이 아니다. `chcp 65001` 을 먼저 친다.

**`curl : 매개 변수 이름 'X'과(와) 일치하는 매개 변수를 찾을 수 없습니다.`** - `curl` 이 PowerShell 의 `Invoke-WebRequest` 로 실행됐다. **`curl.exe`** 라고 친다.

**`curl: (7) Failed to connect to localhost port 8080`** - 서버가 꺼져 있다.

**`.\gradlew.bat : 'JAVA_HOME' ...`** / **`ERROR: JAVA_HOME is not set`** - 터미널에서 Java 를 찾지 못한다. JDK 설치 때 JAVA_HOME 을 켰는지 확인하거나 (0-1), IntelliJ 의 Gradle 창(오른쪽 코끼리 아이콘) → **Tasks → verification → test** 를 두 번 눌러 IntelliJ 안에서 실행한다.

## A-4. Docker

| 증상 | 해결 |
|---|---|
| `error during connect` / `cannot find the file specified` | Docker Desktop 이 꺼져 있다. 켜고 고래 아이콘이 멈출 때까지 기다린다 |
| `port is already allocated` | 5435 를 다른 컨테이너가 쓴다. `docker ps` 로 찾아 끄거나 `docker-compose.yml` 의 앞쪽 포트 번호를 바꾼다 |
| `Conflict. The container name "/spring-basic-db" is already in use` | 같은 이름의 컨테이너가 남아 있다. `docker rm -f spring-basic-db` |
