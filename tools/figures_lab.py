"""Thymeleaf 교안(fig_t_*)과 JPA 교안(fig_j_*)의 개념 그림 (make_figures.py 가 불러 쓴다)."""

from make_figures import (BLUE, EDGE, GREEN, GREY, LIGHT, NAVY, ORANGE, PURPLE, RED, arrow, box, canvas, save,
                          text)

BROWN = "#9a5b13"
LIGHT["brown"] = "#f6ecdf"
EDGE["brown"] = BROWN
INK = "#1f2937"


def code_lines(ax, x, y, lines, size=10.5, step=0.72):
    """그림 안에 코드 여러 줄 (줄마다 (글, 색))"""
    for i, (s, c) in enumerate(lines):
        text(ax, x, y - i * step, s, size, c, ha="left", mono=True)


# ================================================================ Thymeleaf
def fig_t_ssr():
    fig, ax = canvas(26, 10)
    box(ax, 0.4, 0.5, 12.4, 9.0, "", "green")
    text(ax, 6.6, 8.9, "서버 사이드 렌더링 (Thymeleaf)", 12.5, GREEN, True)
    box(ax, 1.0, 5.4, 4.6, 2.6, "브라우저", "grey", 11)
    box(ax, 7.6, 5.4, 4.6, 2.6, "서버\nHTML 완성", "green", 11, True)
    arrow(ax, 5.7, 7.2, 7.5, 7.2, NAVY, "GET /books", 9.5, (0, 0.4))
    arrow(ax, 7.5, 6.0, 5.7, 6.0, GREEN, "완성된 HTML", 9.5, (0, -0.45))
    text(ax, 6.6, 3.9, "서버가 값을 채운 HTML 을 보낸다\n브라우저는 받은 그대로 보여 준다", 10.5, INK)
    text(ax, 6.6, 1.7, "이 교안 · 본 과정 게시판", 10.5, GREEN, True)

    box(ax, 13.6, 0.5, 12.0, 9.0, "", "blue")
    text(ax, 19.6, 8.9, "클라이언트 사이드 렌더링 (React 등)", 12.5, BLUE, True)
    box(ax, 14.2, 5.4, 4.8, 2.6, "브라우저\nJS 가 HTML 완성", "blue", 10.5, True)
    box(ax, 20.6, 5.4, 4.4, 2.6, "서버\nJSON 만", "grey", 11)
    arrow(ax, 19.1, 7.2, 20.5, 7.2, NAVY, "GET /api", 9.5, (0, 0.4))
    arrow(ax, 20.5, 6.0, 19.1, 6.0, BLUE, "JSON", 9.5, (0, -0.45))
    text(ax, 19.6, 3.9, "서버는 데이터(JSON)만 보내고\n화면은 브라우저의 자바스크립트가 만든다", 10.5, INK)
    text(ax, 19.6, 1.7, "본 과정 9장의 REST API 가 이쪽", 10.5, BLUE, True)
    save(fig, "fig_t_ssr")


def fig_t_engine():
    fig, ax = canvas(26, 9.5)
    box(ax, 0.4, 4.6, 8.6, 4.2, "", "blue")
    text(ax, 4.7, 8.25, "템플릿 hello.html", 11.5, BLUE, True)
    code_lines(ax, 0.8, 7.2, [('<h1>안녕하세요,', INK), ('  <span th:text="${name}">', ORANGE),
                              ('    김학생</span> 님!</h1>', INK)], 10)
    text(ax, 4.7, 5.1, "미리보기 글자 '김학생' 이 들어 있다", 9.5, GREY)
    box(ax, 0.4, 0.5, 8.6, 3.4, "", "orange")
    text(ax, 4.7, 3.35, "Model (컨트롤러가 담은 값)", 11.5, ORANGE, True)
    code_lines(ax, 0.9, 2.3, [('name  = "김자바"', INK), ('today = 2026-12-03', INK)], 10.5)
    box(ax, 10.6, 2.8, 5.2, 3.6, "Thymeleaf\n템플릿 엔진\n\nth: 속성을 읽고\n값으로 바꾼다", "green", 10.5)
    arrow(ax, 9.1, 6.6, 10.5, 5.4, BLUE, lw=2)
    arrow(ax, 9.1, 2.2, 10.5, 3.6, ORANGE, lw=2)
    box(ax, 17.4, 2.6, 8.2, 4.0, "", "grey")
    text(ax, 21.5, 6.05, "완성된 HTML (브라우저로)", 11.5, NAVY, True)
    code_lines(ax, 17.8, 5.0, [('<h1>안녕하세요,', INK), ('  <span>김자바</span>', GREEN), ('  님!</h1>', INK)], 10)
    arrow(ax, 15.9, 4.6, 17.3, 4.6, GREEN, lw=2)
    text(ax, 21.5, 1.6, "th:text 는 지워지고 값만 남는다", 10, GREEN, True)
    save(fig, "fig_t_engine")


