#!/usr/bin/env python3
"""Turn a Notion page export (Notion-flavoured Markdown) into a notes fragment for the tracker.

  python3 tools/notion_notes.py PAGE.md SVG_DIR OUT.html

Notion only has coloured boxes and headings; here each kind of block gets its own design:
- callouts by role: TL;DR lead, Gotchas, Interview answer, warnings, tips
- "### Deep dive" runs become a separate SDE-2 panel
- code gets highlighting, line numbers and a copy button; program output looks like a terminal
- every <image> naming an SVG in SVG_DIR is inlined and re-coloured with --dg-* tokens
  (style.css), so diagrams use the site's palette in light and dark
- an <embed> becomes an iframe to notes/<name> (build it with tools/theme_embed.py)
"""
import html, os, re, sys

# ---------- inline text ----------

TAGS = re.compile(r'</?(?:b|i|u|s|em|strong|code|br)\s*/?>')

def inline(s):
    """Escape the text but keep Notion's inline tags; arrows and dots get their own style outside code."""
    out, at, in_code = [], 0, False
    def text(t):
        t = esc(t)
        if not in_code:
            t = t.replace("→", '<span class="ar">→</span>').replace(" · ", ' <span class="sep">·</span> ')
        return t
    for m in TAGS.finditer(s):
        out.append(text(s[at:m.start()]))
        tag = m.group(0).replace("<strong>", "<b>").replace("</strong>", "</b>")
        if tag == "<code>": in_code = True
        if tag == "</code>": in_code = False
        out.append(tag)
        at = m.end()
    out.append(text(s[at:]))
    t = "".join(out).replace("</b><b>", "")
    return re.sub(r"\\([\[\]()*_`#|\\~$])", r"\1", t)

def esc(s):
    # entities Notion already wrote (&lt; &amp;) stay as they are
    return s.replace("<", "&lt;").replace(">", "&gt;")

def plain(s):
    return re.sub(r"<[^>]+>", "", s)

def slug(text):
    m = re.match(r"\s*([\d.]+)\s*·", text)
    if m: return "n-" + m.group(1).replace(".", "-")
    return "n-" + re.sub(r"[^a-z0-9]+", "-", plain(text).lower()).strip("-")

EMOJI = re.compile(r"^[\W_]+\s*", re.U)

def strip_emoji(s):
    """Drop a leading emoji (Notion uses them as icons; the site uses type and colour)."""
    t = EMOJI.sub("", s)
    return t if t else s

# ---------- code ----------

JAVA_KW = set("""abstract assert boolean break byte case catch char class const continue default do double else enum
extends final finally float for goto if implements import instanceof int interface long native new package private
protected public return short static strictfp super switch synchronized this throw throws transient try void volatile
while var record sealed permits yield true false null""".split())

def highlight(code, lang):
    if lang in ("output", "text", "plain"): return raw(code)
    comment = r"#[^\n]*" if lang in ("bash", "shell", "sh") else r"//[^\n]*|/\*.*?\*/"
    tok = re.compile(rf"(?P<c>{comment})|(?P<s>\"(?:\\.|[^\"\\\n])*\"|'(?:\\.|[^'\\\n])*')|(?P<n>\b\d[\d_]*(?:\.\d+)?[lLfFdD]?\b)|(?P<w>[A-Za-z_]\w*)", re.S)
    out, at = [], 0
    for m in tok.finditer(code):
        out.append(raw(code[at:m.start()]))
        t = raw(m.group(0))
        if m.group("c"): out.append(f'<span class="tk-c">{t}</span>')
        elif m.group("s"): out.append(f'<span class="tk-s">{t}</span>')
        elif m.group("n"): out.append(f'<span class="tk-n">{t}</span>')
        elif lang == "java" and m.group("w") in JAVA_KW: out.append(f'<span class="tk-k">{t}</span>')
        elif lang == "java" and m.group("w")[0].isupper(): out.append(f'<span class="tk-t">{t}</span>')
        elif lang == "java" and code[m.end():m.end() + 1] == "(": out.append(f'<span class="tk-f">{t}</span>')
        else: out.append(t)
        at = m.end()
    out.append(raw(code[at:]))
    return "".join(out)

