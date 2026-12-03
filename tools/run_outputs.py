"""교안의 실행 결과 상자를 실제로 실행해서 채운다 (강사용, Windows).

    python tools/run_outputs.py              # 모두
    python tools/run_outputs.py hello board  # 묶음 몇 개만 (setup, hello, board, board10, tlab, jlab)
    tlab = Thymeleaf 교안(thymeleaf-lab), jlab = JPA 교안(jpa-lab)

학생과 같은 자리(C:\\study\\spring-boot-basics)에 저장소를 복사해 두고, 거기서 명령을 실행한다.
  - 서버는 IntelliJ 대신 java -jar 로 켠다 (로그 모양은 같다)
  - curl.exe, docker, gradlew.bat 은 학생이 PowerShell 에서 치는 것과 같은 명령을 그대로 실행한다
  - 결과는 tools/out/<묶음>.json 에 저장하고, 원고의 <!-- run: 묶음/이름 --> 아래 ```text 상자를 채운다
필요: JDK 21 (JAVA_HOME 또는 ~/.jdks), Docker Desktop, curl.exe
"""

import glob
import json
import os
import re
import shutil
import subprocess
import sys
import time
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
STUDY = Path(r"C:\study\spring-boot-basics")
OUT = ROOT / "tools" / "out"
GUIDE = ROOT / "docs" / "guide"
PROMPT = r"PS C:\study\spring-boot-basics> "

JAVA_HOME = os.environ.get("JAVA_HOME") or (sorted(glob.glob(str(Path.home() / ".jdks" / "jdk-21*"))) or [""])[-1]
ENV = {**os.environ, "JAVA_HOME": JAVA_HOME, "PATH": JAVA_HOME + r"\bin;" + os.environ["PATH"]}
results = {}


def sync():
    """원본 저장소 → 학생 자리로 복사 (build 폴더 등은 빼고)"""
    subprocess.run(["robocopy", str(ROOT), str(STUDY), "/MIR", "/XD", "build", ".gradle", ".git", "out",
                    "/NFL", "/NDL", "/NJH", "/NJS"], capture_output=True)


def sh(cmd, cwd=STUDY, timeout=600):
    """명령 하나를 실행하고 (화면 줄, 출력) 을 돌려준다. 출력은 UTF-8 로 읽는다."""
    # 학생처럼 PowerShell 에서 실행한다. chcp 65001 을 한 터미널과 같게 글자판을 UTF-8 로 둔다
    ps = ("[Console]::OutputEncoding=[Text.Encoding]::UTF8; $OutputEncoding=[Text.Encoding]::UTF8; "
          + cmd)
    # 출력은 파이프가 아니라 임시 파일로 받는다. (Gradle 데몬이 파이프를 물고 있으면 끝나지 않는다)
    tmp = OUT / "_cmd.txt"
    with open(tmp, "wb") as f:
        subprocess.run(["powershell", "-NoProfile", "-Command", ps], cwd=cwd, stdout=f, stderr=subprocess.STDOUT,
                       env=ENV, timeout=timeout)
    raw = tmp.read_bytes()
    try:
        text = raw.decode("utf-8")
    except UnicodeDecodeError:
        text = raw.decode("cp949", "replace")   # chcp 처럼 Windows 글자판으로 찍는 명령
    return text.replace("\r\n", "\n").rstrip()


def block(group, name, cmds, cwd=STUDY, prompt=PROMPT, show=None):
    """명령 여러 개를 차례로 실행해 'PS ...> 명령' + 출력 모양의 결과 상자를 만든다."""
    lines = []
    for i, c in enumerate(cmds):
        lines.append(prompt + (show[i] if show else c))
        # 터미널에서는 curl 이 진행 막대를 보이지 않는다. 파일로 받으면 보이므로 -s 로 끄고 실행한다 (화면에는 원래 명령)
        if c.startswith("curl.exe"):
            c = c.replace("curl.exe", "curl.exe -sS", 1)
        out = sh(c, cwd)
        if out:
            lines.append(out)
    results.setdefault(group, {})[name] = "\n".join(lines)
    print(f"  {group}/{name}")


def wait_http(url, timeout=120):
    end = time.time() + timeout
    while time.time() < end:
        try:
            urllib.request.urlopen(url, timeout=2)
            return True
        except urllib.error.HTTPError:
            return True
        except Exception:
            time.sleep(1)
    raise SystemExit(f"서버가 켜지지 않음: {url}")


