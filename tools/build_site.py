r"""build_site.py - GitHub Pages 용 웹 교안을 만든다 (강사용)

    pip install markdown
    python tools\build_site.py

docs/guide/*.md (PDF 와 같은 원고)를 HTML 로 바꿔
  docs/index.html            첫 화면 (과정 소개, 목차, 실습 폴더, PDF)
  docs/guide/ch01.html …     장별 읽기 화면 (왼쪽 목차, 코드 [복사] 단추, 이전/다음)
를 만든다. GitHub Pages 는 main 브랜치의 /docs 폴더를 공개하도록 설정한다.

저장소 이름(git remote)과 과정 제목·소개·폴더 설명(README.md)을 읽어 쓰므로
linux-terminal-basics 와 spring-boot-basics 두 저장소에 이 파일을 그대로 넣어 쓴다.
원고(.md)를 고친 뒤 build_guide.py(PDF)와 이 스크립트를 실행하고 push 하면 사이트가 바뀐다.
"""
import html
import re
import subprocess
from pathlib import Path
from urllib.parse import quote

import markdown

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
GUIDE = DOCS / "guide"

# 저장소 주소 (git remote 에서 읽는다) → 사이트·내려받기·코드 링크
_remote = subprocess.run(["git", "-C", str(ROOT), "remote", "get-url", "origin"], capture_output=True, text=True).stdout
REPO = re.search(r"github\.com[/:]([^/]+/[^/.\s]+)", _remote)[1]
OWNER, NAME = REPO.split("/")
SITE = f"https://{OWNER}.github.io/{NAME}/"
BLOB = f"https://github.com/{REPO}/blob/main/"           # 파일 보기
TREE = f"https://github.com/{REPO}/tree/main/"           # 폴더 보기
ZIP = f"https://github.com/{REPO}/archive/refs/heads/main.zip"

# 저장소마다 다른 것 (색, 로고 글자, 첫 화면 그림, PDF, 첫 단추가 가리킬 장)
SITES = {
    "linux-terminal-basics": dict(acc="#e95420", acc2="#c34113", logo=("리눅스", "터미널 기초"),
                                  pdf="리눅스_터미널_기초_학습교안.pdf", hero="term_nano.png",
                                  hero_cap="터미널 편집기 nano 로 파일 고치기 (3장)", icon=">_"),
    "spring-boot-basics": dict(acc="#6db33f", acc2="#3d7d1e", logo=("Spring Boot", "기초"),
                               pdf="SpringBoot_기초_학습교안.pdf", hero="b10_detail_owner.png",
                               hero_cap="10장에서 완성하는 로그인 게시판", icon="🌱",
                               # 보충 교안: (원고 폴더 이름, 제목, PDF, 실습 폴더, 한 줄 소개)
                               extra=[("thymeleaf", "Thymeleaf 보충 교안", "SpringBoot_Thymeleaf_교안.pdf",
                                       "thymeleaf-lab", "표현식 · 반복 · 폼과 검증 오류 · 레이아웃 · 자주 하는 실수 (본 과정 4·7·8장과 함께)"),
                                      ("jpa", "JPA 보충 교안", "SpringBoot_JPA_교안.pdf", "jpa-lab",
                                       "영속성 컨텍스트 · 트랜잭션 · 쿼리 메서드 · 연관관계 · N+1 을 SQL 로 확인 (본 과정 5·6·10장과 함께)")]),
}
CFG = SITES[NAME]
EXTRA = CFG.get("extra", [])   # 보충 교안이 없는 저장소는 빈 목록 (예전과 같은 결과)


def web_name(md_file):
    """원고 파일 이름 → 웹 파일 이름 (03_요청과응답.md → ch03, A_오류해결.md → appA)"""
    head = md_file.stem.split("_")[0]
    return f"ch{head}" if head.isdigit() else f"app{head}"


def menu_name(title):
    """'# 3장. 요청과 응답 - REST API 기초' → '3장 요청과 응답 - REST API 기초'"""
    return re.sub(r"^(\d+장|부록 [A-Z])\.\s*", r"\1 ", title)


def chapters(folder=GUIDE):
    out = []
    for f in sorted(folder.glob("*.md")):
        md = f.read_text(encoding="utf-8").replace("\r\n", "\n")   # Windows 줄 끝(CRLF)을 LF 로
        title = re.search(r"^# (.+)$", md, re.M)[1]
        shot = re.search(r"!\[[^\]]*\]\(\.\./images/((?!fig_)[^)]+\.(?:png|jpg))\)", md)   # 실행 화면 먼저
        fig = re.search(r"!\[[^\]]*\]\(\.\./images/([^)]+\.(?:png|jpg))\)", md)
        out.append(dict(src=f, md=md, title=title, menu=menu_name(title), name=web_name(f),
                        thumb=(shot or fig)[1] if (shot or fig) else None))
    return out