def raw(s):  # code is literal text: escape everything
    return html.escape(s, quote=False)

def code_block(code, lang):
    if lang == "javascript": lang = "output"  # the Notion notes keep program output in JS blocks
    label = {"output": "Output", "bash": "Terminal", "java": "Java"}.get(lang, lang.capitalize())
    body = highlight(code, lang)
    if lang == "bash":  # the command at the start of each line
        body = re.sub(r"(?m)^(\s*)([A-Za-z][\w.-]*)", r'\1<span class="tk-k">\2</span>', body)
    if "/*" not in code:  # one span per line → CSS line numbers (multi-line comments would split a span)
        body = "".join(f'<span class="ln">{l}</span>' for l in body.split("\n"))
    copy = '<button class="copy" type="button" aria-label="Copy code">Copy</button>' if lang != "output" else ""
    return f'<figure class="code code-{lang}"><figcaption><span>{label}</span>{copy}</figcaption><pre><code>{body}</code></pre></figure>'

# ---------- diagrams ----------

def diagram(name, svg_dir):
    path = os.path.join(svg_dir, name)
    if not os.path.exists(path): return None
    svg = open(path).read().strip()
    uid = "dg-" + re.sub(r"\W", "", name.replace(".svg", "").replace("d-", "", 1))
    # scope the diagram's own stylesheet to this diagram
    def scope(m):
        rules = re.findall(r"([^{}]+)\{([^{}]*)\}", m.group(1))
        body = "".join(f"{', '.join('#' + uid + ' ' + sel.strip() for sel in sels.split(','))}{{{decl}}}" for sels, decl in rules)
        return f"<style>{body}</style>"
    svg = re.sub(r"<style>(.*?)</style>", scope, svg, flags=re.S)
    svg = re.sub(r'font-family:[^;}]+', "font-family:var(--font)", svg)
    # ids (markers) are global once inlined: make them unique
    svg = re.sub(r'id="([^"]+)"', lambda m: f'id="{uid}-{m.group(1)}"', svg)
    svg = re.sub(r"url\(#([^)]+)\)", lambda m: f"url(#{uid}-{m.group(1)})", svg)
    # colours: presentation attributes -> inline style, then every hex -> theme token
    def attrs(m):
        tag = m.group(0)
        props = re.findall(r'\s(fill|stroke)="(#[0-9A-Fa-f]{6})"', tag)
        if not props: return tag
        tag = re.sub(r'\s(fill|stroke)="#[0-9A-Fa-f]{6}"', "", tag)
        style = ";".join(f"{p}:{v}" for p, v in props)
        return re.sub(r"(/?>)$", f' style="{style}"\\1', tag, count=1)
    svg = re.sub(r"<(?:rect|path|line|circle|text|g|polygon|polyline|ellipse)\b[^>]*>", attrs, svg)
    svg = re.sub(r"#([0-9A-Fa-f]{6})\b", lambda m: f"var(--dg-{m.group(1).lower()})", svg)
    svg = re.sub(r'<svg ([^>]*?)width="(\d+)" height="(\d+)"', rf'<svg id="{uid}" class="dg" role="img" \1', svg, count=1)
    return svg

# ---------- callouts ----------

KINDS = [  # (icon, lead label in the text, kind, label shown)
    ("💡", r"TL;DR", "tldr", "TL;DR"),
    ("🎤", r"Interview answer", "say", "Say it in the interview"),
    ("⚠️", r"Gotchas?", "gotcha", "Gotchas"),
    ("🚨", None, "warn", "Watch out"),
    ("🎯", None, "warn", "Before the interview"),
    ("✏️", None, "tip", "Tip"),
    ("❌", r"Mistakes I made", "mistake", "Mistakes I made"),
    ("🧭", None, "rules", ""),
]
# reading guides and progress notes from Notion: not part of the notes
SKIP = [("✅", None), ("🪜", None), ("🧪", "How to use")]

