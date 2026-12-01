"""Spring Boot 교안의 개념 그림 (make_figures.py 가 불러 쓴다)."""

from make_figures import (BLUE, EDGE, GREEN, GREY, LIGHT, NAVY, ORANGE, RED, arrow, box, canvas, save, text)

BROWN = "#9a5b13"
LIGHT["brown"] = "#f6ecdf"
EDGE["brown"] = BROWN


def fig_request():
    fig, ax = canvas(26, 8)
    box(ax, 0.5, 2.2, 5.6, 3.6, "브라우저\n\nlocalhost:8080/hello", "grey", 11)
    box(ax, 9.0, 0.6, 16.4, 6.8, "", "green")
    text(ax, 17.2, 6.85, "Spring Boot 서버 (내장 톰캣, 포트 8080)", 12, GREEN, True)
    box(ax, 9.8, 2.6, 5.0, 2.8, "DispatcherServlet\n\n주소에 맞는\n메서드 찾기", "blue", 10)
    box(ax, 16.4, 4.2, 8.2, 1.8, '@GetMapping("/hello")\nhello()', "orange", 10.5, mono=True)
    box(ax, 16.4, 1.4, 8.2, 1.8, '@GetMapping("/menus")\nlist()', "grey", 10.5, mono=True)
    arrow(ax, 6.2, 4.6, 9.7, 4.6, NAVY, "① 요청 GET /hello", 10, (0, 0.45))
    arrow(ax, 14.9, 4.5, 16.3, 5.0, ORANGE)
    arrow(ax, 9.7, 3.0, 6.2, 3.0, GREEN, "③ 응답", 10, (0, -0.45))
    text(ax, 20.5, 3.6, "② 실행", 10, ORANGE, True)
    save(fig, "fig_request")


def fig_project():
    fig, ax = canvas(26, 10.5)
    rows = [(0, "hello/", "프로젝트 폴더 (IntelliJ 로 여는 곳)", NAVY),
            (1, "build.gradle", "라이브러리 목록 (의존성)", BLUE),
            (1, "gradlew  gradlew.bat  gradle/", "Gradle 실행 파일 (설치하지 않아도 된다)", GREY),
            (1, "src/main/java/com/example/hello/", "Java 코드", BROWN),
            (2, "HelloApplication.java", "시작점 (main)", BROWN),
            (2, "HelloController.java  di/  menu/", "컨트롤러와 예제", BROWN),
            (1, "src/main/resources/", "Java 가 아닌 파일", BLUE),
            (2, "application.yml", "설정", BLUE),
            (2, "templates/  static/", "HTML 템플릿 (4장) / CSS·그림", BLUE),
            (1, "src/test/java/", "테스트 코드 (9장)", GREEN),
            (1, "build/", "컴파일 결과 (Gradle 이 만든다)", GREY)]
    y = 9.8
    for lvl, name, desc, c in rows:
        x = 0.8 + lvl * 1.2
        text(ax, x, y, name, 11.5, c, True, ha="left", mono=True)
        text(ax, 14.0, y, desc, 10.5, "#374151", ha="left")
        y -= 0.88
    save(fig, "fig_project")


def fig_di():
    fig, ax = canvas(26, 9)
    box(ax, 0.5, 0.5, 13.0, 8.0, "", "green", ls="--")
    text(ax, 7.0, 7.9, "스프링 컨테이너 (서버가 켜질 때 빈을 만들어 보관)", 11.5, GREEN, True)
    box(ax, 1.3, 4.6, 5.2, 2.2, "Calculator\n@Component", "brown", 11)
    box(ax, 7.4, 4.6, 5.4, 2.2, "ReportService\n@Service", "brown", 11)
    box(ax, 4.4, 1.2, 5.6, 2.2, "DiController\n@RestController", "brown", 11)
    arrow(ax, 6.6, 5.7, 7.3, 5.7, ORANGE, lw=2.2)
    arrow(ax, 10.1, 4.5, 8.6, 3.5, ORANGE, lw=2.2)
    text(ax, 5.2, 4.0, "넣어 준다 (주입)", 10, ORANGE, True)
    box(ax, 15.0, 4.8, 10.5, 3.2, "", "red")
    text(ax, 20.25, 7.4, "직접 만들 때", 11.5, RED, True)
    text(ax, 20.25, 6.0, "new Calculator() 를 쓰는 곳마다\n객체가 따로 생기고, 바꾸기 어렵다", 10.5)
    box(ax, 15.0, 0.8, 10.5, 3.2, "", "green")
    text(ax, 20.25, 3.4, "스프링에서", 11.5, GREEN, True)
    text(ax, 20.25, 2.0, "생성자 매개변수로 받기만 한다\n객체는 하나, 이어 주기는 스프링이", 10.5)
    save(fig, "fig_di")