# ------------------------------------------------------------------ 마크다운 → HTML
def prepare(md):
    """python-markdown 이 잘 읽도록 원고를 조금 다듬는다 (코드 상자 안은 건드리지 않는다)"""
    out, in_code = [], False
    for line in md.split("\n"):
        if line.lstrip().startswith("```"):
            in_code = not in_code
            if in_code and out and out[-1].strip() and not out[-1].startswith("<!--"):
                out.append("")                                       # 코드 상자 앞에 빈 줄
            out.append(line)
            continue
        if not in_code:
            line = re.sub(r"^ {2,3}([-*] )", r"    \1", line)        # 2~3칸 들여 쓴 하위 목록 → 4칸
            line = re.sub(r"^\*\*\[PS\]\*\*(.*)$", r'<p class="where"><b>PowerShell</b>\1</p>', line)
            prev = out[-1] if out else ""
            if re.match(r"^(\d+\.|[-*]) ", line) and prev.strip() and not re.match(r"^\s*(\d+\.|[-*]) ", prev):
                out.append("")                                       # 문단 바로 뒤 목록 앞에 빈 줄
        out.append(line)
    return "\n".join(out)


def slug(value, sep):
    return re.sub(r"\s+", "-", re.sub(r"[^\w\s가-힣-]", "", value)).strip("-").lower()


def to_html(md):
    conv = markdown.Markdown(extensions=["tables", "fenced_code", "toc", "sane_lists"],
                             extension_configs={"toc": {"slugify": slug}}, lazy_ol=False)
    body = conv.convert(prepare(md))
    # <!-- file: 경로 --> → 코드 상자 위에 "파일 이름 + GitHub 에서 보기" 줄
    body = re.sub(r"<!--\s*file:\s*([^\s]+)\s*-->",
                  lambda m: f'<div class="file"><span>📄 {html.escape(m[1])}</span>'
                            f'<a href="{BLOB}{quote(m[1])}" target="_blank">GitHub 에서 보기</a></div>', body)
    # <!-- run: ... --> (실행 결과 표시) → "실행 결과" 이름표
    body = re.sub(r"<!--\s*run:\s*[^>]*-->", '<div class="out">실행 결과</div>', body)
    body = re.sub(r'<p><img alt="([^"]*)" src="([^"]+)" ?/?></p>',
                  lambda m: (f'<figure><a href="{m[2]}" target="_blank"><img src="{m[2]}" alt="{m[1]}" loading="lazy"></a>'
                             f'<figcaption>{m[1]}</figcaption></figure>'), body)
    body = re.sub(r'<img alt="([^"]*)" src="([^"]+)" ?/?>',
                  lambda m: f'<img src="{m[2]}" alt="{m[1]}" loading="lazy">', body)
    body = body.replace("\\|", "|")   # 표 칸 안의 `\|` (글자 | 를 뜻하는 표시)가 코드 속에 그대로 남는 것을 되돌린다
    body = body.replace("<blockquote>", '<blockquote class="note">')
    body = body.replace("<table>", '<div class="tbl"><table>').replace("</table>", "</table></div>")
    return body


# ------------------------------------------------------------------ README 에서 과정 정보 읽기
README = (ROOT / "README.md").read_text(encoding="utf-8")
TITLE = re.search(r"^# (.+)$", README, re.M)[1].replace(" 학습 교안", "")
INTRO = README.split("\n\n")[1].strip()                        # 제목 아래 첫 문단


def readme_folders():
    """README '## 폴더 구성' 의 맨 왼쪽 줄 '이름   설명' → (경로, 설명, 폴더인가). docs/ tools/ 는 뺀다"""
    block = re.search(r"## 폴더 구성\s+```text\n(.*?)```", README, re.S)[1]
    out = []
    for line in block.split("\n"):
        m = re.match(r"^([\w./-]+?)\s{2,}(.+)$", line)
        if m and not m[1].startswith(("docs", "tools")):
            out.append((m[1].rstrip("/"), m[2].strip(), m[1].endswith("/")))
    return out