def callout(icon, color, lines, svg_dir):
    kind, label = "note", ""
    for ic, lead, k, lab in KINDS:
        if icon == ic:
            kind, label = k, lab
            if lead:  # the label is now part of the design, so drop it from the text
                first = next((n for n, l in enumerate(lines) if l.strip()), None)
                if first is not None:
                    rest = re.sub(rf"^\s*<b>{lead}</b>\s*(\([^)]*\)\s*)?(→\s*)?", "", lines[first])
                    lines = lines[:first] + ([rest] if rest.strip() else []) + lines[first + 1:]
            break
    if kind == "rules":  # its first bold line is the title
        first = next((n for n, l in enumerate(lines) if l.strip()), None)
        m = re.fullmatch(r"\s*<b>(.*?)</b>\s*", lines[first]) if first is not None else None
        if m: label, lines = plain(m.group(1)), lines[first + 1:]
        body = convert([re.sub(r"</?i>", "", l) for l in lines], svg_dir)  # Notion's all-italic emphasis reads badly here
        body = body.replace('<ol class="steps">', '<ol class="rules-list">')
        body = body.replace("<li>", "<li><span>").replace("</li>", "</span></li>")  # one text block per row
        return (f'<div class="card note-rules"><div class="note-head">'
                f'<h2>{inline(label[0].upper() + label[1:]) if label else "Rules"}</h2><span class="rules-k">Cheat sheet</span></div>'
                f'<div class="rules-body">{body}</div></div>')
    body = convert(lines, svg_dir)
    if kind == "tldr" and body.startswith("<p>") and body.endswith("</p>") and body.count("<p>") == 1:
        # one line of "a · b · c" → one row per point
        parts = body[3:-4].split(' <span class="sep">·</span> ')
        if len(parts) > 1:
            rows = "".join(f"<li><span>{x}</span></li>" for x in parts)
            return f'<aside class="co co-tldr co-points"><p class="co-label">{label}</p><ul class="points">{rows}</ul></aside>'
    if kind == "tldr" and '<div class="tbl">' in body:  # a TL;DR that is a table: the table fills the box
        return f'<aside class="co co-tldr co-points co-table"><p class="co-label">{label}</p><div class="co-body">{body}</div></aside>'
    if kind == "say":
        return f'<aside class="co co-say"><p class="say-label">{label}</p><div class="co-body">{body}</div></aside>'
    tag = f'<p class="co-label">{label}</p>' if label else ""
    return f'<aside class="co co-{kind} cl-{color}">{tag}<div class="co-body">{body}</div></aside>'

# ---------- blocks ----------

CALLOUT = re.compile(r'<callout(?: icon="([^"]*)")?(?: color="([^"]*)")?>')
IMAGE = re.compile(r'<image source="[^"]*?name=([^"&]+)"[^>]*>')
EMBED = re.compile(r'<embed source="[^"]*?name=([^"&]+)"[^>]*>')

def html_lists(lines):
    """<ul><li>…</li></ul> blocks (Notion writes them inside callouts) → '- …' lines."""
    out, item, in_li = [], [], False
    for l in lines:
        s = l.strip()
        if s in ("<ul>", "</ul>"): continue
        if s == "<li>": in_li, item = True, []; continue
        if s == "</li>": out.append("- " + " ".join(x for x in item if x)); in_li = False; continue
        if in_li: item.append(s)
        else: out.append(l)
    return out