def fig_t_flow():
    fig, ax = canvas(26, 10)
    box(ax, 0.4, 6.4, 4.4, 2.4, "브라우저\nGET /books", "grey", 10.5)
    box(ax, 6.4, 6.0, 7.4, 3.2, "", "brown")
    text(ax, 10.1, 8.7, "@Controller", 11, BROWN, True, mono=True)
    code_lines(ax, 6.8, 7.8, [('model.addAttribute(', INK), ('  "books", 목록);', INK), ('return "books/list";', ORANGE)],
               9.8, 0.66)
    arrow(ax, 4.9, 7.6, 6.3, 7.6, NAVY, "①", 10, (0, 0.4))
    box(ax, 15.4, 6.4, 10.2, 2.4, "", "blue")
    text(ax, 20.5, 8.15, "② 템플릿 찾기", 11, BLUE, True)
    text(ax, 20.5, 7.1, 'classpath:/templates/ + books/list + .html', 9.8, INK, mono=True)
    arrow(ax, 13.9, 7.6, 15.3, 7.6, BLUE)
    box(ax, 15.4, 0.6, 10.2, 4.6, "", "green")
    text(ax, 20.5, 4.6, "src/main/resources", 10.5, GREEN, True, mono=True)
    code_lines(ax, 16.0, 3.7, [("templates/", NAVY), ("  books/list.html  ← 이 파일", ORANGE), ("  fragments/common.html", INK),
                               ("static/css/lab.css  → /css/lab.css", GREY)], 10, 0.78)
    arrow(ax, 20.5, 6.3, 20.5, 5.3, BLUE)
    box(ax, 6.4, 1.2, 7.4, 3.0, "③ Thymeleaf 가\nModel 의 값으로\nHTML 을 완성", "green", 10.5)
    arrow(ax, 15.3, 2.7, 13.9, 2.7, GREEN)
    arrow(ax, 6.3, 2.7, 2.6, 6.3, GREEN, "④ HTML 응답", 10, (-0.6, 0), rad=-0.2)
    save(fig, "fig_t_flow")


def fig_t_expr():
    fig, ax = canvas(26, 11)
    rows = [("${...}", "변수", "Model 에 담은 값", "${book.title}", ORANGE, "orange"),
            ("*{...}", "선택", "th:object 로 고른 객체의 속성", "*{title}", BROWN, "brown"),
            ("#{...}", "메시지", "messages.properties 의 글", "#{site.title}", PURPLE, "purple"),
            ("@{...}", "링크", "앱 안의 주소 (+ 값 채우기)", "@{/books/{id}(id=2)}", BLUE, "blue"),
            ("~{...}", "조각", "다른 템플릿의 조각", "~{fragments/common :: footer}", GREEN, "green")]
    text(ax, 3.0, 10.3, "표현식", 11, NAVY, True)
    text(ax, 7.8, 10.3, "이름", 11, NAVY, True)
    text(ax, 13.6, 10.3, "어디서 오나", 11, NAVY, True)
    text(ax, 21.6, 10.3, "예", 11, NAVY, True)
    for i, (sym, name, src, ex, c, lc) in enumerate(rows):
        y = 8.4 - i * 1.95
        box(ax, 0.6, y, 4.8, 1.5, sym, lc, 15, True, mono=True, tcolor=c)
        text(ax, 7.8, y + 0.75, name, 12, c, True)
        text(ax, 13.6, y + 0.75, src, 10.5, INK)
        text(ax, 21.6, y + 0.75, ex, 10.5, INK, mono=True)
    save(fig, "fig_t_expr")