def fig_http():
    fig, ax = canvas(26, 9)
    box(ax, 0.5, 0.6, 12.2, 7.8, "", "blue")
    text(ax, 6.6, 7.9, "요청 (Request)", 12.5, BLUE, True)
    lines = [("POST /api/menus HTTP/1.1", ORANGE), ("Host: localhost:8080", GREY),
             ("Content-Type: application/json", GREY), ("", GREY), ('{"name":"카푸치노",', GREEN),
             ('  "price":4500}', GREEN)]
    for i, (s, c) in enumerate(lines):
        text(ax, 1.0, 6.8 - i * 1.0, s, 10.5, c, True, ha="left", mono=True)
    box(ax, 13.6, 0.6, 12.0, 7.8, "", "green")
    text(ax, 19.6, 7.9, "응답 (Response)", 12.5, GREEN, True)
    lines = [("HTTP/1.1 201", ORANGE), ("Location: /api/menus/4", GREY), ("Content-Type: application/json", GREY),
             ("", GREY), ('{"id":4,"name":"카푸치노",', GREEN), ('  "price":4500}', GREEN)]
    for i, (s, c) in enumerate(lines):
        text(ax, 14.1, 6.8 - i * 1.0, s, 10.5, c, True, ha="left", mono=True)
    text(ax, 6.6, 1.1, "메서드 · 주소 · 머리(header) · 본문(body)", 10.5, "#374151")
    text(ax, 19.6, 1.1, "상태 코드 · 머리 · 본문", 10.5, "#374151")
    save(fig, "fig_http")


def fig_request_parts():
    fig, ax = canvas(26, 8.5)
    text(ax, 1.0, 6.6, "GET", 15, ORANGE, True, ha="left", mono=True)
    text(ax, 3.2, 6.6, "/api/menus/", 15, "#1f2937", True, ha="left", mono=True)
    text(ax, 10.0, 6.6, "2", 15, BLUE, True, ha="left", mono=True)
    text(ax, 11.0, 6.6, "?keyword=라테", 15, GREEN, True, ha="left", mono=True)
    text(ax, 10.3, 5.3, "@PathVariable Long id", 11, BLUE, True, mono=True)
    text(ax, 18.5, 5.3, "@RequestParam String keyword", 11, GREEN, True, mono=True)
    text(ax, 10.3, 4.6, "(주소가 /api/menus/{id} 일 때)", 9.5, GREY)
    box(ax, 1.0, 0.6, 24.0, 3.2, "", "orange")
    text(ax, 2.0, 3.1, "POST /api/menus   본문:", 12, ORANGE, True, ha="left", mono=True)
    text(ax, 2.0, 1.8, '{"name": "카푸치노", "price": 4500}', 12.5, "#1f2937", True, ha="left", mono=True)
    arrow(ax, 13.8, 1.9, 15.8, 1.9, ORANGE)
    text(ax, 16.1, 1.9, "@RequestBody MenuRequest", 11.5, ORANGE, True, ha="left", mono=True)
    save(fig, "fig_request_parts")


def fig_mvc():
    fig, ax = canvas(26, 9.5)
    box(ax, 0.4, 4.9, 4.6, 2.4, "브라우저\nGET /menus", "grey", 11)
    box(ax, 6.8, 4.9, 5.6, 2.4, "@Controller\nlist(Model)", "brown", 11)
    box(ax, 14.2, 6.7, 5.0, 2.2, "Model\nmenus = [...]", "orange", 11)
    box(ax, 14.2, 3.4, 5.0, 2.2, '"menus/list"\n(템플릿 이름)', "blue", 10.5)
    box(ax, 20.9, 4.9, 4.7, 2.4, "Thymeleaf\nlist.html 에\n값 채우기", "green", 10.5)
    arrow(ax, 5.1, 6.1, 6.7, 6.1, NAVY)
    arrow(ax, 12.5, 6.7, 14.1, 7.5, ORANGE)
    arrow(ax, 12.5, 5.5, 14.1, 4.6, BLUE)
    arrow(ax, 19.3, 7.7, 20.8, 6.7, ORANGE)
    arrow(ax, 19.3, 4.4, 20.8, 5.5, BLUE)
    arrow(ax, 23.2, 4.8, 2.7, 4.8, GREEN, rad=-0.25)
    text(ax, 13, 1.3, "완성된 HTML 을 브라우저로", 10.5, GREEN, True)
    save(fig, "fig_mvc")


