"""두 번째로 더한 개념 그림 (make_figures.py 가 불러 쓴다).
본 교안(fig_scan ...), Thymeleaf 교안(fig_t_*), JPA 교안(fig_j_*) 에서 설명이 그림 없이 길던 곳에 쓴다."""

from make_figures import (BLUE, EDGE, GREEN, GREY, LIGHT, NAVY, ORANGE, PURPLE, RED, arrow, box, canvas, save,
                          text)

BROWN = "#9a5b13"
LIGHT["brown"] = "#f6ecdf"
EDGE["brown"] = BROWN
INK = "#1f2937"


def lines(ax, x, y, rows, size=10.5, step=0.75, mono=True):
    for i, (s, c) in enumerate(rows):
        text(ax, x, y - i * step, s, size, c, ha="left", mono=mono)


# ================================================================ 본 교안
def fig_scan():
    """2장: @SpringBootApplication 이 패키지를 훑어 빈을 만든다"""
    fig, ax = canvas(26, 10)
    box(ax, 0.4, 0.5, 13.4, 9.0, "", "grey", fill=False)
    text(ax, 7.1, 9.0, "com.example.hello  (HelloApplication 이 있는 패키지와 그 아래)", 10.5, NAVY, True)
    box(ax, 0.9, 7.0, 12.4, 1.3, "@SpringBootApplication  HelloApplication", "navy", 10.5, True, mono=True)
    files = [("@RestController  HelloController", True), ("di/  @Component  Calculator", True),
             ("di/  @Service  ReportService", True), ("menu/  @Component  MenuStore", True),
             ("menu/  record Menu  (표시 없음)", False)]
    for i, (s, on) in enumerate(files):
        y = 5.6 - i * 1.05
        box(ax, 1.4, y, 11.4, 0.8, s, "green" if on else "grey", 10, mono=True, fill=on)
    arrow(ax, 13.9, 4.6, 16.4, 4.6, GREEN, "① 찾기", 10, (0, 0.4), lw=2.2)
    box(ax, 16.6, 0.5, 9.0, 9.0, "", "green", ls="--")
    text(ax, 21.1, 9.0, "② 스프링 컨테이너", 11.5, GREEN, True)
    for i, s in enumerate(["helloController", "calculator", "reportService", "menuStore"]):
        box(ax, 17.4, 7.2 - i * 1.6, 7.4, 1.1, s, "brown", 10.5, mono=True)
    text(ax, 21.1, 0.95, "객체를 하나씩 만들어 보관 (빈)", 10, GREEN)
    text(ax, 7.1, 0.95, "표시(@Component 등)가 없는 클래스는 빈이 되지 않는다", 9.8, GREY)
    save(fig, "fig_scan")


def fig_status():
    """3장: HTTP 상태 코드 네 무리"""
    fig, ax = canvas(26, 8.5)
    groups = [("2xx  성공", "green", ["200 OK  잘 됐다", "201 Created  새로 만들었다", "204 No Content  본문 없음"]),
              ("3xx  다른 곳으로", "blue", ["302 Found  이 주소로 다시 가라", "(redirect: 가 보내는 것)"]),
              ("4xx  요청이 틀렸다", "orange", ["400 Bad Request  값이 잘못", "401  로그인 필요", "403  권한 없음",
                                           "404 Not Found  없다"]),
              ("5xx  서버가 틀렸다", "red", ["500 Internal Server Error", "코드의 예외 → 로그 확인"])]
    for i, (title, c, rows) in enumerate(groups):
        x = 0.4 + i * 6.45
        box(ax, x, 0.5, 6.05, 7.4, "", c)
        text(ax, x + 3.0, 7.3, title, 12, EDGE[c], True)
        for j, r in enumerate(rows):
            text(ax, x + 0.35, 6.1 - j * 1.15, r, 9.8, INK, ha="left")
    save(fig, "fig_status")