def convert(lines, svg_dir):
    lines = html_lists(lines)
    out, i, para = [], 0, []
    def flush():
        if para: out.append("<p>" + " ".join(inline(p) for p in para) + "</p>")
        para.clear()
    while i < len(lines):
        line = lines[i]
        s = line.strip()
        if s.startswith("```"):
            flush()
            j = i + 1
            while not lines[j].strip().startswith("```"): j += 1
            out.append(code_block("\n".join(lines[i + 1:j]), s[3:].strip() or "text"))
            i = j + 1; continue
        if (m := CALLOUT.match(s)):
            flush()
            j, depth = i + 1, 1
            while True:
                depth += lines[j].count("<callout") - lines[j].count("</callout>")
                if depth == 0: break
                j += 1
            icon, text = m.group(1) or "", " ".join(lines[i + 1:j])
            if any(icon == ic and (lead is None or lead in text) for ic, lead in SKIP):
                i = j + 1; continue
            out.append(callout(icon, (m.group(2) or "gray_bg").replace("_bg", ""), lines[i + 1:j], svg_dir))
            i = j + 1; continue
        if s.startswith("<table") and not s.startswith("<table-of-contents"):
            flush()
            j = i
            while lines[j].strip() != "</table>": j += 1
            block = "\n".join(lines[i:j])
            head = 'header-row="true"' in s
            rows = []
            for row in re.findall(r"<tr>(.*?)</tr>", block, re.S):
                rows.append([" ".join(c.split()) for c in re.findall(r"<td>(.*?)</td>", row, re.S)])
            out.append(table(rows, head))
            i = j + 1; continue
        if s.startswith("|"):
            flush()
            j = i
            while j < len(lines) and lines[j].strip().startswith("|"): j += 1
            out.append(table([split_row(l) for l in lines[i:j] if not re.match(r"^\|\s*-", l.strip())], True))
            i = j; continue
        if (m := IMAGE.match(s)):
            flush()
            j = i
            while "</image>" not in lines[j]: j += 1
            cap = " ".join(l.strip() for l in lines[i + 1:j]).strip()
            svg = diagram(m.group(1), svg_dir)
            if svg:
                head = f'<figcaption><span class="fig-k">Diagram</span><span class="fig-t">{inline(cap)}</span></figcaption>' if cap else ""
                out.append(f'<figure class="diagram">{head}<div class="dg-frame">{svg}</div></figure>')
            i = j + 1; continue
        if (m := EMBED.match(s)):
            flush()
            j = i
            while "</embed>" not in lines[j]: j += 1
            cap = " ".join(l.strip() for l in lines[i + 1:j]).strip()
            out.append(f'<figure class="embed">'
                       f'<iframe src="notes/{m.group(1)}" title="{esc(plain(cap))}" loading="lazy"></iframe></figure>')
            i = j + 1; continue
        if s == "<columns>": flush(); out.append('<div class="cols">'); i += 1; continue
        if s == "</columns>": flush(); out.append("</div>"); i += 1; continue
        if s == "<column>":
            flush()
            nxt = next((l.strip() for l in lines[i + 1:] if l.strip()), "")
            tone = " good" if "✅" in nxt else " bad" if "❌" in nxt else ""
            out.append(f'<div class="col{tone}">'); i += 1; continue
        if s == "</column>": flush(); out.append("</div>"); i += 1; continue
        if re.match(r"^-\s", s) and not line.startswith(" "):
            flush()
            j = i
            while j < len(lines) and (re.match(r"^-\s", lines[j]) or re.match(r"^\s+-\s", lines[j])): j += 1
            out.append(bullets(lines[i:j]))
            i = j; continue
        if re.match(r"^\d+\.\s", s) and not line.startswith(" "):
            flush()
            j, items = i, []
            while j < len(lines) and (re.match(r"^\d+\.\s", lines[j]) or re.match(r"^\s+-\s", lines[j]) or (lines[j].strip() == "" and j + 1 < len(lines) and re.match(r"^\d+\.\s", lines[j + 1]))):
                if re.match(r"^\d+\.\s", lines[j]): items.append([re.sub(r"^\d+\.\s+", "", lines[j].strip())])
                elif lines[j].strip(): items[-1].append(lines[j])
                j += 1
            lis = "".join(f"<li>{inline(it[0])}{bullets([l[2:] if l.startswith('  ') else l for l in it[1:]]) if len(it) > 1 else ''}</li>" for it in items)
            out.append(f'<ol class="steps">{lis}</ol>')
            i = j; continue
        if s.startswith("### "): flush(); out.append(f'<h3 class="sub">{inline(strip_emoji(s[4:]))}</h3>'); i += 1; continue
        if s in ("---", "----") or s.startswith("<table-of-contents") or s == "": flush(); i += 1; continue
        para.append(s); i += 1
    flush()
    return "\n".join(out)

