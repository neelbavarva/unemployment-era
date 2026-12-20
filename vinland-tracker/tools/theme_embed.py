#!/usr/bin/env python3
"""Fit the Notion code → memory stepper to the tracker.

  python3 tools/theme_embed.py SRC.html OUT.html [EXTRAS.js]

- its light palette answers to data-theme="light" (set by the tracker page) instead of the
  system setting, so it follows the site's theme toggle
- surfaces, lines, text, accents and fonts take the site's look; code lines get Java highlighting
- EXTRAS.js (optional) holds more programs in the same format; they're added to the picker
"""
import re, sys

src, dest = sys.argv[1:3]
extras = sys.argv[3] if len(sys.argv) > 3 else None
h = open(src).read()

def once(old, new):
    global h
    assert h.count(old) == 1, f"expected one match for {old[:60]!r}"
    h = h.replace(old, new)

# @media (prefers-color-scheme:light){:root{...}}  ->  :root[data-theme=light]{...}
h, n = re.subn(r"@media \(prefers-color-scheme:light\)\{:root\{(.*?)\}\}", r":root[data-theme=light]{\1}", h, count=1, flags=re.S)
assert n == 1

SITE = """
/* ---- tracker look ---- */
:root{--bg:#1b1c1f;--s1:#151618;--s2:#1b1c1f;--s3:#212226;--t1:#ececee;--t2:#b5b6bc;--tm:#8b8c94;--b:#2a2b30;--bs:#3a3b41;
  --btn:#ececee;--btnt:#0f1011;--hl:rgba(91,155,234,.13);--hlb:#5b9bea;--acc:#8ab8f0;--accbg:rgba(91,155,234,.16);
  --chg:rgba(240,180,55,.12);--chgb:#f0b437;--term:#121315;--termt:#d6e9c0;
  --kw:#a98be8;--ty:#8ab8f0;--st:#58b56a;--nu:#f0b437;--co:#8b8c94;--fn:#f06a69;
  --serif:'Fraunces','Iowan Old Style',Georgia,serif}
:root[data-theme=light]{--bg:#ffffff;--s1:#fbfcf8;--s2:#ffffff;--s3:#f6f8f1;--t1:#161a16;--t2:#4b524b;--tm:#7c837a;--b:#e0e4d9;--bs:#c8cdc1;
  --btn:#161a16;--btnt:#ffffff;--hl:rgba(42,120,214,.09);--hlb:#2a78d6;--acc:#1c5cab;--accbg:rgba(42,120,214,.1);
  --chg:rgba(201,138,0,.1);--chgb:#c98a00;--term:#121315;--termt:#d6e9c0;
  --kw:#7b4fc4;--ty:#1c5cab;--st:#2f7d3d;--nu:#a26a00;--co:#7c837a;--fn:#b8302f}
html,body{overflow:hidden}
body{font-family:"IBM Plex Sans",-apple-system,"Segoe UI",Helvetica,Arial,sans-serif!important;background:var(--bg)}
.title{font-family:var(--serif);font-weight:500;font-size:22px}
.stepq{font-family:var(--serif);font-weight:500;font-size:17px}
.pick{transition:border-color .15s,background .15s}
.pick.cur{box-shadow:0 1px 2px rgba(0,0,0,.15)}
.card{border-radius:10px}
.code .ln{color:var(--t1)}
.code .ln.on{box-shadow:inset 0 0 0 1px color-mix(in srgb,var(--hlb) 30%,transparent)}
.tk-k{color:var(--kw);font-weight:500}.tk-t{color:var(--ty)}.tk-s{color:var(--st)}.tk-n{color:var(--nu)}.tk-c{color:var(--co);font-style:italic}.tk-f{color:var(--fn)}
.term{border:1px solid #26272b;border-radius:10px}
.term .pr{color:#8b8c94}
.step{border-radius:10px;background:color-mix(in srgb,var(--hlb) 6%,var(--s3))}
.btn{border-radius:6px;transition:background .15s,border-color .15s}
.btn:not(.pri):not(:disabled):hover{border-color:var(--t2)}
.seg{height:6px}
.col{border-radius:10px;border-style:solid;border-color:var(--b);background:var(--s1)}
.box{border-radius:8px;border-color:var(--b)}
.bt{background:var(--s3)}
.legend{border-top-color:var(--b)}
.picker{display:flex;flex-direction:column;align-items:stretch;gap:0;margin:0 0 14px;border:1px solid var(--b);border-radius:10px;background:var(--s1);overflow:hidden}
.picker>.lv{display:flex;align-items:center;min-width:0;height:50px}
.picker>.lv+.lv{border-top:1px solid var(--b)}
.picker .lvl{flex:none;width:104px;padding:0 0 0 16px;font-size:10.5px;letter-spacing:.08em}
.picker .lvl i{width:7px;height:7px;margin-right:7px}
.picker .chips{flex:1;min-width:0;display:flex;flex-wrap:nowrap;gap:6px;overflow-x:auto;overflow-y:hidden;padding:0 32px 0 0;margin-right:6px;position:relative;
  scrollbar-width:none;-ms-overflow-style:none;scroll-behavior:smooth;
  -webkit-mask-image:linear-gradient(90deg,#000 calc(100% - 36px),transparent);mask-image:linear-gradient(90deg,#000 calc(100% - 36px),transparent)}
.picker .chips::-webkit-scrollbar{display:none;width:0;height:0}
.picker .pick{flex:none;font-size:12px;padding:4px 11px;white-space:nowrap}
.ln,.ln.on{border-left:0!important;padding-left:9px}
.row,.row.chg{border-left:0!important}
.step{border-left:0!important;border:1px solid var(--b)}
"""
once("</style></head>", SITE + "</style></head>")
once("<head>", '<head><link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Fraunces:opsz,wght@9..144,500&family=IBM+Plex+Sans:wght@400;500;600&display=swap">')

