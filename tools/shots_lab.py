"""Thymeleaf 교안의 브라우저 화면을 찍는다 (run_outputs.py 의 tlab 묶음이 thymeleaf-lab 서버를 켠 뒤 부른다).

긴 연습 화면은 <h2> 소제목 단위로 잘라 찍는다 → PDF 에서 글씨가 작아지지 않는다.
    python tools/shots_lab.py      (서버가 이미 켜져 있을 때 혼자 실행해도 된다)
"""

from pathlib import Path

from shots import IMG, Shot, frame

ROOT = Path(__file__).resolve().parent.parent


def section(s, name, index, url_label=None):
    """main 안의 index 번째 <h2> 부터 다음 <h2> 앞까지를 잘라 찍는다."""
    box = s.page.evaluate("""(i) => {
        const main = document.querySelector('main').getBoundingClientRect();
        const hs = [...document.querySelectorAll('main h2')];
        const top = hs[i].getBoundingClientRect().top + window.scrollY - 6;
        const end = (i + 1 < hs.length ? hs[i + 1].getBoundingClientRect().top + window.scrollY
                     : main.bottom + window.scrollY) - 4;
        return {x: main.left - 4, y: top, width: main.width + 8, height: end - top};
    }""", index)
    p = IMG / f"{name}.png"
    s.page.screenshot(path=str(p), clip=box, full_page=True)
    frame(p, url_label or s.page.url)
    print("  화면:", name)


def top(s, name, height):
    """화면 맨 위부터 height 까지 (머리 메뉴 포함)"""
    s.page.set_viewport_size({"width": 1100, "height": height})
    s.snap(name)
    s.page.set_viewport_size({"width": 1100, "height": 700})


def thymeleaf():
    with Shot() as s:
        s.go("/")
        s.snap("t0_index", height=560)
        # 1장: 서버를 거친 화면과 파일을 그냥 연 화면
        s.go("/hello")
        s.snap("t1_hello", height=330)
        f = ROOT / "thymeleaf-lab" / "src" / "main" / "resources" / "templates" / "hello.html"
        s.page.goto(f.as_uri())
        p = IMG / "t1_hello_file.png"
        s.page.set_viewport_size({"width": 1100, "height": 330})
        s.page.screenshot(path=str(p))
        s.page.set_viewport_size({"width": 1100, "height": 700})
        frame(p, "파일 열기: C:/study/spring-boot-basics/thymeleaf-lab/.../templates/hello.html")
        print("  화면: t1_hello_file")
        # 2~5장: 소제목마다
        for path, prefix, n in [("/expr", "t2_expr", 5), ("/attr", "t3_attr", 5), ("/loop", "t4_loop", 5),
                                ("/util", "t5_util", 4)]:
            s.go(path)
            top(s, f"{prefix}_top", 200)
            for i in range(n):
                section(s, f"{prefix}{i + 1}", i)
        # 6장: 목록 · 폼 · 오류 · 등록 결과
        s.go("/books")
        s.snap("t6_list", height=560)
        s.go("/books/new")
        s.snap("t6_form", full=True)
        s.page.fill("#author", "나")
        s.page.fill("#price", "-500")
        s.page.click("button[type=submit]")
        s.page.wait_for_load_state("networkidle")
        s.snap("t6_form_error", full=True)
        s.page.fill("#title", "타임리프 완전 정복")
        s.page.fill("#author", "김타임")
        s.page.fill("#price", "18000")
        s.page.select_option("#category", "IT")
        s.page.check("#tags1")
        s.page.check("#tags4")
        s.page.check("#format2")
        s.snap("t6_form_filled", full=True)
        s.page.click("button[type=submit]")
        s.page.wait_for_load_state("networkidle")
        s.snap("t6_detail", height=520)
        s.page.reload()
        s.page.wait_for_load_state("networkidle")
        s.snap("t6_detail_reload", height=200)
        # 7장
        s.go("/layout/compare")
        s.snap("t7_compare", full=True)
        s.go("/layout/notice")
        s.snap("t7_notice", height=420)
        s.go("/layout/about")
        s.snap("t7_about", height=420)
        # 8장: 오류 화면
        for name, path in [("t8_no_template", "/mistakes/no-template"), ("t8_null", "/mistakes/null-value"),
                           ("t8_no_object", "/mistakes/no-object"), ("t8_no_property", "/mistakes/no-property")]:
            s.go(path)
            s.snap(name, height=300)


if __name__ == "__main__":
    thymeleaf()
