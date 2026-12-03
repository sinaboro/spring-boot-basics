"""교안의 개념 그림을 만든다.

    pip install matplotlib pillow
    python tools/make_figures.py          → docs/images/fig_*.png

그림마다 함수 하나다. 글씨를 고치려면 함수의 문자열만 바꾸고 다시 실행한다.
브라우저 화면(h*, b*)은 tools/shots.py 가, IntelliJ 화면(ij_*)은 직접 찍은 것이다.
고정폭 글꼴은 한글이 들어 있는 D2Coding 을 쓴다 (환경 변수 D2CODING_DIR 또는 tools/fonts 에서 찾음).
"""

import glob
import os
import re
from pathlib import Path

import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib import font_manager
from matplotlib.patches import FancyArrowPatch, FancyBboxPatch
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "docs" / "images"
OUT.mkdir(parents=True, exist_ok=True)

plt.rcParams["font.family"] = ["Malgun Gothic", "DejaVu Sans"]
plt.rcParams["axes.unicode_minus"] = False

D2 = None
for d in [os.environ.get("D2CODING_DIR", ""), str(ROOT / "tools" / "fonts")]:
    hits = sorted(glob.glob(os.path.join(d, "**", "D2Coding*.ttf"), recursive=True)) if d else []
    if hits:
        D2 = next((h for h in hits if "bold" not in h.lower()), hits[0])
        font_manager.fontManager.addfont(D2)
        break
# D2Coding 이 없으면 Consolas 로 그리고, Consolas 에 없는 한글은 맑은 고딕으로 (matplotlib 3.6+ 글꼴 대체)
MONO = "D2Coding" if D2 else ["Consolas", "Malgun Gothic"]

NAVY, BLUE, GREEN, ORANGE, RED, PURPLE, GREY = ("#1f3a5f", "#2b6cb0", "#2f8f6b", "#e8890c", "#c0392b",
                                                "#7d3c98", "#6b7280")
LIGHT = {"navy": "#e8eef6", "blue": "#e3eefa", "green": "#e3f4ec", "orange": "#fdf0dc",
         "red": "#fbe5e2", "purple": "#f1e6f6", "grey": "#f1f2f4", "dark": "#1e1e1e"}
EDGE = {"navy": NAVY, "blue": BLUE, "green": GREEN, "orange": ORANGE, "red": RED,
        "purple": PURPLE, "grey": GREY, "dark": "#1e1e1e"}


# ============================================================ 그리기 도구
def canvas(w, h):
    fig = plt.figure(figsize=(w / 2.54 * 1.25, h / 2.54 * 1.25), dpi=200)
    ax = fig.add_axes([0, 0, 1, 1])
    ax.set_xlim(0, w)
    ax.set_ylim(0, h)
    ax.axis("off")
    return fig, ax


def save(fig, name):
    fig.savefig(OUT / f"{name}.png", dpi=200, facecolor="white")
    plt.close(fig)
    print("그림:", name)


def box(ax, x, y, w, h, s="", color="blue", size=11, bold=False, fill=True, round_=0.25,
        tcolor=None, ls="-", lw=1.6, mono=False):
    ax.add_patch(FancyBboxPatch((x, y), w, h, boxstyle=f"round,pad=0,rounding_size={round_}",
                                facecolor=LIGHT[color] if fill else "white", edgecolor=EDGE[color],
                                linewidth=lw, linestyle=ls))
    if s:
        ax.text(x + w / 2, y + h / 2, s, ha="center", va="center", fontsize=size,
                fontweight="bold" if bold else "normal", color=tcolor or "#1f2937", linespacing=1.35,
                family=MONO if mono else None)


def text(ax, x, y, s, size=10, color="#1f2937", bold=False, ha="center", va="center", mono=False, **kw):
    ax.text(x, y, s, ha=ha, va=va, fontsize=size, color=color, fontweight="bold" if bold else "normal",
            linespacing=1.4, family=MONO if mono else None, **kw)


def arrow(ax, x1, y1, x2, y2, color=NAVY, label="", lsize=10, loff=(0, 0.3), rad=0.0, lw=1.8, ls="-"):
    ax.add_patch(FancyArrowPatch((x1, y1), (x2, y2), arrowstyle="-|>", mutation_scale=16, color=color,
                                 linewidth=lw, connectionstyle=f"arc3,rad={rad}", linestyle=ls,
                                 shrinkA=2, shrinkB=2))
    if label:
        ax.text((x1 + x2) / 2 + loff[0], (y1 + y2) / 2 + loff[1], label, ha="center", va="center",
                fontsize=lsize, color=color, fontweight="bold",
                bbox=dict(boxstyle="round,pad=0.15", fc="white", ec="none"))


def term_box(ax, x, y, w, h, lines, size=11):
    """그림 안의 작은 터미널 (검은 바탕)"""
    box(ax, x, y, w, h, "", "dark", round_=0.2)
    for i, (s, c) in enumerate(lines):
        text(ax, x + 0.4, y + h - 0.55 - i * 0.62, s, size, c, ha="left", mono=True)


def brace(ax, x1, x2, y, label, color, size=10, up=False, sub=""):
    """x1~x2 아래(또는 위)에 괄호 선과 설명"""
    d = 0.25 if up else -0.25
    ax.plot([x1, x1, x2, x2], [y, y + d, y + d, y], color=color, lw=1.6)
    ax.plot([(x1 + x2) / 2] * 2, [y + d, y + d * 2.2], color=color, lw=1.6)
    text(ax, (x1 + x2) / 2, y + d * 4.2, label, size, color, True)
    if sub:
        text(ax, (x1 + x2) / 2, y + d * 6.8, sub, size - 1.5, "#374151")




def main():
    """python tools/make_figures.py            모든 그림
       python tools/make_figures.py fig_t_ssr  이름이 맞는 그림만"""
    import sys
    import figures_lab
    import figures_more
    import figures_spring
    only = sys.argv[1:]
    for f in figures_spring.ALL + figures_lab.ALL + figures_more.ALL:
        if not only or f.__name__ in only:
            f()


if __name__ == "__main__":
    main()