def fig_crud_flow():
    """7장: 게시판 화면과 주소의 흐름"""
    fig, ax = canvas(26, 11)
    top, bot, w, h = 7.4, 2.6, 5.6, 2.5
    xs = [0.4, 6.8, 13.2, 19.8]
    box(ax, xs[0], top, w, h, "글쓰기 화면\nGET /posts/new", "blue", 10.5, True)
    box(ax, xs[1], top, w, h, "목록\nGET /posts", "blue", 11, True)
    box(ax, xs[2], top, w, h, "읽기\nGET /posts/{id}", "blue", 11, True)
    box(ax, xs[3], top, w, h, "고치기 화면\nGET /posts/{id}/edit", "blue", 10, True)
    box(ax, xs[1], bot, w, h, "지우기 (POST)\n/posts/{id}/delete", "red", 10)
    box(ax, xs[3], bot, w, h, "저장 (POST)\n/posts  또는\n/posts/{id}/edit", "orange", 10)
    arrow(ax, xs[1] - 0.05, 8.65, xs[0] + w + 0.05, 8.65, NAVY, "글쓰기", 9.5, (0, 0.4))
    arrow(ax, xs[1] + w + 0.05, 8.65, xs[2] - 0.05, 8.65, NAVY, "제목", 9.5, (0, 0.4))
    arrow(ax, xs[2] + w + 0.05, 8.65, xs[3] - 0.05, 8.65, NAVY, "고치기", 9.5, (0, 0.4))
    arrow(ax, 15.2, top - 0.05, 11.0, bot + h + 0.05, RED, "지우기", 9.5, (0.3, 0.3))            # 읽기 → 지우기
    arrow(ax, 9.6, bot + h + 0.05, 9.6, top - 0.05, GREEN, "redirect\n목록으로", 9, (-1.1, 0), ls="--")   # 지우기 → 목록
    arrow(ax, 22.6, top - 0.05, 22.6, bot + h + 0.05, ORANGE, "저장", 9.5, (0.7, 0))             # 고치기 → 저장
    arrow(ax, 20.6, bot + h + 0.05, 17.0, top - 0.05, GREEN, "redirect\n읽기로", 9, (-0.4, -0.2), ls="--")  # 저장 → 읽기
    # 글쓰기 화면 → 저장: 아래쪽으로 돌아가는 선
    ax.plot([3.2, 3.2, 21.4], [top - 0.05, 1.5, 1.5], color=ORANGE, lw=1.8)
    arrow(ax, 21.4, 1.5, 21.4, bot - 0.02, ORANGE)
    text(ax, 12.0, 1.85, "등록", 9.5, ORANGE, True)
    text(ax, 13, 0.55, "파란 상자 = 화면(GET)   빨강·주황 = 바꾸는 요청(POST) → 끝나면 초록 점선 redirect", 10.5, NAVY, True)
    save(fig, "fig_crud_flow")


