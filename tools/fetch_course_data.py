# -*- coding: utf-8 -*-
"""
抓取并组装新概念英语课程数据：
  1) 点读站 nce.ichochy.com（数据源 nce.mleo.site）：逐句中英对照 .lrc + 音频 mp3
  2) 教材站 ncego.com：每课单词表（音标 / 词性 / 释义）

输出：app/src/main/assets/courses.json（在工程根目录执行：python tools/fetch_course_data.py）
"""
import json
import os
import re
import sys
import time
import html
import urllib.parse
import urllib.request
from concurrent.futures import ThreadPoolExecutor

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "app", "src", "main", "assets", "courses.json")
CACHE = os.path.join(ROOT, ".cache_course_data")
os.makedirs(CACHE, exist_ok=True)

UA = {"User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/120 Safari/537.36"}

BOOKS = [
    dict(id="nce1", key="NCE1", site="nce1", title="新概念英语 第一册",
         subtitle="First Things First · 英语初阶", level="A1 入门", accent="#3A6DF0",
         description="从零开始：语音、语调与生活对话，学完掌握约 1000 个常用词与基本句型。"),
    dict(id="nce2", key="NCE2", site="nce2", title="新概念英语 第二册",
         subtitle="Practice and Progress · 实践与进步", level="A2 进阶", accent="#16A37B",
         description="在语法与阅读上进阶：时态、从句、摘要写作，约 4000 词与 90% 常用语法。"),
    dict(id="nce3", key="NCE3", site="nce3", title="新概念英语 第三册",
         subtitle="Developing Skills · 培养技能", level="B1 中高级", accent="#FF9F43",
         description="地道长文与细腻逻辑，练听读写与句子仿写，词汇可扩展到 1 万+。"),
    dict(id="nce4", key="NCE4", site="nce4", title="新概念英语 第四册",
         subtitle="Fluency in English · 流利英语", level="B2 高级", accent="#8B5CF6",
         description="大师级文章：文化、经济、哲学与艺术，冲刺高阶阅读与写作。"),
]


def fetch(url, tries=4, timeout=45):
    last = None
    for i in range(tries):
        try:
            req = urllib.request.Request(url, headers=UA)
            with urllib.request.urlopen(req, timeout=timeout) as r:
                return r.read()
        except Exception as e:  # noqa: BLE001
            last = e
            time.sleep(1.2 * (i + 1))
    raise last


def cached(name, url):
    path = os.path.join(CACHE, name)
    if os.path.exists(path) and os.path.getsize(path) > 200:
        with open(path, "rb") as f:
            return f.read()
    data = fetch(url)
    with open(path, "wb") as f:
        f.write(data)
    return data


# ---------------- 单词表（ncego.com） ----------------

HEAD_RE = re.compile(
    r'<h3 class="h4[^"]*">\s*<a href="/lessons/(\d+)"[^>]*>(.*?)</a>\s*'
    r'<small[^>]*>(.*?)</small>',
    re.S,
)
WORD_BLOCK_RE = re.compile(r'<div class="col-12 col-md-6 col-lg-4[^"]*">(.*?)</div>', re.S)
WORD_RE = re.compile(r'<a href="/word/[^"]*"[^>]*>(.*?)</a>', re.S)
PHON_RE = re.compile(r'<small class="text-gray">\s*(?:<em class="phonetic">/</em>)?(.*?)(?:<em\s+class="phonetic">/</em>)?\s*</small>', re.S)
BADGE_RE = re.compile(r'<span class="badge[^"]*">\s*(.*?)\s*</span>', re.S)
MEAN_RE = re.compile(r'<small class="text-gray">(.*?)</small>', re.S)


def clean(text):
    text = re.sub(r"<[^>]+>", "", text)
    return html.unescape(text).replace("\xa0", " ").strip()


def parse_words_page(book):
    raw = cached(f"words-{book['site']}.html", f"https://www.ncego.com/books/words/{book['site']}")
    page = raw.decode("utf-8", "replace")
    heads = list(HEAD_RE.finditer(page))
    lessons = {}
    for idx, head in enumerate(heads):
        title_en = clean(head.group(2))
        title_zh = clean(head.group(3))
        start = head.end()
        end = heads[idx + 1].start() if idx + 1 < len(heads) else len(page)
        chunk = page[start:end]

        words = []
        for block in WORD_BLOCK_RE.findall(chunk):
            m_word = WORD_RE.search(block)
            if not m_word:
                continue
            word = clean(m_word.group(1))
            badge = BADGE_RE.search(block)
            pos = clean(badge.group(1)) if badge else ""
            means = MEAN_RE.findall(block)
            meaning = clean(means[-1]) if means else ""
            phon = ""
            m_phon = PHON_RE.search(block)
            if m_phon:
                phon = clean(m_phon.group(1))
                if "/" not in phon:
                    phon = f"/{phon}/"
            if not word or not meaning:
                continue
            words.append(
                dict(word=word, phonetic=phon, pos=pos, meaning=meaning, example="")
            )

        num = None
        m_num = re.search(r"Lesson\s+(\d+)", title_en)
        if m_num:
            num = int(m_num.group(1))
        if num is not None:
            lessons[num] = dict(titleEn=title_en, titleZh=title_zh, words=words)
    return lessons


# ---------------- 课文 + 音频（点读站） ----------------