class App:
    """java -jar 로 서버를 켜고 로그를 파일에 모은다."""

    def __init__(self, project):
        self.project = project
        self.dir = STUDY / project
        print(f"[{project}] bootJar")
        out = sh(r".\gradlew.bat -q bootJar", self.dir, timeout=900)
        if "FAIL" in out:
            raise SystemExit(out)
        jar = [p for p in (self.dir / "build" / "libs").glob("*.jar") if not p.name.endswith("plain.jar")][0]
        self.log = self.dir / "build" / "run.log"
        self.f = open(self.log, "wb")
        self.p = subprocess.Popen([str(Path(JAVA_HOME) / "bin" / "java.exe"), "-Dstdout.encoding=UTF-8",
                                   "-Dfile.encoding=UTF-8", "-jar", str(jar)], cwd=self.dir,
                                  stdout=self.f, stderr=subprocess.STDOUT, env=ENV)
        wait_http("http://localhost:8080/")
        time.sleep(1)

    def text(self):
        return self.log.read_bytes().decode("utf-8", "replace").replace("\r\n", "\n")

    def mark(self):
        return len(self.text())

    def since(self, pos):
        return self.text()[pos:]

    def stop(self):
        self.p.terminate()
        self.p.wait(30)
        self.f.close()
        time.sleep(1)


def short_log(lines):
    """로그 한 줄을 교안 폭에 맞게 줄인다: 날짜의 소수점 이하와 스레드 칸을 줄인다."""
    out = []
    for l in lines:
        l = re.sub(r"(\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d)\.\d+\+09:00", r"\1", l)
        l = re.sub(r" --- \[(\w+)\] \[\s*([^\]]+)\] ", r" --- [\1] [\2] ", l)
        out.append(l)
    return "\n".join(out)


def clean_gradle(text):
    """gradlew test 출력에서 테스트가 끝날 때 찍히는 서버 로그와 첫 실행 안내문은 줄여서 보여 준다."""
    out, skipped = [], False
    lines = text.split("\n")
    i = 0
    while i < len(lines):
        l = lines[i]
        if l.startswith("Welcome to Gradle"):            # 처음 한 번만 나오는 새 버전 안내
            while i < len(lines) and not lines[i].startswith("For more details"):
                i += 1
            i += 2
            continue
        noise = re.match(r"\d{4}-\d\d-\d\dT\S+\s+INFO", l) or "Sharing is only supported" in l \
            or l.startswith("Hibernate: drop table")
        if noise:
            if not skipped:
                out.append("... (테스트가 끝나며 찍는 서버 로그 몇 줄 생략) ...")
                skipped = True
        else:
            out.append(l)
        i += 1
    return "\n".join(out)


def clean_compose(text):
    """docker compose 의 진행 표시 줄은 같은 줄이 겹쳐 찍히므로 한 번씩만 남긴다."""
    out = []
    for l in text.split("\n"):
        if l not in out or l.startswith("PS "):
            out.append(l)
    return "\n".join(out)


# ------------------------------------------------------------------ 묶음
def group_setup():
    block("setup", "versions", ["java -version", "docker --version", "git --version"])


def group_hello():
    app = App("hello")
    log = app.text().split("\n")
    keep = [l for l in log if "Tomcat started" in l or "Started HelloApplication" in l]
    results.setdefault("hello", {})["start-log"] = short_log(keep)
    block("hello", "di-report", ["curl.exe http://localhost:8080/di/report"])
    block("hello", "curl-list", ["chcp 65001", "curl.exe http://localhost:8080/api/menus"])
    block("hello", "curl-detail", ["curl.exe -i http://localhost:8080/api/menus/2",
                                   "curl.exe -i http://localhost:8080/api/menus/99"])
    block("hello", "curl-korean", ['curl.exe "http://localhost:8080/api/menus/search?keyword=라테"',
                                   'curl.exe "http://localhost:8080/api/menus/search?keyword=%EB%9D%BC%ED%85%8C"'])
    block("hello", "curl-post", ['curl.exe -i -X POST -H "Content-Type: application/json" '
                                 '-d "@requests/new-menu.json" http://localhost:8080/api/menus',
                                 "curl.exe http://localhost:8080/api/menus"])
    block("hello", "check-abc", ["curl.exe -i http://localhost:8080/api/menus/abc"])
    import shots
    shots.hello()
    app.stop()