def fig_paging():
    """7장·Thymeleaf 8장: 주소의 page/size → Pageable → SQL → Page → 쪽 번호 링크"""
    fig, ax = canvas(26, 10.5)
    box(ax, 0.4, 7.4, 7.0, 2.4, "/posts?page=1\n&keyword=JPA", "grey", 11, mono=True)
    box(ax, 9.4, 7.4, 7.4, 2.4, "Pageable\npage=1, size=10\nsort=id DESC", "orange", 10.5, mono=True)
    box(ax, 18.8, 7.4, 6.8, 2.4, "SQL\n... order by id desc\noffset 10 rows\nfetch first 10 rows", "blue", 9.5,
        mono=True)
    arrow(ax, 7.5, 8.6, 9.3, 8.6, NAVY, "Spring", 9.5, (0, 0.4))
    arrow(ax, 16.9, 8.6, 18.7, 8.6, NAVY, "JPA", 9.5, (0, 0.4))
    box(ax, 9.4, 2.6, 7.4, 3.4, "", "green")
    text(ax, 13.1, 5.45, "Page", 11.5, GREEN, True, mono=True)
    lines(ax, 9.8, 4.6, [("content  11~20번째 글", INK), ("number = 1  (0부터)", INK), ("totalPages = 3", INK)],
          9.8, 0.72)
    arrow(ax, 19.6, 7.3, 16.9, 6.1, BLUE, "결과 + count", 9.5, (0.6, 0.35))
    box(ax, 18.8, 2.6, 6.8, 3.4, "", "grey")
    text(ax, 22.2, 5.45, "화면의 쪽 번호", 11, NAVY, True)
    for i, n in enumerate(["1", "2", "3"]):
        box(ax, 19.5 + i * 2.0, 3.2, 1.5, 1.3, n, "green" if n == "2" else "grey", 12, n == "2")
    arrow(ax, 16.9, 4.3, 18.7, 4.3, GREEN, "th:each", 9.5, (0, 0.4))
    text(ax, 13, 1.3, "page 는 0 부터: page=1 은 두 번째 쪽 → 화면에는 i + 1 로 \"2\" 를 보여 준다", 10.5, NAVY, True)
    text(ax, 3.9, 5.6, "offset = page × size\n= 1 × 10 = 10\n(앞의 10개를 건너뛴다)", 10, BLUE)
    save(fig, "fig_paging")


def fig_flash():
    """7장: flash 값은 redirect 다음 요청 한 번만"""
    fig, ax = canvas(26, 8.5)
    steps = [("① POST /posts\n저장\naddFlashAttribute\n(\"message\", ...)", "orange"),
             ("② 302 redirect\n/posts/24\nflash 값은 잠시\n세션에 맡긴다", "blue"),
             ("③ GET /posts/24\nflash 값이 Model 에\n→ 초록 알림 띠", "green"),
             ("④ 새로고침\nGET /posts/24\nflash 값 없음\n→ 알림 없음", "grey")]
    for i, (s, c) in enumerate(steps):
        x = 0.4 + i * 6.45
        box(ax, x, 2.4, 5.6, 4.6, s, c, 10.5)
        if i:
            arrow(ax, x - 0.8, 4.7, x - 0.05, 4.7, NAVY, lw=2)
    text(ax, 13, 1.1, "Model 은 요청 하나가 끝나면 사라진다 → redirect 를 건너 넘길 값은 flash 로", 11, NAVY, True)
    text(ax, 13, 7.8, "flash attribute - redirect 다음 화면에 딱 한 번", 12, NAVY, True)
    save(fig, "fig_flash")


def fig_valid_flow():
    """8장: @Valid → BindingResult → 다시 그리기 / redirect"""
    fig, ax = canvas(26, 9)
    box(ax, 0.4, 5.6, 5.6, 2.6, "폼 보내기\nPOST /posts\ntitle= (비었음)", "grey", 10.5)
    box(ax, 7.4, 5.6, 6.4, 2.6, "PostForm 에 담기\n@NotBlank 검사\n(@Valid)", "orange", 10.5)
    box(ax, 15.2, 5.6, 5.0, 2.6, "BindingResult\n오류 목록", "purple", 10.5)
    arrow(ax, 6.1, 6.9, 7.3, 6.9, NAVY, lw=2)
    arrow(ax, 13.9, 6.9, 15.1, 6.9, NAVY, lw=2)
    box(ax, 21.4, 6.2, 4.2, 1.6, "hasErrors()?", "navy", 11, True)
    arrow(ax, 20.3, 6.9, 21.3, 6.9, NAVY, lw=2)
    box(ax, 9.0, 0.5, 8.6, 3.4, "있다 → return \"posts/form\"\n같은 화면을 다시 그린다\n쓴 값 + 빨간 오류 글", "red", 10.5)
    box(ax, 18.6, 0.5, 7.0, 3.4, "없다 → 저장 후\nredirect:/posts/24", "green", 10.5)
    arrow(ax, 22.6, 6.1, 21.6, 4.0, GREEN, "아니오", 9.5, (0.9, 0))
    arrow(ax, 21.8, 6.1, 15.0, 4.0, RED, "예", 9.5, (0.4, -0.45))
    text(ax, 3.2, 2.2, "검증은 반드시 서버에서\n(브라우저 required 는\n건너뛸 수 있다)", 10, NAVY, True)
    save(fig, "fig_valid_flow")