# ------------------------------------------------------------------ 공통 틀
CSS = """
:root{--ink:#1f2328;--sub:#59636e;--line:#e3e6ea;--bg:#f7f8fa;--card:#fff;--navy:#1f2a37;--acc:ACC;--acc2:ACC2;
--note:#fff7e8;--noteline:#e8890c;--code:#f3f5f7;--out:#fbfbf3;--link:#0969da}
@media (prefers-color-scheme:dark){:root:not([data-theme="light"]){--ink:#e6edf3;--sub:#9da7b3;--line:#30363d;--bg:#0f141a;
--card:#161b22;--navy:#0b1017;--note:#2a2312;--noteline:#c77a12;--code:#1b222b;--out:#1d1f16;--link:#58a6ff;--acc2:ACC}}
*{box-sizing:border-box}html{-webkit-text-size-adjust:100%}
body{margin:0;background:var(--bg);color:var(--ink);font:16px/1.75 "Pretendard","Malgun Gothic","Apple SD Gothic Neo",sans-serif;word-break:keep-all}
a{color:var(--link)}img{max-width:100%;height:auto}
header.top{background:var(--navy);color:#fff;position:sticky;top:0;z-index:5}
header.top .in{max-width:1180px;margin:0 auto;padding:10px 16px;display:flex;gap:10px;align-items:center}
header.top a{color:#fff;text-decoration:none}.logo{font-weight:800;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}.logo b{color:var(--acc)}
header.top .sp{flex:1}header.top .btn{font-size:14px;border:1px solid #ffffff55;border-radius:8px;padding:4px 10px;white-space:nowrap}
.wrap{max-width:1180px;margin:0 auto;padding:0 16px}
.doc{display:grid;grid-template-columns:250px minmax(0,1fr);gap:32px;padding:24px 16px 60px;max-width:1180px;margin:0 auto}
.side{position:sticky;top:64px;align-self:start;max-height:calc(100vh - 80px);overflow:auto;font-size:14px}
.side a{display:block;padding:5px 10px;border-radius:6px;color:var(--ink);text-decoration:none;line-height:1.45}
.side a.on{background:var(--acc);color:#fff;font-weight:700}.side a:hover:not(.on){background:var(--line)}
.side .pdf{margin-top:14px;border-top:1px solid var(--line);padding-top:10px}
article{min-width:0}
article h1{font-size:28px;line-height:1.35;margin:0 0 20px;padding-bottom:12px;border-bottom:4px solid var(--acc)}
article h2{font-size:22px;margin:40px 0 12px;padding-left:10px;border-left:5px solid var(--acc2)}
article h3{font-size:18px;margin:28px 0 8px}
figure{margin:18px 0;text-align:center}.heroimg img{max-width:760px;width:100%}figure img{border:1px solid var(--line);border-radius:8px;background:#fff}
figcaption{font-size:13px;color:var(--sub);margin-top:6px}
.tbl{overflow-x:auto;margin:14px 0}table{border-collapse:collapse;width:100%;font-size:15px}
th{background:var(--navy);color:#fff;text-align:left}th,td{padding:7px 10px;border:1px solid var(--line);vertical-align:top}
blockquote.note{margin:16px 0;padding:10px 16px;background:var(--note);border-left:5px solid var(--noteline);border-radius:6px}
blockquote.note p{margin:6px 0}
code{background:var(--code);padding:1px 5px;border-radius:4px;font-family:Consolas,"D2Coding",monospace;font-size:.92em}
p.where{margin:18px 0 -8px;font-size:14px;color:var(--sub)}p.where b{color:#1d5fa8;margin-right:6px}
.file,.out{display:flex;justify-content:space-between;gap:10px;align-items:center;margin:18px 0 -6px;padding:6px 12px;
background:var(--navy);color:#dfe6ee;border-radius:8px 8px 0 0;font:13px Consolas,"Malgun Gothic",monospace}
.out{background:#6b6b4e;color:#fff;width:max-content}
.file a{color:var(--acc);font-family:inherit;white-space:nowrap}.file span{overflow-wrap:anywhere}
.file+pre,.out+pre{border-top-left-radius:0;margin-top:6px}.file+pre{border-top-right-radius:0}
.out+pre{background:var(--out)}
pre{position:relative;background:var(--code);padding:34px 14px 12px;border-radius:8px;overflow-x:auto;border:1px solid var(--line)}
pre{line-height:1.55}pre code{display:block;background:none;padding:0;font-size:14px;line-height:1.55}
pre code.hljs{padding:0!important;background:none!important}
.copy{position:absolute;top:6px;right:6px;font-size:12px;padding:3px 9px;border-radius:6px;border:1px solid var(--line);
background:var(--card);color:var(--ink);cursor:pointer;opacity:.85}.copy:hover{opacity:1}.copy.ok{background:#2da44e;color:#fff;border-color:#2da44e}
.pager{display:flex;gap:12px;justify-content:space-between;margin-top:48px;padding-top:20px;border-top:1px solid var(--line)}
.pager a{flex:1;padding:12px 14px;border:1px solid var(--line);border-radius:10px;text-decoration:none;color:var(--ink);background:var(--card)}
.pager a small{display:block;color:var(--sub)}.pager .next{text-align:right}
select.jump{display:none;width:100%;font-size:16px;padding:8px;margin-bottom:12px;border-radius:8px;border:1px solid var(--line);background:var(--card);color:var(--ink)}
@media (max-width:860px){.doc{display:block;padding-top:16px}.side{display:none}select.jump{display:block}article h1{font-size:23px}
header.top .hide-s{display:none}}
.hero{background:var(--navy);color:#fff;padding:44px 0 36px}
.hero h1{font-size:38px;margin:0 0 10px;line-height:1.25}.hero h1 b{color:var(--acc)}
.hero p{margin:6px 0;color:#c9d4e0;max-width:780px}.hero p strong{color:#fff}.hero .cta{display:flex;flex-wrap:wrap;gap:10px;margin-top:22px}
.cta a{padding:11px 18px;border-radius:10px;text-decoration:none;font-weight:700}
.cta .main{background:var(--acc);color:#fff}.cta .sub{border:1px solid #ffffff66;color:#fff}
section{padding:36px 0 8px}section h2{font-size:24px;margin:0 0 6px}section .lead{color:var(--sub);margin:0 0 18px}
.toc{list-style:none;padding:0;margin:0;display:grid;grid-template-columns:repeat(auto-fill,minmax(330px,1fr));gap:10px}
.toc a{display:flex;gap:12px;align-items:center;padding:8px;border-radius:10px;text-decoration:none;color:var(--ink);
background:var(--card);border:1px solid var(--line)}
.toc a:hover{border-color:var(--acc)}
.toc img{width:96px;height:58px;object-fit:cover;object-position:left top;border:1px solid var(--line);border-radius:6px;background:#fff;flex:none}
.toc .noimg{width:96px;height:58px;border-radius:6px;background:var(--code);flex:none}
.dl{display:grid;grid-template-columns:repeat(auto-fill,minmax(260px,1fr));gap:10px}
.dl a{display:block;background:var(--card);border:1px solid var(--line);border-radius:10px;padding:10px 14px;text-decoration:none;color:var(--ink)}
.dl a:hover{border-color:var(--acc)}.dl b{font-family:Consolas,monospace}.dl small{display:block;color:var(--sub)}
footer{padding:40px 0 50px;color:var(--sub);font-size:14px;text-align:center}
@media (max-width:600px){.hero h1{font-size:28px}.toc{grid-template-columns:1fr}}
""".replace("ACC2", CFG["acc2"]).replace("ACC", CFG["acc"])