def fig_prg():
    fig, ax = canvas(26, 7.5)
    steps = [("POST /menus\n(폼 등록)", "orange"), ("302 redirect\nLocation: /menus", "blue"),
             ("GET /menus\n(브라우저가 저절로)", "green"), ("목록 화면", "grey")]
    for i, (s, c) in enumerate(steps):
        x = 0.6 + i * 6.4
        box(ax, x, 3.4, 5.2, 2.4, s, c, 11)
        if i:
            arrow(ax, x - 1.1, 4.6, x - 0.1, 4.6, NAVY)
    text(ax, 13, 1.9, "새로고침(F5)하면 마지막 요청인 GET /menus 만 다시 간다 → 두 번 저장되지 않는다", 11.5, GREEN, True)
    text(ax, 13, 0.9, "POST · Redirect · Get  =  PRG 패턴", 11, NAVY)
    save(fig, "fig_prg")


def fig_entity():
    fig, ax = canvas(26, 9)
    box(ax, 0.5, 1.0, 10.5, 7.4, "", "brown")
    text(ax, 5.75, 7.8, "@Entity  class Post", 12.5, BROWN, True, mono=True)
    fields = ["@Id Long id", "String title", "String content", "String author", "int viewCount",
              "LocalDateTime createdAt"]
    for i, f in enumerate(fields):
        text(ax, 1.2, 6.6 - i * 0.92, f, 11, "#1f2937", ha="left", mono=True)
    box(ax, 15.0, 1.0, 10.5, 7.4, "", "blue")
    text(ax, 20.25, 7.8, "테이블  posts", 12.5, BLUE, True)
    cols = ["id  bigint (PK)", "title  varchar(100)", "content  varchar(4000)", "author  varchar(30)",
            "view_count  integer", "created_at  timestamp(6)"]
    for i, c in enumerate(cols):
        text(ax, 15.6, 6.6 - i * 0.92, c, 11, "#1f2937", ha="left", mono=True)
        arrow(ax, 10.4, 6.6 - i * 0.92, 15.3, 6.6 - i * 0.92, GREY, lw=1.0)
    text(ax, 13, 0.4, "객체 하나 = 행 하나   ·   viewCount → view_count (밑줄 이름으로)", 10.5, NAVY)
    save(fig, "fig_entity")


def fig_layers():
    fig, ax = canvas(26, 7.5)
    items = [("브라우저 /\n앱", "grey"), ("PostController\n요청·응답", "brown"), ("PostService\n업무·트랜잭션", "orange"),
             ("PostRepository\nDB 다루기", "blue"), ("PostgreSQL", "green")]
    for i, (s, c) in enumerate(items):
        x = 0.4 + i * 5.2
        box(ax, x, 3.6, 4.4, 2.6, s, c, 11)
        if i:
            arrow(ax, x - 0.75, 5.3, x - 0.05, 5.3, NAVY, lw=1.6)
            arrow(ax, x - 0.05, 4.4, x - 0.75, 4.4, GREEN, lw=1.6)
    text(ax, 8.0, 2.6, "PostForm (입력 DTO) →", 10.5, NAVY, True)
    text(ax, 8.0, 1.7, "← PostResponse (출력 DTO)", 10.5, GREEN, True)
    text(ax, 18.9, 2.6, "Post (엔티티) 는 서비스·저장소 안에서만", 10.5, BROWN, True)
    save(fig, "fig_layers")