def fig_advice():
    """8장: 예외 → @ControllerAdvice → 오류 화면"""
    fig, ax = canvas(26, 8)
    box(ax, 0.4, 4.4, 5.0, 2.4, "GET /posts/999", "grey", 11, mono=True)
    box(ax, 6.8, 4.4, 5.6, 2.4, "PostController\n→ PostService", "brown", 10.5)
    box(ax, 13.8, 4.4, 5.4, 2.4, "throw\nPostNotFoundException", "red", 10)
    box(ax, 20.6, 4.4, 5.0, 2.4, "@ControllerAdvice\n@ExceptionHandler", "purple", 10)
    arrow(ax, 5.5, 5.6, 6.7, 5.6, NAVY, lw=2)
    arrow(ax, 12.5, 5.6, 13.7, 5.6, NAVY, lw=2)
    arrow(ax, 19.3, 5.6, 20.5, 5.6, RED, "잡는다", 9.5, (0, 0.45), lw=2)
    box(ax, 13.8, 0.5, 11.8, 2.6, "404 상태 + error/404.html\n\"999번 글이 없습니다.\"", "orange", 11)
    arrow(ax, 23.1, 4.3, 21.0, 3.2, ORANGE, lw=2)
    text(ax, 6.0, 1.8, "컨트롤러마다 try-catch 를 쓰지 않고\n예외 처리를 한 클래스에 모은다", 10.5, NAVY, True)
    save(fig, "fig_advice")


def fig_test_kinds():
    """9장: @DataJpaTest 와 @SpringBootTest + MockMvc 가 띄우는 범위"""
    fig, ax = canvas(26, 9)
    layers = [("MockMvc (가짜 요청)", "grey"), ("Controller", "brown"), ("Service", "orange"), ("Repository", "blue"),
              ("H2 (메모리 DB)", "green")]
    for col, (x, title, upto, c) in enumerate([(0.6, "@DataJpaTest  저장소 테스트", 3, "blue"),
                                               (13.6, "@SpringBootTest + MockMvc  API 테스트", 0, "orange")]):
        box(ax, x, 0.2, 11.8, 8.4, "", c, ls="--")
        text(ax, x + 5.9, 8.05, title, 11.5, EDGE[c], True)
        for i, (name, lc) in enumerate(layers):
            on = i >= upto
            box(ax, x + 1.0, 6.4 - i * 1.25, 9.8, 0.95, name, lc if on else "grey", 10.5, on, fill=on,
                tcolor=INK if on else "#b0b5bc")
    text(ax, 6.5, 0.65, "JPA 부분만 켠다 - 빠르다", 10, BLUE, True)
    text(ax, 19.5, 0.65, "스프링을 통째로 켠다 - 요청부터 DB 까지", 10, ORANGE, True)
    save(fig, "fig_test_kinds")


# ================================================================ Thymeleaf 교안
def fig_t_xss():
    fig, ax = canvas(26, 9)
    box(ax, 0.4, 6.6, 25.2, 1.9, "", "grey")
    text(ax, 0.9, 7.55, "사용자가 쓴 글:  <script>alert('해킹')</script>안녕하세요", 11, INK, ha="left", mono=True)
    box(ax, 0.4, 0.5, 12.2, 5.4, "", "green")
    text(ax, 6.5, 5.3, 'th:text  (이스케이프)', 12, GREEN, True, mono=True)
    lines(ax, 0.8, 4.2, [("&lt;script&gt;alert(...)", INK), ("&lt;/script&gt;안녕하세요", INK)], 10)
    text(ax, 6.5, 1.6, "브라우저: 글자로만 보여 준다\n→ 안전", 11, GREEN, True)
    box(ax, 13.4, 0.5, 12.2, 5.4, "", "red")
    text(ax, 19.5, 5.3, 'th:utext  (그대로)', 12, RED, True, mono=True)
    lines(ax, 13.8, 4.2, [("<script>alert(...)", INK), ("</script>안녕하세요", INK)], 10)
    text(ax, 19.5, 1.6, "브라우저: 스크립트를 실행한다\n→ 남의 쿠키를 훔칠 수 있다 (XSS)", 11, RED, True)
    arrow(ax, 8.0, 6.5, 6.5, 6.0, GREEN, lw=2)
    arrow(ax, 18.0, 6.5, 19.5, 6.0, RED, lw=2)
    save(fig, "fig_t_xss")