# 코드 색 구분(highlight.js)과 [복사] 단추
SCRIPT = """
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/highlight.js/11.9.0/styles/github.min.css" media="(prefers-color-scheme: light)">
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/highlight.js/11.9.0/styles/github-dark.min.css" media="(prefers-color-scheme: dark)">
<script src="https://cdnjs.cloudflare.com/ajax/libs/highlight.js/11.9.0/highlight.min.js"></script>
<script src="https://cdnjs.cloudflare.com/ajax/libs/highlight.js/11.9.0/languages/powershell.min.js"></script>
<script src="https://cdnjs.cloudflare.com/ajax/libs/highlight.js/11.9.0/languages/dockerfile.min.js"></script>
<script>
document.querySelectorAll('pre code').forEach(function(el){
  if(window.hljs && !/language-(text|plaintext)/.test(el.className)){ try{ hljs.highlightElement(el); }catch(e){} }
  var b=document.createElement('button'); b.className='copy'; b.textContent='복사';
  b.onclick=function(){                       // 코드 상자의 글자를 그대로 클립보드에 복사
    navigator.clipboard.writeText(el.innerText).then(function(){
      b.textContent='복사됨'; b.classList.add('ok');
      setTimeout(function(){ b.textContent='복사'; b.classList.remove('ok'); },1500);
    });
  };
  el.parentNode.appendChild(b);
});
</script>"""