def group_board():
    # DB 를 새로 시작해서 학생이 처음 켰을 때와 같게
    sh("docker compose down -v")
    block("board", "compose-up", ["docker compose up -d", "docker compose ps"])
    results["board"]["compose-up"] = clean_compose(results["board"]["compose-up"])
    time.sleep(4)
    app = App("board-ch07")
    log = app.text().split("\n")
    # create table 문만 (Hibernate: 다음 줄부터 빈 줄 전까지)
    s = next(i for i, l in enumerate(log) if "create table posts" in l)
    e = next(i for i in range(s + 1, len(log)) if log[i].strip() == "" or log[i].startswith("Hibernate:"))
    results.setdefault("board", {})["create-table"] = "\n".join(log[s - 1:e]).rstrip()
    block("board", "psql", ['docker exec spring-basic-db psql -U board -d board -c "\\d posts"',
                            'docker exec spring-basic-db psql -U board -d board -c '
                            '"SELECT id, title, author, view_count FROM posts ORDER BY id LIMIT 5"'])
    pos = app.mark()
    urllib.request.urlopen("http://localhost:8080/posts/1").read()
    time.sleep(1)
    sqls = app.since(pos).strip()
    results["board"]["dirty-check"] = sqls
    import shots
    shots.board07()
    app.stop()

    app = App("board-ch08")
    shots.board08()
    app.stop()

    sh("docker compose down -v")
    sh("docker compose up -d")
    time.sleep(4)
    app = App("board-ch09")
    block("board", "api-get", ['curl.exe "http://localhost:8080/api/posts?size=2"',
                               "curl.exe -i http://localhost:8080/api/posts/999"])
    block("board", "api-write", [
        'curl.exe -i -X POST -H "Content-Type: application/json" -d "@requests/new-post.json" '
        'http://localhost:8080/api/posts',
        'curl.exe -i -X PUT -H "Content-Type: application/json" -d "@requests/update-post.json" '
        'http://localhost:8080/api/posts/24',
        "curl.exe -i -X DELETE http://localhost:8080/api/posts/24"])
    block("board", "api-invalid", ['curl.exe -i -X POST -H "Content-Type: application/json" '
                                   '-d "@requests/bad-post.json" http://localhost:8080/api/posts'])
    shots.board09()
    app.stop()
    block("board", "gradle-test", [r".\gradlew.bat test"], cwd=STUDY / "board-ch09",
          prompt=r"PS C:\study\spring-boot-basics\board-ch09> ")
    results["board"]["gradle-test"] = clean_gradle(results["board"]["gradle-test"])


def group_board10():
    sh("docker compose down -v")
    sh("docker compose up -d")
    time.sleep(4)
    app = App("board-ch10")
    block("board10", "psql-members", ['docker exec spring-basic-db psql -U board -d board -c '
                                      '"SELECT id, username, password, name FROM members"'])
    block("board10", "api-auth", [
        'curl.exe -i -X POST -H "Content-Type: application/json" -d "@requests/new-post-auth.json" '
        'http://localhost:8080/api/posts',
        'curl.exe -i -u hong:1234 -X POST -H "Content-Type: application/json" -d "@requests/new-post-auth.json" '
        'http://localhost:8080/api/posts',
        "curl.exe -i -u kim:1234 -X DELETE http://localhost:8080/api/posts/1"])
    import shots
    shots.board10()
    app.stop()
    block("board10", "gradle-test", [r".\gradlew.bat test"], cwd=STUDY / "board-ch10",
          prompt=r"PS C:\study\spring-boot-basics\board-ch10> ")
    results["board10"]["gradle-test"] = clean_gradle(results["board10"]["gradle-test"])


def pick(text, patterns, keep_first=1, exclude=("th:",)):
    """긴 출력에서 patterns 가 들어 있는 줄만 남기고, 건너뛴 곳은 '...' 한 줄로 표시한다.
    exclude 가 들어 있는 줄(템플릿 머리의 설명 주석 등)은 뺀다."""
    lines = text.split("\n")
    out, skipped = [], False
    for i, l in enumerate(lines):
        if i < keep_first or (any(p in l for p in patterns) and not any(x in l for x in exclude)):
            out.append(l)
            skipped = False
        elif not skipped:
            out.append("    ...")
            skipped = True
    return "\n".join(out)