def fig_t_datefmt():
    fig, ax = canvas(26, 7.5)
    text(ax, 13, 6.8, "#temporals.format(now, 'yyyy-MM-dd HH:mm:ss')", 12, INK, True, mono=True)
    parts = [("yyyy", "2026", "연", BLUE), ("-", "-", "", GREY), ("MM", "12", "월 (대문자)", ORANGE), ("-", "-", "", GREY),
             ("dd", "03", "일", BLUE), (" ", " ", "", GREY), ("HH", "14", "시 0~23", GREEN), (":", ":", "", GREY),
             ("mm", "05", "분 (소문자)", RED), (":", ":", "", GREY), ("ss", "09", "초", GREEN)]
    x = 1.0
    for pat, val, name, c in parts:
        w = 0.8 if len(pat.strip()) <= 1 else 2.2
        if len(pat.strip()) > 1:
            box(ax, x, 3.9, w, 1.4, pat, "grey", 12, True, mono=True, tcolor=c, fill=False)
            arrow(ax, x + w / 2, 3.8, x + w / 2, 2.9, c, lw=1.4)
            text(ax, x + w / 2, 2.4, val, 13, c, True, mono=True)
            text(ax, x + w / 2, 1.5, name, 9.5, c)
        else:
            text(ax, x + w / 2, 4.6, pat, 14, GREY, True, mono=True)
            text(ax, x + w / 2, 2.4, val, 13, GREY, True, mono=True)
        x += w + 0.3
    text(ax, 13, 0.5, "MM(월) 과 mm(분) 을 바꿔 쓰면 \"2026-05-03\" 처럼 분이 월 자리에 들어간다", 10.5, RED, True)
    save(fig, "fig_t_datefmt")


def fig_t_checkbox():
    fig, ax = canvas(26, 9)
    box(ax, 0.4, 5.4, 12.2, 3.2, "", "blue")
    text(ax, 6.5, 8.0, "꼬리표 '입문', '웹' 을 골랐다", 11.5, BLUE, True)
    lines(ax, 0.8, 6.9, [("tags=입문&_tags=on", INK), ("&tags=웹&_tags=on ...", INK)], 10.5)
    arrow(ax, 12.7, 7.0, 14.3, 7.0, BLUE, lw=2)
    box(ax, 14.4, 5.4, 11.2, 3.2, "tags = [입문, 웹]", "blue", 12, True, mono=True)
    box(ax, 0.4, 0.6, 12.2, 3.2, "", "orange")
    text(ax, 6.5, 3.2, "하나도 고르지 않았다", 11.5, ORANGE, True)
    lines(ax, 0.8, 2.1, [("_tags=on&_tags=on ...", INK), ("(tags 는 아예 오지 않는다)", GREY)], 10.5)
    arrow(ax, 12.7, 2.2, 14.3, 2.2, ORANGE, lw=2)
    box(ax, 14.4, 0.6, 11.2, 3.2, "tags = [ ]  (빈 목록)\n_tags 가 와서 \"칸은 있었는데 비었다\" 로 안다",
        "orange", 10.5)
    save(fig, "fig_t_checkbox")