# 카카오톡 안 브라우저로 열면 바깥 브라우저로 다시 연다 (코드 복사·PDF 가 잘 안 되므로)
KAKAO = """<script>
if(/KAKAOTALK/i.test(navigator.userAgent)){location.href='kakaotalk://web/openExternal?url='+encodeURIComponent(location.href);}
</script>"""


def page(title, body, rel="", code=False):
    desc = html.escape(re.sub(r"\*\*|\n", " ", INTRO))
    icon = quote(f"<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'><rect width='24' height='24' rx='5' "
                 f"fill='{CFG['acc']}'/><text x='12' y='17' font-size='12' text-anchor='middle' fill='white' "
                 f"font-family='monospace' font-weight='bold'>{html.escape(CFG['icon'])}</text></svg>")
    first = "guide/ch00.html"
    return f"""<!doctype html>
<html lang="ko"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>{html.escape(title)}</title>
<meta name="description" content="{desc}">
<meta property="og:title" content="{html.escape(title)}"><meta property="og:description" content="{desc}">
<meta property="og:image" content="{SITE}images/{quote(CFG['hero'])}"><meta property="og:type" content="website">
<link rel="icon" href="data:image/svg+xml,{icon}">
{KAKAO}
<style>{CSS}</style></head><body>
<header class="top"><div class="in">
<a class="logo" href="{rel}index.html"><b>{CFG['logo'][0]}</b> {CFG['logo'][1]}</a><span class="sp"></span>
<a class="btn hide-s" href="{rel}{first}">처음부터</a>
<a class="btn" href="{rel}index.html#chapters">목차</a>
<a class="btn" href="{rel}{quote(CFG['pdf'])}" target="_blank">PDF</a>
<a class="btn" href="https://github.com/{REPO}" target="_blank">GitHub</a>
</div></header>
{body}
{SCRIPT if code else ""}
</body></html>"""


# ------------------------------------------------------------------ 장별 화면
def build_chapters(folder=GUIDE, book_title=None, pdf=None):
    """원고 폴더 하나(본 교안 docs/guide 또는 보충 교안 docs/thymeleaf ...)의 장별 화면을 그 폴더에 만든다"""
    book_title = book_title or TITLE
    pdf = pdf or CFG["pdf"]
    chs = chapters(folder)
    for i, ch in enumerate(chs):
        side = "".join(f'<a href="{c["name"]}.html"{" class=on" if c is ch else ""}>{html.escape(c["menu"])}</a>'
                       for c in chs)
        side += f'<div class="pdf"><a href="../{quote(pdf)}" target="_blank">📕 PDF 교안 (인쇄용)</a></div>'
        if folder != GUIDE:   # 보충 교안에서는 본 교안으로 돌아가는 길을 둔다
            side += '<div class="pdf"><a href="../index.html#extra">← 본 과정·보충 교안 목록</a></div>'
        jump = "".join(f'<option value="{c["name"]}.html"{" selected" if c is ch else ""}>{html.escape(c["menu"])}</option>'
                       for c in chs)
        prev = chs[i - 1] if i > 0 else None
        nxt = chs[i + 1] if i + 1 < len(chs) else None
        pager = '<nav class="pager">'
        pager += f'<a href="{prev["name"]}.html"><small>← 이전</small>{html.escape(prev["menu"])}</a>' if prev else "<span></span>"
        pager += (f'<a class="next" href="{nxt["name"]}.html"><small>다음 →</small>{html.escape(nxt["menu"])}</a>' if nxt
                  else '<a class="next" href="../index.html"><small>처음으로 →</small>과정 첫 화면</a>')
        pager += "</nav>"
        body = f"""<div class="doc">
<nav class="side">{side}</nav>
<article>
<select class="jump" onchange="location.href=this.value" aria-label="장 이동">{jump}</select>
{to_html(ch["md"])}
{pager}
</article></div>
<footer>{html.escape(book_title)} · 강사 김대철 · <a href="https://github.com/{REPO}">GitHub</a></footer>"""
        (folder / f"{ch['name']}.html").write_text(page(f"{ch['title']} - {book_title}", body, "../", code=True),
                                                   encoding="utf-8")
    print(f"  장별 화면: {folder.name} {len(chs)}개")


