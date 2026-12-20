#!/usr/bin/env python3
"""Fit any Notion widget (step-throughs, simulators) to the tracker.

  python3 tools/theme_widget.py SRC.html OUT.html

Works on the three shapes the Notion widgets come in:
- light palette under @media (prefers-color-scheme:light)
- light palette under body.light plus their own ☀️ toggle (the toggle and title bar are hidden)
- any of the above with code drawn line by line
What it does: the light palette answers to data-theme="light" (set by the tracker page), neutrals
and fonts take the site's look, code lines get Java highlighting, left accent bars go, and the
program chips become one scrolling row.
"""
import re, sys

src, dest = sys.argv[1:3]
h = open(src).read()

def put(tag, text):
    """Insert literal text before the first tag (no regex escapes in text)."""
    global h
    assert tag in h, f"no {tag} in {src}"
    h = h.replace(tag, text + tag, 1)

def sub(pat, rep, flags=0, need=False):
    global h
    h, n = re.subn(pat, rep, h, flags=flags)
    assert n or not need, f"no match for {pat[:60]!r}"
    return n

# light palette -> follows the page
sub(r"@media \(prefers-color-scheme:\s*light\)\s*\{\s*:root\s*\{(.*?)\}\s*\}", r":root[data-theme=light]{\1}", re.S)
own_toggle = sub(r"body\.light\s*\{", ":root[data-theme=light]{")
assert ":root[data-theme=light]" in h, "no light palette found in " + src

# code lines: Java highlighting instead of plain escaped text
code_hooks = (sub(r"\+E\(c\)\+'</div>'", "+hl(c)+'</div>'") + sub(r"\+esc\(c\)\+'</div>'", "+hl(c)+'</div>'")
              + sub(r"d\.textContent=ln;", "d.innerHTML=hl(ln);"))

SITE = """
/* ---- tracker look ---- */
:root{--bg:#1b1c1f;--s1:#151618;--s2:#1b1c1f;--s3:#212226;--t1:#ececee;--t2:#b5b6bc;--tm:#8b8c94;--b:#2a2b30;--bs:#3a3b41;
  --btn:#ececee;--btnt:#0f1011;--term:#121315;--sel:#5b9bea;
  --kw:#a98be8;--ty:#8ab8f0;--st:#58b56a;--nu:#f0b437;--co:#8b8c94;--fn:#f06a69;
  --serif:'Fraunces','Iowan Old Style',Georgia,serif;--sans:"IBM Plex Sans",-apple-system,"Segoe UI",Helvetica,Arial,sans-serif}
:root[data-theme=light]{--bg:#ffffff;--s1:#fbfcf8;--s2:#ffffff;--s3:#f6f8f1;--t1:#161a16;--t2:#4b524b;--tm:#7c837a;--b:#e0e4d9;--bs:#c8cdc1;
  --btn:#161a16;--btnt:#ffffff;--term:#121315;--sel:#2a78d6;
  --kw:#7b4fc4;--ty:#1c5cab;--st:#2f7d3d;--nu:#a26a00;--co:#7c837a;--fn:#b8302f}
html,body{overflow:hidden}
body{font-family:var(--sans)!important;background:var(--bg);padding:16px 20px 18px}
button,.pick,.chip,.tab{font-family:var(--sans)}
h1,.title,.ttl{font-family:var(--serif);font-weight:500;letter-spacing:0}
.title,.ttl{font-size:21px}
h1{font-size:20px}
.stepq,.sq{font-family:var(--serif);font-weight:500;font-size:16.5px}
#tg,.top{display:none!important}
.tk-k{color:var(--kw);font-weight:500}.tk-t{color:var(--ty)}.tk-s{color:var(--st)}.tk-n{color:var(--nu)}.tk-c{color:var(--co);font-style:italic}.tk-f{color:var(--fn)}
.code .ln,.code>div{color:var(--t1)}
.ln,.ln.on,.ln.err,.code>div,.code>div.cur{border-left:0!important;padding-left:9px}
.step,.step.x{border-left:0!important;border:1px solid var(--b);border-radius:10px}
.row,.row.chg{border-left:0!important}
.simple{border-left:0!important;border:1px solid var(--b);border-radius:8px}
.code,.term,.panel,.var,.m,.mem,.table{border-radius:10px}
.term{border:1px solid #26272b}
button{border-radius:6px}
/* program chips: one row that scrolls sideways, no scrollbar */
.chips,.tabs,.sc,.modes,.ops{flex-wrap:nowrap!important;overflow-x:auto;overflow-y:hidden;scrollbar-width:none;-ms-overflow-style:none;
  padding:1px 36px 3px 1px;-webkit-mask-image:linear-gradient(90deg,#000 calc(100% - 40px),transparent);mask-image:linear-gradient(90deg,#000 calc(100% - 40px),transparent)}
.chips::-webkit-scrollbar,.tabs::-webkit-scrollbar,.sc::-webkit-scrollbar,.modes::-webkit-scrollbar,.ops::-webkit-scrollbar{display:none;width:0;height:0}
.chips>*,.tabs>*,.sc>*,.modes>*,.ops>*{flex:none;white-space:nowrap}
"""
put("</style>", SITE)
put("</head>", '<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Fraunces:opsz,wght@9..144,500&family=IBM+Plex+Sans:wght@400;500;600&display=swap">')