def fig_t_each():
    fig, ax = canvas(26, 9)
    box(ax, 0.4, 2.2, 9.8, 5.6, "", "blue")
    text(ax, 5.3, 7.25, "템플릿 (한 줄)", 11.5, BLUE, True)
    code_lines(ax, 0.8, 6.0, [('<tr th:each=', INK), ('  "book, stat : ${books}">', ORANGE),
                              ('  <td th:text="${stat.count}">', INK), ('  <td th:text="${book.title}">', INK),
                              ('</tr>', INK)], 10, 0.75)
    arrow(ax, 10.4, 5.0, 12.2, 5.0, GREEN, "되풀이", 10, (0, 0.45), lw=2.2)
    box(ax, 12.4, 0.6, 13.2, 8.0, "", "green")
    text(ax, 19.0, 8.05, "결과 HTML (책 수만큼 <tr>)", 11.5, GREEN, True)
    data = [("자바의 정석", "0", "1", "true", "false"), ("스프링 부트 첫걸음", "1", "2", "false", "false"),
            ("어린 왕자", "2", "3", "false", "false"), ("…", "", "", "", ""), ("데이터베이스 첫걸음", "4", "5", "false", "true")]
    text(ax, 13.0, 7.2, "title", 9.5, GREY, True, ha="left")
    for j, h in enumerate(["index", "count", "first", "last"]):
        text(ax, 19.4 + j * 1.6, 7.2, h, 9.5, GREY, True)
    for i, (t, idx, cnt, first, last) in enumerate(data):
        y = 6.3 - i * 1.15
        text(ax, 13.0, y, t, 10.5, INK, ha="left")
        for j, v in enumerate([idx, cnt, first, last]):
            text(ax, 19.4 + j * 1.6, y, v, 10, ORANGE if v == "true" else INK, mono=True)
    text(ax, 5.3, 1.3, "stat: index(0부터) count(1부터) size\nodd even first last", 9.8, NAVY)
    save(fig, "fig_t_each")


def fig_t_form():
    fig, ax = canvas(26, 12)
    box(ax, 0.4, 8.4, 6.6, 3.0, "① GET /books/new\n빈 BookForm 을\nModel 에 담는다", "brown", 10.5)
    box(ax, 9.4, 8.4, 7.2, 3.0, "② th:field 가\ngetTitle() 로 값을 꺼내\n입력 칸을 채운다", "blue", 10.5)
    box(ax, 19.0, 8.4, 6.6, 3.0, "③ 사용자가 입력하고\n[등록]\nPOST title=..&price=..", "grey", 10.5)
    arrow(ax, 7.1, 9.9, 9.3, 9.9, NAVY, lw=2)
    arrow(ax, 16.7, 9.9, 18.9, 9.9, NAVY, lw=2)
    box(ax, 17.2, 4.2, 8.4, 3.0, "④ setTitle(..) 로\nBookForm 에 담고\n@Valid 로 검사", "orange", 10.5)
    arrow(ax, 22.3, 8.3, 22.3, 7.3, NAVY, lw=2)
    box(ax, 0.4, 0.5, 11.6, 3.4, "", "red")
    text(ax, 6.2, 3.3, "오류 있음 → return \"books/form\"", 11, RED, True, mono=True)
    text(ax, 6.2, 1.8, "같은 폼을 다시 그린다\n입력한 값 + 오류 글 (th:errors)", 10.5, INK)
    box(ax, 14.0, 0.5, 11.6, 3.4, "", "green")
    text(ax, 19.8, 3.3, "오류 없음 → redirect:/books/6", 11, GREEN, True, mono=True)
    text(ax, 19.8, 1.8, "저장한 뒤 다른 주소로 (PRG)\n새로고침해도 두 번 저장되지 않는다", 10.5, INK)
    arrow(ax, 17.1, 5.0, 9.0, 4.0, RED, "hasErrors()", 10, (0, 0.4), lw=2)
    arrow(ax, 24.6, 4.15, 24.6, 3.95, GREEN, lw=2)
    arrow(ax, 4.0, 4.0, 11.0, 8.3, RED, "다시 ②로", 10, (-1.2, 0.2), ls="--", rad=-0.15)
    save(fig, "fig_t_form")


def fig_t_field():
    fig, ax = canvas(26, 7.5)
    box(ax, 0.4, 3.6, 25.2, 3.4, "", "blue")
    text(ax, 1.0, 6.4, "템플릿", 11, BLUE, True, ha="left")
    text(ax, 1.0, 5.1, '<form th:object="${bookForm}">', 11, INK, ha="left", mono=True)
    text(ax, 1.0, 4.2, '  <input type="text" th:field="*{title}">', 11, ORANGE, ha="left", mono=True)
    arrow(ax, 13.0, 3.5, 13.0, 2.6, GREEN, lw=2.2)
    box(ax, 0.4, 0.4, 25.2, 2.1, "", "green")
    text(ax, 1.0, 1.45, '  <input type="text" id="title" name="title" value="(bookForm.getTitle())">', 11, INK,
         ha="left", mono=True)
    text(ax, 18.8, 6.4, "id · name · value 세 가지를 한 번에", 10.5, GREEN, True)
    save(fig, "fig_t_field")


