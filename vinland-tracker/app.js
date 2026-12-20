{
// ---------- Helpers ----------

const $ = id => document.getElementById(id);
const esc = s => String(s ?? "").replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
const two = n => String(n).padStart(2, "0");
const lines = id => $(id).textContent.trim().split("\n").map(l => l.split("|"));

// ---------- DSA: the problem list ----------

const DSA_TOPICS = {
  "01":["Arrays · Strings · Matrix",1],"02":["HashMap",1],"03":["Two Pointers",1],"04":["Sliding Window",1],"04.5":["Recursion",1],
  "05":["Trees",1],"06":["BFS / DFS",1],"07":["Dynamic Programming",1],"07.5":["Trees + DP",1],
  "08":["Binary Search",2],"09":["Heap",2],"10":["Linked List",2],"10.5":["Design (coding round)",2],"11":["Stack",2],"12":["Backtracking",2],"13":["Sorting + Intervals",2],
  "14":["Graph Algorithms",3],"15":["Greedy",3],"16":["Prefix Sum",3],"17":["Union Find",3],"18":["String Algorithms",3],"20":["Bit Manipulation",3],"22":["Segment Tree / Fenwick Tree",3]
};
const DSA_ORDER = ["01","02","03","04","04.5","05","06","07","07.5","08","09","10","10.5","11","12","13","14","15","16","17","18","20","22"];
const LV = {E: "Easy", M: "Medium", H: "Hard"};

const problems = lines("data").map(([n, title, lv, sec, link, cos = "", flag = ""]) => {
  const gfg = link.startsWith("g:");
  return {n, title, lv, sec, cos: cos ? cos.split(", ") : [], extra: flag === "s", src: gfg ? "GfG" : "LeetCode",
    url: gfg ? "https://www.google.com/search?q=" + encodeURIComponent("geeksforgeeks " + link.slice(2)) : "https://leetcode.com/problems/" + link + "/"};
}).filter(p => DSA_TOPICS[p.sec]);

// ---------- DSA progress: ticks saved by the server in server/ ----------
// Change PROGRESS_API to your Render URL after deploying the server.
const PROGRESS_API = /^(localhost|127\.0\.0\.1)$/.test(location.hostname) ? "http://localhost:8787" : "https://vinland-progress.onrender.com";
const progress = {state: "loading", done: {}}; // state: loading | ready | error

function loadProgress() {
  progress.state = "loading"; paintTicks();
  const ctl = new AbortController();
  const timer = setTimeout(() => ctl.abort(), 90000); // a sleeping Render free instance can take about a minute to wake
  fetch(PROGRESS_API + "/api/progress", {signal: ctl.signal, cache: "no-store"})
    .then(r => r.ok ? r.json() : Promise.reject(new Error("HTTP " + r.status)))
    .then(d => { progress.done = d.done || {}; progress.state = "ready"; })
    .catch(() => { progress.state = "error"; })
    .finally(() => { clearTimeout(timer); paintTicks(); });
}

// update ticks, row styling, per-topic counts and the status line in place (no re-render)
function paintTicks() {
  const ready = progress.state === "ready";
  document.querySelectorAll(".tk").forEach(b => {
    const done = ready && !!progress.done[b.dataset.id];
    b.className = "tk" + (ready ? (done ? " on" : "") : " " + progress.state) + (b.dataset.busy ? " busy" : "");
    b.setAttribute("aria-checked", done ? "true" : "false");
    b.disabled = progress.state === "loading";
    b.closest("tr").classList.toggle("is-done", done);
  });
  for (const g of DSA.groups) {
    const el = document.querySelector(`[data-prog="${g.key}"]`);
    if (!el) continue;
    const all = [...g.items, ...(g.extra || [])];
    const n = all.filter(p => progress.done[p.n]).length;
    el.textContent = ready ? `${n} / ${all.length} done` : "";
    el.classList.toggle("full", ready && n === all.length);
  }
  const s = $("sync");
  if (s) {
    const total = Object.keys(progress.done).length;
    s.className = "sync " + progress.state;
    s.innerHTML = progress.state === "loading" ? `<span class="spin"></span>Loading your progress… a sleeping server can take up to a minute to wake.`
      : progress.state === "error" ? `Couldn't reach the progress server, so ticks are off for now. <button class="btn" type="button" data-retry>Retry</button>`
      : `<b>${total}</b> of ${problems.length} problems done`;
  }
}

document.addEventListener("click", e => {
  if (e.target.closest("[data-retry]")) return loadProgress();
  const b = e.target.closest(".tk");
  if (!b || progress.state !== "ready" || b.dataset.busy) return;
  const id = b.dataset.id, done = !progress.done[id], before = progress.done[id];
  if (done) progress.done[id] = new Date().toISOString(); else delete progress.done[id]; // show it straight away
  b.dataset.busy = "1"; paintTicks();
  fetch(PROGRESS_API + "/api/progress/" + encodeURIComponent(id), {
    method: "PUT", headers: {"Content-Type": "application/json"}, body: JSON.stringify({done})
  }).then(r => r.ok ? r.json() : Promise.reject(new Error("HTTP " + r.status)))
    .then(d => { if (d.done) progress.done[id] = d.at; })
    .catch(() => { // undo the optimistic change and say so on the button
      if (before) progress.done[id] = before; else delete progress.done[id];
      b.classList.add("failed"); setTimeout(() => b.classList.remove("failed"), 1600);
    })
    .finally(() => { delete b.dataset.busy; paintTicks(); });
});

const DSA = {
  key: "dsa",
  closedKey: "vinland-closed",
  search: "Search problems",
  none: "No problems match that search.",
  groups: DSA_ORDER.map((sec, i) => {
    const tier = DSA_TOPICS[sec][1];
    return {key: sec, id: "t" + sec.replace(".", "-"), no: i + 1, name: DSA_TOPICS[sec][0],
      label: "Topic", tag: "Tier " + tier, tagClass: "t" + tier,
      items: problems.filter(p => p.sec === sec && !p.extra).sort((a, b) => parseFloat(a.n) - parseFloat(b.n)),
      extra: problems.filter(p => p.sec === sec && p.extra)};
  }),
  head: `<th class="tk-c"><span class="sr">Done</span></th><th class="num">#</th><th>Problem</th><th class="cos">Asked at</th><th class="lvc">Level</th><th class="src">Source</th>`,
  text: p => [p.title, ...p.cos].join(" "),
  extraTitle: "Extra",
  progress: true,
  banner: `<div class="sync" id="sync" role="status"></div>`,
  after: () => paintTicks(),
  row: p => `<td class="tk-c"><button class="tk" type="button" role="checkbox" aria-checked="false" data-id="${esc(p.n)}" aria-label="${esc(p.title)} done"></button></td>
    <td class="num">${p.no}</td>
    <td><a href="${esc(p.url)}" target="_blank" rel="noopener">${esc(p.title)}</a></td>
    <td class="cos">${p.cos.map(c => `<span>${esc(c)}</span>`).join("")}</td>
    <td class="lvc"><span class="lv ${p.lv}">${LV[p.lv]}</span></td>
    <td class="src">${p.src}</td>`
};

// topic roadmaps share one table: # | Topic | Covers
const TOPIC_COLUMNS = {
  head: `<th class="num">#</th><th class="tcol">Topic</th><th>Covers</th>`,
  text: t => [t.title, t.covers, LV[t.lv]].join(" "),
  row: t => `<td class="num">${t.no}</td>
    <td class="tcol">${t.note ? `<a class="note-link" href="#/${t.note}"><b>${esc(t.title)}</b></a>` : `<b>${esc(t.title)}</b>`}${t.lv ? ` <span class="lv ${t.lv}">${LV[t.lv]}</span>` : ""}</td>
    <td class="covers">${esc(t.covers)}</td>`
};

// ---------- Java: the roadmap from Notion (Unemployment Era → Java → Java Roadmap) ----------

const JAVA_SECTIONS = {
  "01": ["Java Basics", "E"], "02": ["Java for DSA", "E"], "04": ["Exceptions", "E"],
  "05": ["Collections & Generics", "M"], "06": ["Modern Java", "M"], "07": ["Spring Fundamentals", "M"],
  "08": ["REST APIs with Spring Boot", "M"], "09": ["Data & Transactions", "M"],
  "10": ["Multithreading", "H"], "11": ["Concurrency Utilities", "H"], "12": ["Concurrency Coding", "H"],
  "13": ["Spring Advanced", "H"], "14": ["JVM Internals", "H"], "15": ["Extras", "X"]
};
const JAVA_LV = {E: ["Easy", "lvE"], M: ["Medium", "lvM"], H: ["Hard", "lvH"], X: ["Low priority", "tx"]};

const topics = lines("java-data").map(([n, sec, title, covers]) => {
  return {n, sec, title, covers: covers.split(" · 🔴 ")[0]};  // the data also holds a "deeper" part; the site shows the main line only
});

const JAVA = {
  key: "java",
  closedKey: "vinland-closed-java",
  search: "Search topics",
  none: "No topics match that search.",
  groups: Object.keys(JAVA_SECTIONS).sort().map((sec, i) => {
    const [name, lv] = JAVA_SECTIONS[sec];
    return {key: sec, id: "j" + sec, no: i + 1, name, label: "Section", tag: JAVA_LV[lv][0], tagClass: JAVA_LV[lv][1],
      items: topics.filter(t => t.sec === sec).sort((a, b) => parseFloat(a.n) - parseFloat(b.n))};
  }),
  table: "topics",
  ...TOPIC_COLUMNS
};

// ---------- Notes: pages pulled from Notion (built by tools/notion_notes.py) ----------

const NOTES = {
  "java/basics": {tab: "java", title: "Java Basics", file: "notes/java-basics.html", back: ["Java", "#/java"], section: "01",
    // one note section per roadmap topic, in order
    anchors: ["n-0", "n-1", "n-1-5", "n-2", "n-2-5", "n-3", "n-4", "n-5", "n-5-5", "n-6", "n-7", "n-8", "n-9"]},
  "java/exceptions": {tab: "java", title: "Exceptions", file: "notes/exceptions.html", back: ["Java", "#/java"], section: "04",
    anchors: ["n-18", "n-19", "n-20", "n-21"]},
  "java/collections": {tab: "java", title: "Collections & Generics", file: "notes/collections.html", back: ["Java", "#/java"], section: "05",
    anchors: Array.from({length: 13}, (_, i) => "n-" + (22 + i))},
  // pages without a list: each topic's section id is "n-" + its roadmap number (9.1 → n-9-1)
  "java/dsa": {tab: "java", title: "Java for DSA", file: "notes/java-dsa.html", back: ["Java", "#/java"], section: "02"},
  "java/modern": {tab: "java", title: "Modern Java", file: "notes/modern-java.html", back: ["Java", "#/java"], section: "06"},
  "lld/oop": {tab: "lld", title: "OOP", file: "notes/oop.html", back: ["Low Level Design", "#/lld"], section: "01"},
  "lld/solid": {tab: "lld", title: "SOLID & Principles", file: "notes/solid.html", back: ["Low Level Design", "#/lld"], section: "02"},
  "lld/uml": {tab: "lld", title: "UML & Modeling", file: "notes/uml.html", back: ["Low Level Design", "#/lld"], section: "03"},
  "lld/creational": {tab: "lld", title: "Creational Patterns", file: "notes/creational.html", back: ["Low Level Design", "#/lld"], section: "04"},
  "lld/structural": {tab: "lld", title: "Structural Patterns", file: "notes/structural.html", back: ["Low Level Design", "#/lld"], section: "05"},
  "lld/behavioral": {tab: "lld", title: "Behavioral Patterns", file: "notes/behavioral.html", back: ["Low Level Design", "#/lld"], section: "06"}
};

// ---------- LLD, System Design, CS Fundamentals: roadmaps from Notion ----------
// data lines: # | section | topic | covers | level (E/M/H or blank)

function notionRoadmap({key, prefix, sections, split}) {
  const items = lines(key + "-data").map(([n, sec, title, covers, lv]) => {
    const at = split ? covers.indexOf(split) : -1;
    return {n, sec, title, lv: lv || "", covers: at < 0 ? covers : covers.slice(0, at)};
  });
  return {
    key, closedKey: "vinland-closed-" + key, table: "topics",
    search: "Search topics", none: "No topics match that search.",
    groups: Object.keys(sections).sort().map((sec, i) => {
      const [name, tag, tagClass] = sections[sec];
      return {key: sec, id: prefix + sec, no: i + 1, name, label: "Section", tag, tagClass,
        items: items.filter(t => t.sec === sec).sort((a, b) => parseFloat(a.n) - parseFloat(b.n))};
    }),
    ...TOPIC_COLUMNS
  };
}

const LLD = notionRoadmap({key: "lld", prefix: "l", split: " · SDE-2: ", sections: {
  "01": ["OOP", "Foundations", "lvE"], "02": ["SOLID & Principles", "Foundations", "lvE"], "03": ["UML & Modeling", "Foundations", "lvE"],
  "04": ["Creational Patterns", "Patterns", "lvM"], "05": ["Structural Patterns", "Patterns", "lvM"], "06": ["Behavioral Patterns", "Patterns", "lvM"],
  "07": ["LLD Problems", "Practice", "cBrown"], "08": ["Machine Coding", "Machine coding", "lvH"]
}});
const SD = notionRoadmap({key: "sd", prefix: "s", sections: {
  "00": ["Orientation", "Hello Interview", "t3"], "01": ["Core Concepts", "Hello Interview", "t3"],
  "02": ["Distributed Systems", "Beyond HI", "cPurple"], "03": ["Patterns", "Hello Interview", "t3"],
  "04": ["Reliability & Messaging", "Beyond HI", "cPurple"], "05": ["Key Technologies", "Hello Interview", "t3"],
  "06": ["Advanced Topics", "Hello Interview", "t3"], "07": ["Question Breakdowns", "Practice", "cBrown"],
  "08": ["Resume Deep-Dive", "Practice", "cBrown"], "09": ["Mock Interviews", "Practice", "cBrown"]
}});
const CS = notionRoadmap({key: "cs", prefix: "c", sections: {
  "01": ["SQL Basics", "Easy", "lvE"], "02": ["SQL Advanced", "Medium", "lvM"], "03": ["DBMS", "Medium", "lvM"],
  "04": ["Operating Systems", "Hard", "lvH"], "05": ["Computer Networks", "Hard", "lvH"], "06": ["Engineering Toolkit", "Toolkit", "t3"]
}});

// link each notes page to its roadmap section, and each topic to its part of the page
for (const [path, note] of Object.entries(NOTES)) {
  const g = {java: JAVA, lld: LLD}[note.tab].groups.find(g => g.key === note.section);
  g.notes = path;
  g.items.forEach((t, i) => {
    const a = note.anchors ? note.anchors[i] : "n-" + String(t.n).replace(/\./g, "-");
    if (a) t.note = path + "/" + a;
  });
}

// numbered straight through, in reading order
for (const rm of [DSA, JAVA, LLD, SD, CS]) {
  let i = 0;
  for (const g of rm.groups) { for (const it of g.items) it.no = ++i; (g.extra || []).forEach((it, k) => { it.no = "+" + (k + 1); }); }
}
const total = rm => rm.groups.reduce((s, g) => s + g.items.length, 0);

// the tabs
const PAGES = [
  {id: "dsa", tab: "DSA", title: "Data Structures & Algorithms", roadmap: DSA},
  {id: "java", tab: "Java", title: "Java", roadmap: JAVA},
  {id: "lld", tab: "Low Level Design", title: "Low Level Design", roadmap: LLD},
  {id: "hld", tab: "System Design", title: "System Design", roadmap: SD},
  {id: "cs", tab: "CS Fundamentals", title: "CS Fundamentals", roadmap: CS}
];

// ---------- Theme: auto → light → dark ----------

const THEMES = ["auto", "light", "dark"];
const ICONS = {
  auto: '<svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="8"/><path d="M12 4a8 8 0 0 1 0 16z" fill="currentColor"/></svg>',
  light: '<svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="4"/><path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4"/></svg>',
  dark: '<svg viewBox="0 0 24 24"><path d="M20 14.5A8 8 0 1 1 9.5 4a6.5 6.5 0 0 0 10.5 10.5z"/></svg>'
};
let theme = document.documentElement.dataset.theme || "auto";
function paintTheme() {
  const b = $("theme");
  b.innerHTML = ICONS[theme];
  b.title = b.ariaLabel = "Theme: " + theme + " (click to change)";
}
$("theme").addEventListener("click", () => {
  theme = THEMES[(THEMES.indexOf(theme) + 1) % THEMES.length];
  if (theme === "auto") delete document.documentElement.dataset.theme; else document.documentElement.dataset.theme = theme;
  try { theme === "auto" ? localStorage.removeItem("vinland-theme") : localStorage.setItem("vinland-theme", theme); } catch (e) {}
  paintTheme();
  document.querySelectorAll(".embed iframe").forEach(syncFrame);
});
matchMedia("(prefers-color-scheme: dark)").addEventListener("change", () => document.querySelectorAll(".embed iframe").forEach(syncFrame));
const effectiveTheme = () => theme === "auto" ? (matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light") : theme;
// embedded widgets (same origin) follow the page theme and grow to fit their content
function syncFrame(f) {
  try {
    const d = f.contentDocument;
    if (!d || !d.body) return;
    d.documentElement.dataset.theme = effectiveTheme();
    f.style.height = Math.ceil(d.body.getBoundingClientRect().height) + "px";
  } catch (e) {}
}
function frames() {
  document.querySelectorAll(".embed iframe").forEach(f => {
    f.addEventListener("load", () => {
      syncFrame(f);
      try { new ResizeObserver(() => syncFrame(f)).observe(f.contentDocument.body); } catch (e) {}
    });
    syncFrame(f);
  });
}
paintTheme();

// ---------- Contents list (line index, follows the reader) ----------

let observer = null;
function contents(sections) {
  return `<ol class="toc-list">${sections.map(([id, title, n]) =>
    `<li><a href="#${id}" data-jump="${id}">${esc(title)}${n !== undefined ? `<span class="n">${n}</span>` : ""}</a></li>`).join("")}</ol>`;
}
function follow(ids) {
  if (observer) observer.disconnect();
  const mark = active => {
    const at = ids.indexOf(active);
    document.querySelectorAll(".toc-list a").forEach(a => {
      const i = ids.indexOf(a.dataset.jump);
      a.toggleAttribute("data-read", i < at);
      if (i === at) a.setAttribute("aria-current", "true"); else a.removeAttribute("aria-current");
    });
  };
  observer = new IntersectionObserver(entries => {
    const seen = entries.filter(e => e.isIntersecting).sort((a, b) => a.boundingClientRect.top - b.boundingClientRect.top);
    if (seen[0]) mark(seen[0].target.id);
  }, {rootMargin: "-70px 0px -70% 0px"});
  ids.forEach(id => { const el = $(id); if (el && !el.hidden) observer.observe(el); });
  mark(ids.find(id => $(id) && !$(id).hidden));
}
document.addEventListener("click", e => {
  const a = e.target.closest("[data-jump]");
  if (!a) return;
  // routes live in the hash, so scroll in place instead of changing it
  e.preventDefault();
  a.closest("details.toc-mobile")?.removeAttribute("open");
  const d = $(a.dataset.jump)?.querySelector("details.topic");
  if (d && !d.open) d.open = true; // jumping to a folded section unfolds it
  requestAnimationFrame(() => $(a.dataset.jump)?.scrollIntoView({behavior: "smooth", block: "start"}));
});

// ---------- Pages ----------

function head(page) {
  return `<header class="doc-head"><h1>${esc(page.title)}</h1>${page.lede ? `<p class="lede">${esc(page.lede)}</p>` : ""}</header>`;
}

function renderRoadmap(page) {
  const rm = page.roadmap;
  let closed = {};
  try { closed = JSON.parse(localStorage.getItem(rm.closedKey) || "{}") || {}; } catch (e) {}
  const saveClosed = () => { try { localStorage.setItem(rm.closedKey, JSON.stringify(closed)); } catch (e) {} };
  const allClosed = () => rm.groups.every(g => closed[g.key]);

  const table = (items, cls = "") => `<table class="doc-table rm-${rm.table || rm.key} ${cls}"><thead><tr>${rm.head}</tr></thead><tbody>${items.map(it => `<tr data-q="${esc(rm.text(it).toLowerCase())}">${rm.row(it)}</tr>`).join("")}</tbody></table>`;
  const groupHtml = g => `<section id="${g.id}" class="${g.tagClass}"><details class="topic card" data-key="${esc(g.key)}"${closed[g.key] ? "" : " open"}>
    <summary><span class="sh">
      <span class="eyebrow"><span>${g.label} ${two(g.no)}</span><span class="tier">${esc(g.tag)}</span>${rm.progress ? `<span class="prog" data-prog="${esc(g.key)}"></span>` : ""}</span>
      <h2>${esc(g.name)}</h2>
    </span>${g.notes ? `<a class="read-notes" href="#/${g.notes}">Read notes →</a>` : ""}</summary>
    <div class="card-body">${g.items.length ? table(g.items) : ""}${g.extra?.length ? `<div class="extra-block${g.items.length ? "" : " alone"}">
      <p class="extra-head">${esc(rm.extraTitle)}</p>${table(g.extra, "extra")}</div>` : ""}</div>
  </details></section>`;

  const sections = rm.groups.map(g => [g.id, `${g.no}. ${g.name}`, g.items.length || (g.extra?.length ? "+" + g.extra.length : 0)]);
  $("page").innerHTML = `<main class="doc fade-in">
    ${head(page)}
    <div class="doc-layout">
      <nav class="toc" aria-label="On this page">
        <label class="search"><svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/></svg><input id="q" type="search" placeholder="${esc(rm.search)}" aria-label="${esc(rm.search)}"><kbd>/</kbd></label>
        <div class="toc-head"><p class="toc-title">On this page</p><button class="btn" data-fold type="button"></button></div>${contents(sections)}
      </nav>
      <article class="doc-body">
        <details class="toc-mobile"><summary>On this page</summary>${contents(sections)}</details>
        <div class="fold-mobile"><button class="btn" data-fold type="button"></button></div>
        ${rm.banner || ""}${rm.groups.map(groupHtml).join("")}
        <p class="none" id="none" hidden>${esc(rm.none)}</p>
      </article>
    </div></main>`;

  const ids = sections.map(s => s[0]);
  const folds = () => document.querySelectorAll("[data-fold]");
  const paint = () => folds().forEach(b => { b.textContent = allClosed() ? "Expand all" : "Collapse all"; });
  folds().forEach(b => b.addEventListener("click", () => {
    const shut = !allClosed();
    for (const g of rm.groups) closed[g.key] = shut ? 1 : 0;
    saveClosed();
    document.querySelectorAll("details.topic").forEach(d => { d.open = !shut; });
    paint();
  }));
  document.querySelectorAll("details.topic").forEach(d => d.addEventListener("toggle", () => {
    if ($("q").value) return; // search opens sections for a moment; don't remember that
    closed[d.dataset.key] = d.open ? 0 : 1;
    saveClosed();
    paint();
  }));
  paint();

  $("q").addEventListener("input", () => {
    const q = $("q").value.trim().toLowerCase();
    let shown = 0;
    for (const g of rm.groups) {
      const el = $(g.id);
      let n = 0;
      el.querySelectorAll("tbody tr").forEach(tr => { const ok = !q || tr.dataset.q.includes(q); tr.hidden = !ok; if (ok) n++; });
      el.querySelectorAll("table").forEach(t => { t.hidden = !t.querySelector("tbody tr:not([hidden])"); });
      const xb = el.querySelector(".extra-block"); if (xb) xb.hidden = xb.querySelector("table").hidden;
      el.hidden = n === 0;
      el.querySelector("details").open = q ? n > 0 : !closed[g.key];
      shown += n;
    }
    $("none").hidden = shown > 0;
    document.querySelectorAll(".toc-list a").forEach(a => { const s = $(a.dataset.jump); a.parentElement.hidden = !!(s && s.hidden); });
    follow(ids);
  });
  follow(ids);
  rm.after?.();
}

// notes: copy a code block
document.addEventListener("click", e => {
  const copy = e.target.closest(".code .copy");
  if (copy) {
    const text = [...copy.closest(".code").querySelectorAll(".ln")].map(l => l.textContent).join("\n") || copy.closest(".code").querySelector("code").textContent;
    navigator.clipboard?.writeText(text).then(() => {
      copy.textContent = "Copied"; copy.classList.add("done");
      setTimeout(() => { copy.textContent = "Copy"; copy.classList.remove("done"); }, 1400);
    });
    return;
  }
});

const notesCache = {};
let renderToken = 0;
async function renderNotes(note, anchor) {
  if (observer) observer.disconnect();
  const token = renderToken;
  let body = notesCache[note.file];
  if (!body) {
    $("page").innerHTML = `<main class="doc"><p class="loading">Loading notes…</p></main>`;
    try { body = notesCache[note.file] = await fetch(note.file).then(r => { if (!r.ok) throw r; return r.text(); }); }
    catch (e) { $("page").innerHTML = `<main class="doc"><div class="empty"><b>Couldn't load these notes</b>Reload the page to try again.</div></main>`; return; }
  }
  if (token !== renderToken) return; // the reader moved on while this loaded
  const tmp = document.createElement("div");
  tmp.innerHTML = body;
  let n = 0;
  const sections = [...tmp.querySelectorAll("section.note")].map(s => [s.id, `${++n}. ${s.dataset.title}`]);
  $("page").innerHTML = `<main class="doc notes fade-in">
    <header class="doc-head"><a class="crumb" href="${note.back[1]}">← ${esc(note.back[0])}</a><h1>${esc(note.title)}</h1></header>
    <div class="doc-layout">
      <nav class="toc" aria-label="On this page"><div class="toc-head"><p class="toc-title">On this page</p></div>${contents(sections)}</nav>
      <article class="doc-body">
        <details class="toc-mobile"><summary>On this page</summary>${contents(sections)}</details>
        ${body}
      </article>
    </div></main>`;
  follow(sections.map(s => s[0]));
  frames();
  if (anchor && $(anchor)) requestAnimationFrame(() => $(anchor).scrollIntoView({block: "start"}));
}

function paintTabs(current) {
  $("tabs").innerHTML = PAGES.map(p => `<a class="tab" href="#/${p.id}"${p.id === current ? ' aria-current="page"' : ""}>${esc(p.tab)}<span class="ct">${total(p.roadmap)}</span></a>`).join("");
}
function route() {
  renderToken++;
  const path = location.hash.replace(/^#\/?/, "") || "dsa";
  window.scrollTo(0, 0);
  const notePath = Object.keys(NOTES).find(k => path === k || path.startsWith(k + "/"));
  if (notePath) {
    const note = NOTES[notePath];
    paintTabs(note.tab);
    document.title = note.title + " · Vinland";
    renderNotes(note, path.slice(notePath.length + 1));
    return;
  }
  const page = PAGES.find(p => p.id === path) || PAGES[0];
  paintTabs(page.id);
  document.title = page.title + " · Vinland";
  renderRoadmap(page);
}
window.addEventListener("hashchange", route);
document.addEventListener("keydown", e => { if (e.key === "/" && $("q") && !e.target.closest("input,textarea")) { e.preventDefault(); $("q").focus(); } });
loadProgress();
route();
}