HL = r"""<script>
const KW=new Set('abstract assert boolean break byte case catch char class continue default do double else enum extends final finally float for if implements import instanceof int interface long native new package private protected public return short static super switch synchronized this throw throws transient try void volatile while var record sealed yield true false null'.split(' '));
const hx=s=>String(s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');
function hl(line){
  const re=/(\/\/.*$)|("(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*')|(\b\d[\d_]*(?:\.\d+)?[lLfFdD]?\b)|([A-Za-z_]\w*)/g;let out='',at=0,m;
  while((m=re.exec(line))){out+=hx(line.slice(at,m.index));const t=hx(m[0]);
    if(m[1])out+='<span class="tk-c">'+t+'</span>';else if(m[2])out+='<span class="tk-s">'+t+'</span>';else if(m[3])out+='<span class="tk-n">'+t+'</span>';
    else if(KW.has(m[4]))out+='<span class="tk-k">'+t+'</span>';else if(/^[A-Z]/.test(m[4]))out+='<span class="tk-t">'+t+'</span>';
    else if(line[re.lastIndex]==='(')out+='<span class="tk-f">'+t+'</span>';else out+=t;at=re.lastIndex;}
  return out+hx(line.slice(at));
}
</script>"""
put("</head>", HL)

# after each redraw: keep the chip row where the reader left it, bring the chosen chip into view;
# redraw when the page switches theme (some widgets read colours while drawing)
AFTER = r"""<script>
(()=>{const name=typeof render==='function'?'render':typeof draw==='function'?'draw':null;if(!name)return;
const rows=()=>[...document.querySelectorAll('.chips,.tabs,.sc,.modes,.ops')];
const orig=window[name];
window[name]=function(){const keep=rows().map(r=>r.scrollLeft);const out=orig.apply(this,arguments);
  rows().forEach((r,n)=>{r.scrollLeft=keep[n]||0;const b=r.querySelector('.cur,.on');
    if(b&&(b.offsetLeft<r.scrollLeft||b.offsetLeft+b.offsetWidth>r.scrollLeft+r.clientWidth-30))r.scrollLeft=b.offsetLeft-r.clientWidth/2+b.offsetWidth/2;});
  return out;};
new MutationObserver(()=>requestAnimationFrame(()=>{try{window[name]()}catch(e){}})).observe(document.documentElement,{attributes:true,attributeFilter:['data-theme']});})();
</script>"""
put("</body>", AFTER)

open(dest, "w").write(h)
print(f"wrote {dest} (code hooks: {code_hooks}, own toggle: {bool(own_toggle)})")