def fig_t_insert_replace():
    fig, ax = canvas(26, 8.5)
    text(ax, 6.5, 8.0, 'th:insert', 13, ORANGE, True, mono=True)
    text(ax, 19.5, 8.0, 'th:replace', 13, BLUE, True, mono=True)
    for x0, mode in [(0.5, "insert"), (13.5, "replace")]:
        code = '<div class="frame" th:%s="~{:: notice-box}">' % mode
        text(ax, x0 + 6, 7.0, code, 9.2, INK, mono=True)
        arrow(ax, x0 + 6, 6.5, x0 + 6, 5.6, NAVY)
    box(ax, 1.2, 1.0, 10.6, 4.4, "", "orange", ls="--", fill=False, lw=2)
    text(ax, 2.0, 4.8, "<div class=\"frame\">  ← 남는다", 10, ORANGE, True, ha="left", mono=True)
    box(ax, 2.0, 1.8, 9.0, 2.2, "<aside> 조각 </aside>", "green", 11, mono=True)
    box(ax, 14.6, 2.4, 9.8, 2.2, "<aside> 조각 </aside>", "green", 11, mono=True)
    text(ax, 19.5, 1.4, "<div> 는 사라지고 조각만", 10.5, BLUE, True)
    save(fig, "fig_t_insert_replace")


def fig_t_layout():
    fig, ax = canvas(26, 11)
    box(ax, 0.4, 0.6, 9.6, 9.6, "", "brown")
    text(ax, 5.2, 9.6, "layout/notice.html", 11.5, BROWN, True, mono=True)
    code_lines(ax, 0.8, 8.5, [('<html th:replace=', INK), ('  "~{layout/base ::', INK),
                              ("     layout('공지사항',", ORANGE), ('            ~{::main})}">', GREEN),
                              ('', INK), ('<main>', GREEN), ('  <h1>공지사항</h1>', GREEN), ('  ...', GREEN), ('</main>', GREEN)],
               9.8, 0.78)
    box(ax, 13.6, 0.6, 12.0, 9.6, "", "blue")
    text(ax, 19.6, 9.6, 'layout/base.html  layout(title, content)', 10.5, BLUE, True, mono=True)
    box(ax, 14.2, 7.6, 10.8, 1.3, "<head> <title>${title}</title> ... ", "orange", 9.8, mono=True)
    box(ax, 14.2, 6.0, 10.8, 1.3, "<header> 메뉴 (공통)", "grey", 10.5)
    box(ax, 14.2, 2.8, 7.6, 2.9, '<main th:replace=\n"${content}">', "green", 10.5, mono=True)
    box(ax, 22.2, 2.8, 2.8, 2.9, "옆 메뉴\n(공통)", "grey", 10)
    box(ax, 14.2, 1.1, 10.8, 1.3, "<footer> (공통)", "grey", 10.5)
    arrow(ax, 7.6, 7.2, 14.1, 8.2, ORANGE, "제목", 10, (0, 0.35))
    arrow(ax, 6.0, 4.2, 14.1, 4.2, GREEN, "내 <main> 을 통째로", 10, (0, 0.4), lw=2)
    save(fig, "fig_t_layout")


# ================================================================ JPA
def fig_j_jdbc_vs_jpa():
    fig, ax = canvas(26, 10.5)
    box(ax, 0.4, 0.5, 13.6, 9.5, "", "grey")
    text(ax, 7.2, 9.45, "JDBC 로 직접 (SQL + 옮겨 담기)", 12, GREY, True)
    code_lines(ax, 0.8, 8.4, [('String sql = "INSERT INTO posts', INK), ('  (title, content, author_id)', INK),
                              ('  VALUES (?, ?, ?)";', INK), ('ps = conn.prepareStatement(sql);', INK),
                              ('ps.setString(1, post.getTitle());', ORANGE), ('ps.setString(2, post.getContent());', ORANGE),
                              ('ps.setLong(3, post.getAuthorId());', ORANGE), ('ps.executeUpdate();', INK),
                              ('// 읽을 때는 rs.getString(..) 으로', GREY), ('// 다시 객체에 하나하나 담는다', GREY)], 10, 0.74)
    box(ax, 14.8, 4.2, 10.8, 5.8, "", "green")
    text(ax, 20.2, 9.45, "JPA (객체를 맡기면 SQL 은 알아서)", 12, GREEN, True)
    code_lines(ax, 15.3, 8.2, [('postRepository.save(post);', GREEN), ('', INK), ('postRepository.findById(1L);', GREEN),
                               ('', INK), ('post.update("새 제목", ...);', GREEN), ('// → 끝나면 UPDATE 저절로', GREY)], 10.5, 0.7)
    box(ax, 14.8, 0.5, 10.8, 3.1, "SQL 을 몰라도 된다는 뜻이 아니다!\nJPA 가 만든 SQL 을 늘 읽을 수 있어야 한다\n(show-sql 을 켜 두는 까닭)", "orange", 10.5)
    save(fig, "fig_j_jdbc_vs_jpa")