# Java highlighting for the code panel
HL = r"""
const KW=new Set('abstract assert boolean break byte case catch char class continue default do double else enum extends final finally float for if implements import instanceof int interface long native new package private protected public return short static super switch synchronized this throw throws transient try void volatile while var record sealed yield true false null'.split(' '));
function hl(line){
  const re=/(\/\/.*$)|("(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*')|(\b\d[\d_]*(?:\.\d+)?[lLfFdD]?\b)|([A-Za-z_]\w*)/g;let out='',at=0,m;
  while((m=re.exec(line))){out+=esc(line.slice(at,m.index));const t=esc(m[0]);
    if(m[1])out+='<span class="tk-c">'+t+'</span>';else if(m[2])out+='<span class="tk-s">'+t+'</span>';else if(m[3])out+='<span class="tk-n">'+t+'</span>';
    else if(KW.has(m[4]))out+='<span class="tk-k">'+t+'</span>';else if(/^[A-Z]/.test(m[4]))out+='<span class="tk-t">'+t+'</span>';
    else if(line[re.lastIndex]==='(')out+='<span class="tk-f">'+t+'</span>';else out+=t;at=re.lastIndex;}
  return out+esc(line.slice(at));
}
"""
once("function setRow(", HL + "function setRow(")
once("+(k+1)+'</span>'+esc(c)+'</div>'", "+(k+1)+'</span>'+hl(c)+'</div>'")

# more programs
if extras:
    once("\n];\n\nconst LV=", ",\n" + open(extras).read().rstrip().rstrip(",") + "\n];\n\nconst LV=")

# redraw when the page switches theme (arrow colours are read at draw time)
# picker: one scrolling row per level; keep each row's scroll across re-renders, bring the chosen one into view
once("  // picker\n  $('picker').innerHTML=LV.map((lv,li)=>'<div class=\"lvl\">", "  // picker\n  const keepX=[...$('picker').querySelectorAll('.chips')].map(c=>c.scrollLeft);\n  $('picker').innerHTML=LV.map((lv,li)=>'<div class=\"lv\"><div class=\"lvl\">")
once("+'</button>').join('')+'</div>').join('');", "+'</button>').join('')+'</div></div>').join('');")
once("b.onclick=()=>{p=+b.dataset.k;i=0;render();});", "b.onclick=()=>{p=+b.dataset.k;i=0;render();});\n  $('picker').querySelectorAll('.chips').forEach((c,n)=>{c.style.scrollBehavior='auto';c.scrollLeft=keepX[n]||0;const b=c.querySelector('.cur');if(b&&(b.offsetLeft<c.scrollLeft||b.offsetLeft+b.offsetWidth>c.scrollLeft+c.clientWidth-24))c.scrollLeft=b.offsetLeft-c.clientWidth/2+b.offsetWidth/2;c.style.scrollBehavior='';});")
once("render();\n</script>", "render();\nnew MutationObserver(()=>requestAnimationFrame(()=>{try{render()}catch(e){}})).observe(document.documentElement,{attributes:true,attributeFilter:['data-theme']});\n</script>")
open(dest, "w").write(h)
print("wrote", dest)