# ================================================================ JPA 교안
def fig_j_enum():
    fig, ax = canvas(26, 9.5)
    box(ax, 0.4, 0.5, 12.4, 8.5, "", "red")
    text(ax, 6.6, 8.4, "ORDINAL (기본값) - 순서 번호", 12, RED, True)
    lines(ax, 0.9, 7.2, [("enum Role { USER, ADMIN }", INK), ("  hong → role = 0 (USER)", INK)], 10.5)
    text(ax, 6.6, 5.2, "나중에 맨 앞에 GUEST 를 끼웠다", 10.5, ORANGE, True)
    lines(ax, 0.9, 4.2, [("enum Role { GUEST, USER, ADMIN }", INK), ("  DB 의 0 → 이제 GUEST !", RED)], 10.5)
    text(ax, 6.6, 1.4, "저장된 값의 뜻이 몰래 바뀐다", 11, RED, True)
    box(ax, 13.6, 0.5, 12.0, 8.5, "", "green")
    text(ax, 19.6, 8.4, "STRING - 이름 글자", 12, GREEN, True)
    lines(ax, 14.1, 7.2, [("@Enumerated(EnumType.STRING)", ORANGE), ("  hong → role = 'USER'", INK)], 10.5)
    text(ax, 19.6, 5.2, "GUEST 를 어디에 끼워도", 10.5, GREEN, True)
    lines(ax, 14.1, 4.2, [("  DB 의 'USER' → 그대로 USER", GREEN)], 10.5)
    text(ax, 19.6, 1.4, "늘 STRING 을 쓴다", 11, GREEN, True)
    save(fig, "fig_j_enum")


def fig_j_mapped():
    fig, ax = canvas(26, 9.5)
    box(ax, 7.6, 6.4, 10.8, 2.6, "", "purple", ls="--")
    text(ax, 13, 8.45, "@MappedSuperclass  BaseTimeEntity", 11, PURPLE, True, mono=True)
    text(ax, 13, 7.2, "createdAt · updatedAt   (테이블은 없다)", 10.5, INK)
    for x, name, cols in [(0.6, "Member", ["id", "username", "name", "role"]),
                          (13.8, "Post", ["id", "title", "content", "author_id", "view_count"])]:
        box(ax, x, 0.5, 11.6, 4.6, "", "blue")
        text(ax, x + 5.8, 4.55, f"@Entity {name}  →  {name.lower()}s 테이블", 11, BLUE, True, mono=True)
        text(ax, x + 0.5, 3.5, " · ".join(cols), 10, INK, ha="left", mono=True)
        text(ax, x + 0.5, 2.4, "+ created_at · updated_at", 10.5, PURPLE, True, ha="left", mono=True)
        text(ax, x + 5.8, 1.2, "(물려받은 열이 더해진다)", 9.5, GREY)
        arrow(ax, 13 if x < 5 else 13, 6.3, x + 5.8, 5.2, PURPLE, "extends", 9.5, (0, 0.3))
    save(fig, "fig_j_mapped")


def fig_j_tx_proxy():
    fig, ax = canvas(26, 10)
    box(ax, 0.4, 6.4, 5.4, 2.4, "컨트롤러·테스트\npostService.edit()", "grey", 10.5)
    box(ax, 7.6, 4.2, 18.0, 5.4, "", "orange", ls="--")
    text(ax, 16.6, 9.0, "스프링이 감싼 대리 객체 (프록시)", 11.5, ORANGE, True)
    box(ax, 8.2, 6.4, 5.6, 2.0, "① 트랜잭션 시작", "orange", 10.5)
    box(ax, 15.0, 4.8, 10.0, 3.6, "", "brown")
    text(ax, 20.0, 7.9, "진짜 PostService", 11, BROWN, True)
    lines(ax, 15.4, 6.9, [("edit() { ... }", INK), ("  this.write()  ← 안에서 부르면", RED),
                          ("  프록시를 거치지 않는다", RED)], 10, 0.72)
    arrow(ax, 5.9, 7.6, 8.1, 7.4, NAVY, lw=2)
    arrow(ax, 13.9, 7.4, 14.9, 7.0, NAVY, lw=2)
    box(ax, 8.2, 4.6, 5.6, 1.4, "③ commit / rollback", "orange", 10)
    arrow(ax, 14.9, 5.4, 13.9, 5.3, NAVY, "② 끝", 9.5, (0, 0.35), lw=1.6)
    text(ax, 13, 2.6, "@Transactional 은 바깥에서 프록시를 거쳐 부를 때만 동작한다", 11.5, NAVY, True)
    text(ax, 13, 1.4, "그래서 public 메서드에 붙이고, 같은 클래스 안에서 this.xxx() 로 부르면 새 트랜잭션이 열리지 않는다", 10, GREY)
    save(fig, "fig_j_tx_proxy")


