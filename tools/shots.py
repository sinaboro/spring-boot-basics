"""교안의 브라우저 화면을 찍는다 (run_outputs.py 가 서버를 켠 뒤 부른다).

Playwright 로 설치된 Chrome 을 띄워 실제로 클릭·입력하고 화면을 찍는다.
찍은 화면 위에 주소 창 띠를 그려서, 학생이 어느 주소를 열었는지 알 수 있게 한다.
    pip install playwright pillow      (브라우저는 설치된 Chrome 을 쓴다: channel="chrome")
"""

from pathlib import Path

from PIL import Image, ImageDraw, ImageFont
from playwright.sync_api import sync_playwright

ROOT = Path(__file__).resolve().parent.parent
IMG = ROOT / "docs" / "images"
B = "http://localhost:8080"
W, H = 1100, 700


def frame(png, url):
    """화면 위에 주소 창 띠를 붙인다."""
    im = Image.open(png).convert("RGB")
    bar = 52
    out = Image.new("RGB", (im.width, im.height + bar), "white")
    out.paste(im, (0, bar))
    d = ImageDraw.Draw(out)
    d.rectangle([0, 0, im.width, bar], fill="#dfe3e8")
    d.rounded_rectangle([90, 9, im.width - 20, bar - 9], radius=16, fill="white")
    f = ImageFont.truetype("C:/Windows/Fonts/malgun.ttf", 19)
    d.text((112, bar / 2), url.replace("http://", ""), fill="#202124", font=f, anchor="lm")
    for i, c in enumerate(["#ff5f57", "#febc2e", "#28c840"]):
        d.ellipse([16 + i * 22, 19, 30 + i * 22, 33], fill=c)
    out.save(png)


class Shot:
    def __enter__(self):
        self.pw = sync_playwright().start()
        self.br = self.pw.chromium.launch(channel="chrome")
        self.ctx = self.br.new_context(viewport={"width": W, "height": H}, device_scale_factor=1.25,
                                       locale="ko-KR")
        self.page = self.ctx.new_page()
        return self

    def __exit__(self, *a):
        self.br.close()
        self.pw.stop()

    def go(self, path):
        self.page.goto(B + path)
        self.page.wait_for_load_state("networkidle")

    def snap(self, name, full=False, height=None):
        p = IMG / f"{name}.png"
        if height:
            self.page.set_viewport_size({"width": W, "height": height})
        self.page.screenshot(path=str(p), full_page=full)
        if height:
            self.page.set_viewport_size({"width": W, "height": H})
        frame(p, self.page.url)
        print("  화면:", name)

    def login(self, user, pw):
        self.go("/login")
        self.page.fill("#username", user)
        self.page.fill("#password", pw)
        self.page.click("button[type=submit]")
        self.page.wait_for_load_state("networkidle")

    def logout(self):
        self.ctx.clear_cookies()


def hello():
    with Shot() as s:
        s.go("/hello")
        s.snap("h1_hello", height=220)
        s.go("/hello/json")
        s.snap("h1_json", height=260)
        s.go("/menus")
        s.snap("h4_list", height=640)
        s.go("/menus/2")
        s.snap("h4_detail", height=420)


def board07():
    with Shot() as s:
        s.go("/posts")
        s.snap("b7_list", full=True)
        s.go("/posts?keyword=JPA")
        s.snap("b7_search", height=520)
        s.go("/posts/new")
        s.page.fill("#title", "첫 글을 써 봅니다")
        s.page.fill("#author", "lee")
        s.page.fill("#content", "Spring Boot 게시판에 처음 쓰는 글입니다.\n줄을 바꿔도 그대로 보입니다.")
        s.snap("b7_form", full=True)
        s.page.click("button[type=submit]")
        s.page.wait_for_load_state("networkidle")
        s.snap("b7_detail", height=560)


def board08():
    with Shot() as s:
        s.go("/posts/new")
        s.page.fill("#author", "lee")
        s.page.click("button[type=submit]")
        s.page.wait_for_load_state("networkidle")
        s.snap("b8_invalid", full=True)
        s.go("/posts/999")
        s.snap("b8_404", height=360)


def board09():
    with Shot() as s:
        s.go("/docs")
        s.page.wait_for_selector(".opblock", timeout=20000)
        s.snap("b9_docs", height=820)


def board10():
    with Shot() as s:
        s.go("/posts/new")              # 로그인 안 했으므로 /login 으로 간다
        s.snap("b10_login", height=520)
        s.login("hong", "0000")
        s.snap("b10_login_error", height=560)
        s.go("/signup")
        s.page.fill("#username", "Hong!")
        s.page.fill("#password", "12")
        s.page.click("button[type=submit]")
        s.page.wait_for_load_state("networkidle")
        s.snap("b10_signup_error", full=True)
        s.login("hong", "1234")
        s.go("/posts/1")
        s.snap("b10_detail_owner", height=560)
        s.logout()
        s.login("kim", "1234")
        s.go("/posts/1")
        s.snap("b10_detail_other", height=560)
        s.go("/posts/1/edit")
        s.snap("b10_403", height=360)