def table(rows, head):
    if not rows: return ""
    cell = lambda tag, c: f"<{tag}>{inline(c)}</{tag}>"
    if head:
        th = "".join(cell("th", c) for c in rows[0])
        body = rows[1:]
    else:
        th, body = "", rows
    tb = "".join("<tr>" + "".join(cell("td", c) for c in r) + "</tr>" for r in body)
    return f'<div class="tbl"><table>{f"<thead><tr>{th}</tr></thead>" if th else ""}<tbody>{tb}</tbody></table></div>'

def split_row(l):
    l = l.strip()[1:-1] if l.strip().endswith("|") else l.strip()[1:]
    return [c.strip() for c in re.split(r"(?<!\\)\|", l)]

def bullets(block):
    html_, stack = [], []
    for l in block:
        depth = (len(l) - len(l.lstrip())) // 2
        text = inline(l.strip()[2:])
        while len(stack) > depth + 1: html_.append("</li></ul>"); stack.pop()
        if len(stack) < depth + 1: html_.append("<ul>"); stack.append(depth)
        else: html_.append("</li>")
        html_.append(f"<li>{text}")
    while stack: html_.append("</li></ul>"); stack.pop()
    return "".join(html_).replace("<ul></li>", "<ul>")

# ---------- sections ----------

def section_body(ls, svg_dir):
    """Wrap each '### Deep dive' run in its own panel; the interview answer that ends it stays outside."""
    out, cur = [], []
    def chunks():
        n = 0
        while n < len(ls):
            if ls[n].startswith("### ") and "Deep dive" in ls[n]:
                j = n + 1
                while j < len(ls) and not ls[j].startswith("### "): j += 1
                yield ("deep", ls[n], ls[n + 1:j]); n = j
            else:
                j = n + 1
                while j < len(ls) and not (ls[j].startswith("### ") and "Deep dive" in ls[j]): j += 1
                yield ("plain", None, ls[n:j]); n = j
    for kind, head, body in chunks():
        if kind == "plain":
            out.append(convert(body, svg_dir)); continue
        cut = next((k for k, l in enumerate(body) if l.strip().startswith('<callout icon="🎤"')), len(body))
        sub = re.sub(r"^.*Deep dive\s*·?\s*", "", head[4:]).strip() or "SDE-2"
        out.append(f'<div class="deep"><div class="deep-head"><span class="deep-k">Deep dive</span><span class="deep-t">{inline(sub)}</span>'
                   f'<span class="deep-n">what interviewers push on</span></div><div class="deep-body">{convert(body[:cut], svg_dir)}</div></div>')
        out.append(convert(body[cut:], svg_dir))
    return "\n".join(out)

def page(md, svg_dir):
    body = re.search(r"<content>\n(.*)\n</content>", md, re.S).group(1)
    parts, cur, title = [], [], None
    for l in body.split("\n"):
        if l.startswith("## "):
            parts.append((title, cur)); title, cur = l[3:].strip(), []
        else: cur.append(l)
    parts.append((title, cur))
    out = []
    intro = convert(parts[0][1], svg_dir)
    if intro.strip(): out.append(f'<div class="note-intro">{intro}</div>')
    shown = 0  # Notion numbers topics 0, 1, 1.5, 2 …; the site counts 1, 2, 3 … like the contents list
    for t, ls in parts[1:]:
        if re.search(r"\btraps?\b", t, re.I) and not re.match(r"\s*[\d.]+\s*·", t): continue
        sid = slug(t)
        m = re.match(r"\s*([\d.]+)\s*·\s*(.*)", t)
        num, name = (m.group(1), m.group(2)) if m else ("", strip_emoji(t))
        if num: shown += 1; num = str(shown)
        badge = f'<span class="note-no">{int(num):02d}</span>' if num else ""
        inner = section_body(ls, svg_dir)
        out.append(f'<section id="{sid}" class="note card" data-title="{esc(plain(name))}">'
                   f'<div class="note-head">{badge}<h2>{inline(name)}</h2></div>'
                   f'<div class="note-body">{inner}</div></section>')
    return "\n".join(out) + "\n"

if __name__ == "__main__":
    md, svg_dir, dest = sys.argv[1:4]
    open(dest, "w").write(page(open(md).read(), svg_dir))
    print("wrote", dest)