def group_tlab():
    """Thymeleaf 교안: thymeleaf-lab 서버를 켜고 curl 로 만들어진 HTML 을 보고, 화면을 찍는다."""
    app = App("thymeleaf-lab")
    log = app.text().split("\n")
    keep = [l for l in log if "Tomcat started" in l or "Started ThymeleafLabApplication" in l]
    results.setdefault("tlab", {})["start-log"] = short_log(keep)
    block("tlab", "curl-hello", ["chcp 65001", "curl.exe http://localhost:8080/hello"])
    block("tlab", "curl-attr", ["curl.exe http://localhost:8080/attr"])
    results["tlab"]["curl-attr"] = pick(results["tlab"]["curl-attr"],
                                        ["curl.exe", "card", "<input", "<label><input", "<button", "data-book",
                                         "box warning", "sold-out", "<dt>", "<dd>"], exclude=("<!--",))
    block("tlab", "curl-form", ["curl.exe http://localhost:8080/books/new"])
    results["tlab"]["curl-form"] = pick(results["tlab"]["curl-form"],
                                        ["curl.exe", "<form", 'name="title"', 'name="category"', "<option",
                                         'name="tags"', 'name="format"', 'name="soldOut"', "_tags", "_soldOut"])
    block("tlab", "curl-compare", ["curl.exe http://localhost:8080/layout/compare"])
    results["tlab"]["curl-compare"] = pick(results["tlab"]["curl-compare"],
                                           ["curl.exe", "<h2>", 'class="frame"', "notice-box", "원래 div", "price-tag",
                                            "</b> -", "원</span>", "plain-box"], exclude=("<!--",))
    import shots_lab
    pos = app.mark()
    shots_lab.thymeleaf()
    # 실행 창의 오류 로그에서 "무엇이 틀렸나" 를 알려 주는 줄만 (예외 이름으로 시작하는 줄과 Caused by)
    err = [l for l in app.since(pos).split("\n")
           if l.startswith(("org.thymeleaf.exceptions", "Caused by", "org.springframework.expression",
                            "java.lang.IllegalStateException")) and "org.attoparser" not in l]   # 위치만 다시 말하는 줄은 뺀다
    seen = []
    for l in err:
        if l not in seen:
            seen.append(l)
    results["tlab"]["error-log"] = "\n".join(seen)
    app.stop()
    block("tlab", "gradle-test", [r".\gradlew.bat test"], cwd=STUDY / "thymeleaf-lab",
          prompt=r"PS C:\study\spring-boot-basics\thymeleaf-lab> ")
    results["tlab"]["gradle-test"] = clean_gradle(results["tlab"]["gradle-test"])


def group_jlab():
    """JPA 교안: jpa-lab 을 실행하고(테이블 만들기), 장별 테스트를 돌려 메서드마다 콘솔 출력을 모은다."""
    import lab_outputs
    sh("docker compose up -d")
    time.sleep(4)
    d = STUDY / "jpa-lab"
    sh(r".\gradlew.bat -q bootJar", d, timeout=900)
    jar = [p for p in (d / "build" / "libs").glob("*.jar") if not p.name.endswith("plain.jar")][0]
    run = subprocess.run([str(Path(JAVA_HOME) / "bin" / "java.exe"), "-Dstdout.encoding=UTF-8", "-jar", str(jar)],
                         cwd=d, capture_output=True, env=ENV, timeout=300)
    text = run.stdout.decode("utf-8", "replace").replace("\r\n", "\n")
    lines = [l for l in text.split("\n") if l.startswith(("Hibernate:", "▶")) or "Started JpaLabApplication" in l]
    results.setdefault("jlab", {})["app-run"] = short_log(lines)
    block("jlab", "psql", ['docker exec spring-basic-db psql -U board -d board -c "\\dt jpa_lab.*"',
                           'docker exec spring-basic-db psql -U board -d board -c "\\d jpa_lab.posts"',
                           'docker exec spring-basic-db psql -U board -d board -c '
                           '"SELECT id, username, name, role FROM jpa_lab.members"'])
    block("jlab", "gradle-test", [r".\gradlew.bat test"], cwd=d, prompt=r"PS C:\study\spring-boot-basics\jpa-lab> ")
    results["jlab"]["gradle-test"] = clean_gradle(results["jlab"]["gradle-test"])
    for name, body in lab_outputs.test_blocks(d / "build" / "test-results" / "test").items():
        results["jlab"][name] = body


# ------------------------------------------------------------------ 원고 채우기
RUN = re.compile(r"(<!-- run: ([\w]+)/([^\s]+) -->)\n\n```text\n(.*?)```", re.DOTALL)
GUIDES = [GUIDE, ROOT / "docs" / "thymeleaf", ROOT / "docs" / "jpa"]


def fill():
    for p in OUT.glob("*.json"):
        results.setdefault(p.stem, {})
        for k, v in json.loads(p.read_text(encoding="utf-8")).items():
            results[p.stem].setdefault(k, v)
    for md in sorted(m for g in GUIDES for m in g.glob("*.md")):
        text = md.read_text(encoding="utf-8")

        def rep(m):
            g, k = m.group(2), m.group(3)
            if k in results.get(g, {}):
                return f"{m.group(1)}\n\n```text\n{results[g][k]}\n```"
            print(f"  ! 결과 없음: {md.name} {g}/{k}")
            return m.group(0)

        new = RUN.sub(rep, text)
        if new != text:
            md.write_text(new, encoding="utf-8")
            print("  원고 갱신:", md.name)


def main():
    sys.path.insert(0, str(Path(__file__).parent))
    OUT.mkdir(exist_ok=True)
    groups = sys.argv[1:] or ["setup", "hello", "board", "board10", "tlab", "jlab"]
    sync()
    for g in groups:
        print(f"== {g}")
        globals()[f"group_{g}"]()
        (OUT / f"{g}.json").write_text(json.dumps(results.get(g, {}), ensure_ascii=False, indent=1),
                                       encoding="utf-8")
    fill()


if __name__ == "__main__":
    main()