def fig_j_bulk():
    fig, ax = canvas(26, 9)
    box(ax, 0.4, 0.5, 11.6, 8.0, "", "green")
    text(ax, 6.2, 7.9, "영속성 컨텍스트 (1차 캐시)", 11.5, GREEN, True)
    box(ax, 1.4, 4.6, 9.6, 2.2, "Post 6\nviewCount = 200  ← 옛 값", "orange", 11)
    text(ax, 6.2, 2.4, "clearAutomatically = true\n→ 비운다 → 다시 SELECT", 10.5, GREEN, True)
    box(ax, 19.0, 2.0, 6.6, 5.0, "DB\nposts\nview_count = 0", "blue", 11.5)
    arrow(ax, 12.2, 7.6, 18.9, 5.6, RED, "update posts set view_count = 0\n(벌크 연산 - 곧장 DB 로)", 9.5,
          (0, 0.9), lw=2.2)
    arrow(ax, 18.9, 4.2, 11.1, 5.6, GREY, "DB 가 바뀐 것이 전해지지 않는다", 9.5, (0, -0.45), ls="--")
    save(fig, "fig_j_bulk")


def fig_j_dto_boundary():
    fig, ax = canvas(26, 9.5)
    box(ax, 0.4, 3.0, 5.4, 3.4, "Controller\n템플릿\n(트랜잭션 밖)", "grey", 10.5)
    box(ax, 7.4, 1.0, 11.6, 7.4, "", "orange", ls="--")
    text(ax, 13.2, 7.8, "@Transactional  서비스 메서드 = 영속성 컨텍스트", 11, ORANGE, True)
    box(ax, 8.0, 3.6, 4.6, 2.4, "Post\n(엔티티)", "blue", 11)
    box(ax, 13.8, 3.6, 4.6, 2.4, "post.getAuthor()\n.getName()\n→ SELECT OK", "green", 9.8)
    arrow(ax, 12.7, 4.8, 13.7, 4.8, NAVY)
    box(ax, 20.6, 3.0, 5.0, 3.4, "Repository\nDB", "blue", 11)
    arrow(ax, 20.5, 4.8, 18.5, 4.8, NAVY)
    arrow(ax, 7.3, 4.0, 5.9, 4.0, GREEN, "DTO\n(값만)", 9.5, (0, -0.8), lw=2.2)
    arrow(ax, 7.3, 5.6, 5.9, 5.6, RED, "엔티티 X", 9.5, (0, 0.45), ls="--")
    text(ax, 13, 0.4, "엔티티는 트랜잭션 안에서 DTO 로 바꿔 내보낸다 → 밖에서 지연 로딩할 일이 없다", 10.5, NAVY, True)
    save(fig, "fig_j_dto_boundary")


ALL = [fig_scan, fig_status, fig_crud_flow, fig_paging, fig_flash, fig_valid_flow, fig_advice, fig_test_kinds,
       fig_t_xss, fig_t_datefmt, fig_t_checkbox, fig_j_enum, fig_j_mapped, fig_j_tx_proxy, fig_j_bulk,
       fig_j_dto_boundary]