def fig_j_stack():
    fig, ax = canvas(26, 11)
    layers = [("내 코드", "PostService, 테스트", "postRepository.save(post)", "brown"),
              ("Spring Data JPA", "저장소 인터페이스 → 구현을 만들어 줌", "JpaRepository · 쿼리 메서드", "orange"),
              ("JPA (표준 규칙)", "jakarta.persistence.*  @Entity · EntityManager", "em.persist(post)", "purple"),
              ("Hibernate (JPA 구현체)", "SQL 을 만들고 영속성 컨텍스트를 관리", "insert into posts ...", "blue"),
              ("JDBC + 드라이버", "SQL 을 DB 로 보낸다 (postgresql)", "", "grey"),
              ("PostgreSQL", "Docker 컨테이너 spring-basic-db", "", "green")]
    for i, (name, desc, ex, c) in enumerate(layers):
        y = 9.4 - i * 1.7
        box(ax, 0.6, y, 7.4, 1.35, name, c, 11.5, True)
        text(ax, 8.6, y + 0.68, desc, 10.5, INK, ha="left")
        if ex:
            text(ax, 25.4, y + 0.68, ex, 9.8, GREY, ha="right", mono=True)
        if i:
            arrow(ax, 4.3, y + 1.65, 4.3, y + 1.38, NAVY, lw=1.6)
    text(ax, 13.0, 0.3, "spring-boot-starter-data-jpa 하나로 위의 세 층(Spring Data JPA · JPA · Hibernate)이 들어온다", 10.5,
         NAVY, True)
    save(fig, "fig_j_stack")


def fig_j_pc():
    fig, ax = canvas(26, 11)
    box(ax, 0.4, 7.6, 5.4, 2.6, "em.find(Member, 1)\nem.persist(m)", "brown", 10.5, mono=True)
    box(ax, 7.4, 0.6, 12.0, 9.8, "", "green", lw=2)
    text(ax, 13.4, 9.8, "영속성 컨텍스트 (트랜잭션 하나에 하나)", 12, GREEN, True)
    box(ax, 8.0, 4.4, 10.8, 4.6, "", "blue", fill=False)
    text(ax, 13.4, 8.5, "1차 캐시", 11, BLUE, True)
    text(ax, 9.0, 7.7, "@Id", 9.5, GREY, True, ha="left")
    text(ax, 11.0, 7.7, "엔티티 (지금 값)", 9.5, GREY, True, ha="left")
    text(ax, 15.4, 7.7, "스냅샷 (처음 값)", 9.5, GREY, True, ha="left")
    for i, (k, now, snap) in enumerate([("1", "홍길순", "홍길동"), ("2", "김철수", "김철수")]):
        y = 6.8 - i * 1.0
        text(ax, 9.2, y, k, 10.5, INK, mono=True, ha="left")
        text(ax, 11.0, y, f"Member({now})", 10.5, ORANGE if now != snap else INK, ha="left")
        text(ax, 15.4, y, f"Member({snap})", 10.5, INK, ha="left")
    text(ax, 13.4, 4.9, "지금 값 ≠ 처음 값 → UPDATE (변경 감지)", 10, ORANGE, True)
    box(ax, 8.0, 1.0, 10.8, 2.8, "", "orange", fill=False)
    text(ax, 13.4, 3.3, "쓰기 지연 SQL 저장소", 11, ORANGE, True)
    text(ax, 13.4, 2.0, "update members set name='홍길순' ...\ndelete from comments where id=3", 9.5, INK, mono=True)
    arrow(ax, 5.9, 8.9, 7.9, 7.4, NAVY, lw=2)
    box(ax, 21.6, 3.6, 4.0, 4.0, "DB\n(PostgreSQL)", "grey", 11.5)
    arrow(ax, 18.9, 2.4, 21.5, 4.4, ORANGE, "flush\n(commit 때)", 9.5, (0.4, 0.2), lw=2)
    arrow(ax, 21.5, 6.6, 18.9, 6.6, BLUE, "캐시에 없을 때만\nSELECT", 9.5, (0, 0.65), lw=1.6)
    text(ax, 3.1, 5.6, "1차 캐시에 있으면\nSQL 없이 바로 돌려준다\n(같은 객체 a == b)", 10, NAVY)
    save(fig, "fig_j_pc")