# ------------------------------------------------------------------ 첫 화면
def extra_sections():
    """첫 화면의 '보충 교안' 부분 (보충 교안이 없으면 빈 글자)"""
    if not EXTRA:
        return ""
    out = ('<section id="extra"><h2>보충 교안</h2><p class="lead">본 과정에서 짧게 지나간 주제를 따로 깊게 다룬다. '
           '실습 프로젝트가 따로 있고, 그 장을 마친 뒤나 복습할 때 본다.</p>')
    for folder, title, pdf, lab, lead in EXTRA:
        items = ""
        for c in chapters(DOCS / folder):
            img = (f'<img src="images/{quote(c["thumb"])}" alt="" loading="lazy">' if c["thumb"]
                   else '<span class="noimg"></span>')
            items += f'<li><a href="{folder}/{c["name"]}.html">{img}<span>{html.escape(c["menu"])}</span></a></li>'
        out += (f'<h3>{html.escape(title)}</h3><p class="lead">{html.escape(lead)} · 실습 폴더 '
                f'<a href="{TREE}{quote(lab)}" target="_blank"><code>{html.escape(lab)}</code></a> · '
                f'<a href="{quote(pdf)}" target="_blank">PDF</a></p><ol class="toc">{items}</ol>')
    return out + "</section>"


def build_index():
    items = ""
    for c in chapters():
        img = (f'<img src="images/{quote(c["thumb"])}" alt="" loading="lazy">' if c["thumb"]
               else '<span class="noimg"></span>')
        items += f'<li><a href="guide/{c["name"]}.html">{img}<span>{html.escape(c["menu"])}</span></a></li>'
    folders = "".join(f'<a href="{(TREE if d else BLOB)}{quote(p)}" target="_blank"><b>{html.escape(p)}{"/" if d else ""}</b>'
                      f'<small>{html.escape(t)}</small></a>' for p, t, d in readme_folders())
    intro = markdown.markdown(INTRO)
    extra_pdfs = "".join(f'<a href="{quote(p)}" target="_blank"><b>{html.escape(p)}</b><small>{html.escape(t)}</small></a>'
                         for _, t, p, _, _ in EXTRA)
    title = html.escape(TITLE)
    title = title.replace(CFG["logo"][0], f"<b>{CFG['logo'][0]}</b>", 1)
    body = f"""<div class="hero"><div class="wrap">
<h1>{title}</h1>
{intro}
<div class="cta">
<a class="main" href="guide/ch00.html">0장부터 시작 →</a>
<a class="sub" href="#chapters">목차</a>
<a class="sub" href="{quote(CFG['pdf'])}" target="_blank">PDF 교안</a>
<a class="sub" href="{ZIP}">실습 파일 전체 받기 (ZIP)</a>
</div>
</div></div>
<div class="wrap">
<section><figure class="heroimg"><img src="images/{quote(CFG['hero'])}" alt="{html.escape(CFG['hero_cap'])}" loading="lazy">
<figcaption>{html.escape(CFG['hero_cap'])}</figcaption></figure></section>
<section id="chapters"><h2>과정 목차</h2><p class="lead">각 장은 개념 → 따라 하기 → 실행 결과 → 확인 문제 순서입니다. 풀이는 마지막 부록에 있습니다.
실행 결과는 모두 실제로 실행해서 얻은 것입니다.</p>
<ol class="toc">{items}</ol></section>
{extra_sections()}
<section id="code"><h2>실습 폴더</h2><p class="lead">한 번에 받으려면 <code>git clone https://github.com/{REPO}.git</code> 또는
<a href="{ZIP}">전체 ZIP</a> 이 편합니다.</p>
<div class="dl">{folders}</div></section>
<section id="pdf"><h2>PDF 교안</h2><p class="lead">웹 교안과 같은 내용입니다. 인쇄하거나 내려받아 볼 때 쓰세요.</p>
<div class="dl"><a href="{quote(CFG['pdf'])}" target="_blank"><b>{html.escape(CFG['pdf'])}</b><small>전체 (인쇄용)</small></a>{extra_pdfs}</div></section>
</div>
<footer>강사 김대철 · <a href="https://github.com/{REPO}">GitHub 저장소</a></footer>"""
    (DOCS / "index.html").write_text(page(f"{TITLE} 학습 교안", body), encoding="utf-8")
    print("  첫 화면: index.html")


if __name__ == "__main__":
    build_chapters()
    for folder, title, pdf, _, _ in EXTRA:
        build_chapters(DOCS / folder, title, pdf)
    build_index()
    (DOCS / ".nojekyll").write_text("", encoding="utf-8")    # Jekyll 변환 끄기 (파일을 있는 그대로 공개)