def fig_two_controllers():
    fig, ax = canvas(26, 8)
    box(ax, 0.5, 4.6, 5.6, 2.4, "브라우저\n(사람)", "grey", 11)
    box(ax, 0.5, 0.8, 5.6, 2.4, "React · 앱\ncurl", "grey", 11)
    box(ax, 8.0, 4.6, 6.8, 2.4, "PostController\nHTML 화면", "brown", 11)
    box(ax, 8.0, 0.8, 6.8, 2.4, "PostApiController\nJSON (9장)", "orange", 11, True)
    box(ax, 17.2, 2.7, 4.2, 2.4, "PostService", "blue", 11.5, True)
    box(ax, 22.6, 2.7, 3.0, 2.4, "DB", "green", 11.5)
    arrow(ax, 6.2, 5.8, 7.9, 5.8, NAVY)
    arrow(ax, 6.2, 2.0, 7.9, 2.0, NAVY)
    arrow(ax, 14.9, 5.6, 17.1, 4.4, NAVY)
    arrow(ax, 14.9, 2.2, 17.1, 3.4, NAVY)
    arrow(ax, 21.5, 3.9, 22.5, 3.9, NAVY)
    text(ax, 19.3, 6.6, "서비스는 그대로 함께 쓴다", 11, BLUE, True)
    save(fig, "fig_two_controllers")


def fig_security():
    fig, ax = canvas(26, 8.5)
    box(ax, 0.4, 3.0, 4.4, 2.4, "요청\nGET /posts/new", "grey", 10.5)
    box(ax, 6.6, 0.8, 7.8, 6.8, "", "red")
    text(ax, 10.5, 7.0, "Spring Security 필터", 12, RED, True)
    box(ax, 7.2, 4.4, 6.6, 1.8, "① 인증: 로그인했나?", "red", 10.5, fill=False)
    box(ax, 7.2, 1.6, 6.6, 1.8, "② 인가: 이 주소에\n들어가도 되나?", "red", 10.5, fill=False)
    box(ax, 17.0, 4.6, 8.6, 2.2, "통과 → 컨트롤러", "green", 11)
    box(ax, 17.0, 1.4, 8.6, 2.2, "로그인 안 함 → /login 으로\n(API 는 401)", "orange", 10.5)
    arrow(ax, 4.9, 4.2, 6.5, 4.2, NAVY)
    arrow(ax, 14.5, 5.3, 16.9, 5.6, GREEN)
    arrow(ax, 14.5, 2.5, 16.9, 2.5, ORANGE)
    text(ax, 13, 0.25, "글쓴이 검사(남의 글 → 403)는 서비스에서 한 번 더", 10.5, NAVY, True)
    save(fig, "fig_security")


def fig_many_to_one():
    fig, ax = canvas(26, 8)
    box(ax, 0.5, 1.0, 12.0, 6.4, "", "blue")
    text(ax, 6.5, 6.85, "posts (글 - Many)", 12, BLUE, True)
    rows = [("id", "title", "author_id"), ("1", "Spring Boot 시작하기", "1"), ("2", "의존성 주입이란", "1"),
            ("3", "JPA 엔티티 만들기", "2")]
    for i, (a, b, c) in enumerate(rows):
        y = 5.8 - i * 1.2
        text(ax, 1.0, y, a, 10.5, "#1f2937", i == 0, ha="left", mono=True)
        text(ax, 2.4, y, b, 10.5, "#1f2937", i == 0, ha="left")
        text(ax, 9.8, y, c, 10.5, ORANGE, True, ha="left", mono=True)
    box(ax, 15.0, 2.0, 10.5, 4.2, "", "green")
    text(ax, 20.25, 5.65, "members (회원 - One)", 12, GREEN, True)
    for i, (a, b, c) in enumerate([("id", "username", "name"), ("1", "hong", "홍길동"), ("2", "kim", "김철수")]):
        y = 4.6 - i * 1.0
        text(ax, 15.6, y, a, 10.5, GREEN if i else "#1f2937", True, ha="left", mono=True)
        text(ax, 17.6, y, b, 10.5, "#1f2937", i == 0, ha="left", mono=True)
        text(ax, 21.2, y, c, 10.5, "#1f2937", i == 0, ha="left")
    arrow(ax, 10.6, 4.6, 15.4, 3.6, ORANGE, "외래 키", 10, (0, 0.45))
    arrow(ax, 10.6, 2.2, 15.4, 2.6, ORANGE)
    text(ax, 13, 0.35, "@ManyToOne Member author  →  posts.author_id  →  members.id", 11, NAVY, True, mono=True)
    save(fig, "fig_many_to_one")


ALL = [fig_request, fig_project, fig_di, fig_http, fig_request_parts, fig_mvc, fig_prg, fig_entity, fig_layers,
       fig_two_controllers, fig_security, fig_many_to_one]