def fig_j_lifecycle():
    fig, ax = canvas(26, 10)
    box(ax, 0.5, 6.2, 5.6, 2.6, "비영속\nnew Member(..)", "grey", 11)
    box(ax, 10.0, 6.2, 6.0, 2.6, "영속\n지켜보는 중", "green", 11.5, True)
    box(ax, 19.8, 6.2, 5.6, 2.6, "준영속\n더 지켜보지 않음", "orange", 11)
    box(ax, 10.0, 0.8, 6.0, 2.6, "삭제\ncommit 때 DELETE", "red", 11)
    arrow(ax, 6.2, 7.5, 9.9, 7.5, GREEN, "persist · save", 10, (0, 0.45), lw=2)
    arrow(ax, 16.1, 8.1, 19.7, 8.1, ORANGE, "detach · clear", 10, (0, 0.45), lw=2)
    arrow(ax, 19.7, 6.9, 16.1, 6.9, GREEN, "merge", 10, (0, -0.45), lw=2)
    arrow(ax, 13.0, 6.1, 13.0, 3.5, RED, "remove · delete", 10, (1.7, 0), lw=2)
    text(ax, 3.3, 4.6, "find · JPQL 로 읽은 객체도\n처음부터 영속", 10, GREEN, True)
    text(ax, 22.6, 4.6, "트랜잭션이 끝나면\n영속 → 준영속", 10, ORANGE, True)
    save(fig, "fig_j_lifecycle")


def fig_j_flush():
    fig, ax = canvas(26, 7)
    items = [("① 트랜잭션 commit", "가장 흔한 때", "green"), ("② em.flush() 직접", "테스트에서 확인할 때", "blue"),
             ("③ JPQL 실행 직전", "DB 에 묻기 전에 맞춰 둔다", "orange")]
    for i, (a, b, c) in enumerate(items):
        x = 0.5 + i * 8.6
        box(ax, x, 2.4, 7.8, 3.2, f"{a}\n\n{b}", c, 11)
    text(ax, 13, 1.2, "flush = 모아 둔 SQL 을 DB 로 보내기 (commit 이 아니다. 트랜잭션은 그대로 열려 있다)", 11, NAVY, True)
    text(ax, 13, 6.4, "SQL 이 DB 로 나가는 때 - flush", 12.5, NAVY, True)
    save(fig, "fig_j_flush")


def fig_j_tx():
    fig, ax = canvas(26, 10)
    box(ax, 0.4, 0.5, 12.4, 9.0, "", "green")
    text(ax, 6.6, 8.9, "@Transactional 있음", 12.5, GREEN, True)
    steps = [("begin", GREY), ("INSERT 첫 번째 글", INK), ("INSERT 두 번째 글", INK), ("예외 발생!", RED),
             ("rollback → 둘 다 없던 일", GREEN)]
    for i, (s, c) in enumerate(steps):
        text(ax, 6.6, 7.7 - i * 1.25, ("↓  " if i else "") + s, 11, c, True)
    text(ax, 6.6, 1.2, "남은 글 0개", 12, GREEN, True)
    box(ax, 13.6, 0.5, 12.0, 9.0, "", "red")
    text(ax, 19.6, 8.9, "@Transactional 없음", 12.5, RED, True)
    steps = [("INSERT 첫 번째 글 → 바로 commit", INK), ("INSERT 두 번째 글 → 바로 commit", INK), ("예외 발생!", RED),
             ("되돌릴 수 없다", RED)]
    for i, (s, c) in enumerate(steps):
        text(ax, 19.6, 7.7 - i * 1.4, s, 11, c, True)
    text(ax, 19.6, 1.2, "남은 글 2개 (반쪽짜리 데이터)", 12, RED, True)
    save(fig, "fig_j_tx")


def fig_j_query_method():
    fig, ax = canvas(26, 7.5)
    parts = [("find", "SELECT", ORANGE), ("By", "WHERE", NAVY), ("Title", "title", BLUE), ("Containing", "LIKE '%?%'", GREEN),
             ("OrderBy", "ORDER BY", NAVY), ("ViewCount", "view_count", BLUE), ("Desc", "DESC", GREEN)]
    x = 0.6
    for word, sql, c in parts:
        w = max(len(word) * 0.36 + 0.7, 2.0)
        box(ax, x, 4.2, w, 1.6, word, "grey", 11, True, mono=True, tcolor=c, fill=False)
        arrow(ax, x + w / 2, 4.1, x + w / 2, 3.1, c, lw=1.4)
        text(ax, x + w / 2, 2.5, sql, 9.5, c, True, mono=True)
        x += w + 0.3
    text(ax, 13, 6.6, "findByTitleContainingOrderByViewCountDesc(String keyword)", 11.5, INK, True, mono=True)
    text(ax, 13, 0.9, "이름을 조각조각 읽어서 SQL 을 만든다 · 필드 이름이 틀리면 서버가 켜질 때 오류", 10.5, NAVY, True)
    save(fig, "fig_j_query_method")


