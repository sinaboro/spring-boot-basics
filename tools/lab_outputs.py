"""jpa-lab 테스트가 콘솔에 찍은 출력을 테스트 메서드별로 잘라 낸다 (run_outputs.py 의 jlab 묶음이 쓴다).

Gradle 은 테스트 클래스마다 build/test-results/test/TEST-*.xml 에 콘솔 출력(system-out)을 남긴다.
LabTestSupport 가 메서드마다 '========== 시작: 이름 ==========' ~ '========== 끝 ==========' 을 찍으므로 그 사이를 자른다.
"""

import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path


def test_blocks(result_dir):
    out = {}
    for xml in sorted(Path(result_dir).glob("TEST-*.xml")):
        text = ET.parse(xml).getroot().findtext("system-out") or ""
        text = text.replace("\r\n", "\n")
        for m in re.finditer(r"========== 시작: (\S+)\(\) ==========\n(.*?)========== 끝 ==========", text, re.S):
            body = m.group(2).rstrip()
            body = re.sub(r"\n{3,}", "\n\n", body)
            out[m.group(1)] = body
    return out


if __name__ == "__main__":
    blocks = test_blocks(sys.argv[1])
    for name in sys.argv[2:] or blocks:
        print(f"##### {name}\n{blocks[name]}\n")