LRC_LINE = re.compile(r"^\[(\d+):(\d+)\.(\d+)\](.*)$")


def parse_lrc(text):
    rows = []
    for raw in text.splitlines():
        m = LRC_LINE.match(raw.strip())
        if not m:
            continue
        minutes, seconds, centis, body = m.groups()
        ms = int(minutes) * 60000 + int(seconds) * 1000 + int(centis) * 10
        body = body.strip()
        if not body:
            continue
        if " | " in body:
            en, zh = body.split(" | ", 1)
        else:
            en, zh = body, ""
        rows.append(dict(at=ms, en=en.strip(), zh=zh.strip()))
    return rows


def leading_number(title):
    m = re.match(r"^0*(\d+)", title.strip())
    return int(m.group(1)) if m else None


def build_book(book):
    base = f"https://nce.mleo.site/{book['key']}"
    meta = json.loads(cached(f"book-{book['key']}.json", f"{base}/book.json").decode("utf-8"))
    words_map = parse_words_page(book)

    units = []
    for unit in meta.get("units", []):
        filename = unit.get("filename") or ""
        title = unit.get("title") or filename
        num = leading_number(title)
        lrc_url = f"{base}/{urllib.parse.quote(filename + '.lrc')}"
        try:
            lrc_text = cached(f"lrc-{book['key']}-{filename}.lrc", lrc_url).decode("utf-8", "replace")
        except Exception as e:  # noqa: BLE001
            print(f"  ! lrc fail {book['key']} {filename}: {e}")
            continue
        rows = parse_lrc(lrc_text)

        # 去掉 "Lesson 1 | 第1课" 这样的标题行
        rows = [r for r in rows if not (r["en"].lower().startswith("lesson ") and "第" in r["zh"])]
        if not rows:
            continue

        # 用"听录音并回答问题"作为场景导入
        scene = ""
        for i, r in enumerate(rows):
            if r["en"].lower().startswith("listen to the tape"):
                question = rows[i + 1] if i + 1 < len(rows) else None
                scene = (r["zh"] + (question["zh"] if question else "")).strip()
                break

        word_lesson = words_map.get(num) if num is not None else None
        if word_lesson:
            en_title = re.sub(r"^Lesson\s+[\d&]+\s*", "", word_lesson["titleEn"]).strip()
            zh_title = word_lesson["titleZh"]
            vocab = word_lesson["words"]
        else:
            en_title = re.sub(r"^[\d&]+\.", "", title).strip()
            zh_title = ""
            vocab = []

        audio_url = f"{base}/{urllib.parse.quote(filename + '.mp3')}"

        # 取句子做练习素材：去掉指令句，挑选 4 个较完整的句子
        sentences = []
        for r in rows:
            if r["en"].lower().startswith("listen to the tape"):
                continue
            words = re.findall(r"[A-Za-z']+", r["en"])
            if len(words) >= 4:
                sentences.append(dict(en=r["en"], zh=r["zh"], tip=""))
            if len(sentences) >= 6:
                break

        units.append(
            dict(
                number=num if num is not None else 0,
                title=en_title or title,
                titleZh=zh_title,
                scene=scene,
                lines=rows,
                vocab=vocab,
                sentences=sentences,
                audioUrl=audio_url,
                filename=filename,
            )
        )
    return units


def main():
    result = dict(version=2, books=[])
    for book in BOOKS:
        print(f"[{book['id']}] 抓取中…")
        try:
            units = build_book(book)
        except Exception as e:  # noqa: BLE001
            print(f"  !! {book['id']} 失败: {e}")
            units = []
        print(f"  -> {len(units)} 课")

        # 按 12 课一组做导航分组
        groups = []
        for i in range(0, len(units), 12):
            chunk = units[i:i + 12]
            first = chunk[0]["number"] or (i + 1)
            last = chunk[-1]["number"] or (i + len(chunk))
            groups.append(dict(
                id=f"{book['id']}-u{i // 12 + 1}",
                title=f"第 {first}–{last} 课",
                lessons=[dict(
                    id=f"{book['id']}-{u['filename'].split('.')[0].replace('&', '-')}",
                    bookId=book["id"],
                    number=u["number"],
                    title=u["title"],
                    titleZh=u["titleZh"],
                    scene=u["scene"],
                    grammar="",
                    dialogue=[dict(speaker="", en=r["en"], zh=r["zh"], at=r["at"]) for r in u["lines"]],
                    vocab=u["vocab"],
                    sentences=u["sentences"],
                    audioUrl=u["audioUrl"],
                ) for u in chunk],
            ))

        result["books"].append(dict(
            id=book["id"], title=book["title"], subtitle=book["subtitle"],
            level=book["level"], description=book["description"], accent=book["accent"],
            units=groups,
        ))

    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w", encoding="utf-8") as f:
        json.dump(result, f, ensure_ascii=False, separators=(",", ":"))

    size = os.path.getsize(OUT) / 1024 / 1024
    lessons = sum(len(u["lessons"]) for b in result["books"] for u in b["units"])
    words = sum(len(l["vocab"]) for b in result["books"] for u in b["units"] for l in u["lessons"])
    print(f"\n完成：{lessons} 课 / {words} 词 / {size:.2f} MB -> {OUT}")


if __name__ == "__main__":
    main()