def fig_j_page():
    fig, ax = canvas(26, 8.5)
    for i in range(6):
        x = 0.6 + i * 2.2
        on = i < 2
        box(ax, x, 4.6, 1.9, 1.9, f"글{6 - i}", "green" if on else "grey", 10.5)
    text(ax, 2.7, 7.1, "0쪽 (size=2)", 10.5, GREEN, True)
    text(ax, 7.1, 7.1, "1쪽", 10.5, GREY, True)
    text(ax, 11.5, 7.1, "2쪽", 10.5, GREY, True)
    box(ax, 14.2, 0.5, 11.4, 7.4, "", "blue")
    text(ax, 19.9, 7.3, "Page<Post> page", 12, BLUE, True, mono=True)
    rows = [("getContent()", "[글6, 글5]  이번 쪽 내용"), ("getNumber()", "0  (0부터)"), ("getSize()", "2"),
            ("getTotalElements()", "6  (count 쿼리)"), ("getTotalPages()", "3"), ("hasNext()", "true")]
    for i, (a, b) in enumerate(rows):
        text(ax, 14.7, 6.2 - i * 0.95, a, 10.3, ORANGE, ha="left", mono=True)
        text(ax, 20.3, 6.2 - i * 0.95, b, 10.3, INK, ha="left")
    text(ax, 6.8, 2.8, 'PageRequest.of(0, 2,\n  Sort.by("id").descending())', 10.5, NAVY, True, mono=True)
    save(fig, "fig_j_page")


def fig_j_owner():
    fig, ax = canvas(26, 11)
    box(ax, 0.4, 5.4, 11.2, 5.0, "", "blue")
    text(ax, 6.0, 9.85, "class Post", 12, BLUE, True, mono=True)
    code_lines(ax, 0.8, 8.8, [('@OneToMany(mappedBy = "post")', ORANGE), ('List<Comment> comments;', INK)], 10.5)
    text(ax, 6.0, 6.3, "거울 (읽기용)\n여기만 바꾸면 DB 에 안 들어간다", 10.5, GREY, True)
    box(ax, 14.4, 5.4, 11.2, 5.0, "", "green")
    text(ax, 20.0, 9.85, "class Comment", 12, GREEN, True, mono=True)
    code_lines(ax, 14.8, 8.8, [('@ManyToOne', ORANGE), ('@JoinColumn(name = "post_id")', ORANGE), ('Post post;', INK)], 10.5)
    text(ax, 20.0, 6.3, "주인 (외래 키를 가진 쪽)\n이 값이 post_id 에 저장된다", 10.5, GREEN, True)
    arrow(ax, 11.7, 8.6, 14.3, 8.6, GREY, "mappedBy", 9.5, (0, 0.4), ls="--")
    box(ax, 7.0, 0.5, 12.0, 4.0, "", "grey")
    text(ax, 13.0, 3.9, "comments 테이블", 11.5, NAVY, True)
    for i, (a, b, c, col) in enumerate([("id", "content", "post_id", NAVY), ("1", "잘 봤습니다", "1", INK),
                                        ("2", "주인을 잊은 댓글", "null  ← !", RED)]):
        y = 3.0 - i * 0.85
        text(ax, 8.0, y, a, 10.5, col, i == 0, ha="left", mono=True)
        text(ax, 9.6, y, b, 10.5, col, i == 0, ha="left")
        text(ax, 14.6, y, c, 10.5, col, i == 0, ha="left", mono=True)
    arrow(ax, 20.0, 5.3, 17.6, 3.0, GREEN, lw=2)
    save(fig, "fig_j_owner")


def fig_j_cascade():
    fig, ax = canvas(26, 8.5)
    box(ax, 0.5, 4.2, 5.2, 2.6, "Post\n(글)", "blue", 12, True)
    for i, t in enumerate(["Comment 1", "Comment 2"]):
        box(ax, 8.4, 5.9 - i * 2.3, 4.6, 1.6, t, "green", 10.5)
        arrow(ax, 5.8, 5.5, 8.3, 6.7 - i * 2.3, NAVY, lw=1.4)
    text(ax, 3.1, 2.8, "save(post)\ndelete(post)", 10.5, BLUE, True, mono=True)
    text(ax, 10.7, 1.4, "함께 저장 · 함께 삭제\ncascade = ALL", 10.5, GREEN, True)
    box(ax, 15.4, 0.6, 10.2, 7.2, "", "orange")
    text(ax, 20.5, 7.2, "orphanRemoval = true", 11.5, ORANGE, True, mono=True)
    code_lines(ax, 15.9, 6.0, [("post.removeComment(c1);", INK)], 10.5)
    box(ax, 16.2, 2.6, 4.0, 1.6, "Comment 1\n(고아)", "red", 10)
    text(ax, 22.8, 3.4, "목록에서 빠지면\ncommit 때\nDELETE", 10.5, RED, True)
    text(ax, 20.5, 1.2, "부모 없는 자식은 지운다", 10.5, NAVY)
    save(fig, "fig_j_cascade")


def fig_j_proxy():
    fig, ax = canvas(26, 9)
    box(ax, 0.4, 3.2, 6.6, 4.0, "", "blue")
    text(ax, 3.7, 6.6, "Post (진짜)", 11.5, BLUE, True)
    code_lines(ax, 0.8, 5.6, [("id = 1", INK), ("title = ...", INK), ("author = ●", ORANGE)], 10.5)
    box(ax, 9.4, 3.2, 7.0, 4.0, "", "orange", ls="--")
    text(ax, 12.9, 6.6, "Member 프록시 (가짜)", 11.5, ORANGE, True)
    code_lines(ax, 9.8, 5.6, [("id = 1 만 안다", INK), ("name = ?  (아직 모름)", GREY)], 10.5)
    arrow(ax, 6.4, 4.6, 9.3, 4.6, ORANGE, lw=2)
    box(ax, 19.0, 3.2, 6.6, 4.0, "", "green")
    text(ax, 22.3, 6.6, "Member (진짜)", 11.5, GREEN, True)
    code_lines(ax, 19.4, 5.6, [("id = 1", INK), ("name = 홍길동", INK)], 10.5)
    arrow(ax, 16.5, 5.2, 18.9, 5.2, GREEN, "getName()\n→ SELECT", 9.5, (0, 0.75), lw=2)
    text(ax, 13.0, 1.6, "트랜잭션이 끝난 뒤 getName() → LazyInitializationException (읽어 올 길이 없다)", 10.5, RED, True)
    text(ax, 13.0, 8.4, "fetch = LAZY : 연관 엔티티는 실제로 쓸 때 읽는다", 12, NAVY, True)
    save(fig, "fig_j_proxy")


def fig_j_nplus1():
    fig, ax = canvas(26, 10)
    box(ax, 0.4, 0.5, 12.4, 9.0, "", "red")
    text(ax, 6.6, 8.9, "N+1 : findAll() 뒤 글마다 꺼내면", 12, RED, True)
    sqls = ["select ... from posts          (1)", "select ... from members where id=?", "select ... from comments where post_id=?",
            "select ... from comments where post_id=?", "select ... from members where id=?", "...  (글이 많을수록 늘어난다)"]
    for i, s in enumerate(sqls):
        text(ax, 0.9, 7.8 - i * 1.0, s, 9.6, INK if i == 0 else RED, ha="left", mono=True)
    text(ax, 6.6, 1.4, "글 6개 → SQL 10번\n글 1,000개 → 수백 ~ 수천 번", 10.5, RED, True)
    box(ax, 13.6, 5.2, 12.0, 4.3, "", "green")
    text(ax, 19.6, 8.9, "해결 1·2: fetch join · @EntityGraph", 11.5, GREEN, True)
    text(ax, 14.0, 7.6, "select p.*, m.* from posts p", 9.8, INK, ha="left", mono=True)
    text(ax, 14.0, 6.7, "  join members m on m.id = p.author_id", 9.8, INK, ha="left", mono=True)
    text(ax, 19.6, 5.7, "한 번에 함께 → SQL 1번", 10.5, GREEN, True)
    box(ax, 13.6, 0.5, 12.0, 4.3, "", "blue")
    text(ax, 19.6, 4.2, "해결 3: default_batch_fetch_size", 11.5, BLUE, True)
    text(ax, 14.0, 2.9, "select ... from members where id = any(?)", 9.6, INK, ha="left", mono=True)
    text(ax, 14.0, 2.0, "  ← (1, 2, 3) 을 한 번에", 9.6, GREY, ha="left", mono=True)
    text(ax, 19.6, 1.0, "모아서 IN → 1 + 1 + 1 번", 10.5, BLUE, True)
    save(fig, "fig_j_nplus1")


ALL = [fig_t_ssr, fig_t_engine, fig_t_flow, fig_t_expr, fig_t_each, fig_t_form, fig_t_field, fig_t_insert_replace,
       fig_t_layout, fig_j_jdbc_vs_jpa, fig_j_stack, fig_j_pc, fig_j_lifecycle, fig_j_flush, fig_j_tx,
       fig_j_query_method, fig_j_page, fig_j_owner, fig_j_cascade, fig_j_proxy, fig_j_nplus1]
