// Vinland progress server: stores which DSA problems are done.
// One user, no auth. Storage: Postgres when DATABASE_URL is set (use this on Render),
// otherwise a local JSON file (data/progress.json) for development.
//
//   GET    /health                 → "ok"
//   GET    /api/progress           → { done: { "<problem #>": "<ISO time it was ticked>" } }
//   PUT    /api/progress/:id       body { "done": true | false } → { id, done, at }

import http from "node:http";
import fs from "node:fs/promises";
import path from "node:path";
import { fileURLToPath } from "node:url";

const PORT = Number(process.env.PORT) || 8787;
// Comma-separated list of sites allowed to call the API (your Vercel URL + local dev).
const ORIGINS = (process.env.ALLOWED_ORIGINS ||
  "https://vinland-tracker.vercel.app,http://localhost:5173,http://127.0.0.1:5173").split(",").map(s => s.trim());
const ID = /^[0-9]+(\.[0-9]+)?$/; // problem numbers look like 12 or 16.5

// ---------- storage ----------

function fileStore() {
  const file = process.env.DATA_FILE || path.join(path.dirname(fileURLToPath(import.meta.url)), "data", "progress.json");
  let cache = null, writing = Promise.resolve();
  const load = async () => {
    if (cache) return cache;
    try { cache = JSON.parse(await fs.readFile(file, "utf8")); } catch { cache = {}; }
    return cache;
  };
  const save = () => (writing = writing.then(async () => {
    await fs.mkdir(path.dirname(file), { recursive: true });
    await fs.writeFile(file + ".tmp", JSON.stringify(cache, null, 2));
    await fs.rename(file + ".tmp", file); // write-then-rename so a crash never leaves half a file
  }));
  return {
    name: "file " + file,
    all: async () => ({ ...(await load()) }),
    set: async (id, done) => {
      const d = await load();
      if (done) d[id] = d[id] || new Date().toISOString(); else delete d[id];
      await save();
      return d[id] || null;
    }
  };
}

async function pgStore(url) {
  const { default: pg } = await import("pg");
  const pool = new pg.Pool({ connectionString: url, ssl: /localhost|127\.0\.0\.1/.test(url) ? false : { rejectUnauthorized: false } });
  await pool.query(`CREATE TABLE IF NOT EXISTS dsa_progress (
    problem TEXT PRIMARY KEY,
    done_at TIMESTAMPTZ NOT NULL DEFAULT now()
  )`);
  return {
    name: "postgres",
    all: async () => {
      const { rows } = await pool.query("SELECT problem, done_at FROM dsa_progress");
      return Object.fromEntries(rows.map(r => [r.problem, r.done_at.toISOString()]));
    },
    set: async (id, done) => {
      if (!done) { await pool.query("DELETE FROM dsa_progress WHERE problem = $1", [id]); return null; }
      const { rows } = await pool.query(
        // ticking twice keeps the first time
        "INSERT INTO dsa_progress (problem) VALUES ($1) ON CONFLICT (problem) DO UPDATE SET problem = EXCLUDED.problem RETURNING done_at", [id]);
      return rows[0].done_at.toISOString();
    }
  };
}

const store = process.env.DATABASE_URL ? await pgStore(process.env.DATABASE_URL) : fileStore();

// ---------- http ----------

function send(res, status, body, origin) {
  const headers = { "Content-Type": "application/json", "Cache-Control": "no-store" };
  if (origin && (ORIGINS.includes("*") || ORIGINS.includes(origin))) {
    headers["Access-Control-Allow-Origin"] = origin;
    headers["Vary"] = "Origin";
  }
  res.writeHead(status, headers);
  res.end(typeof body === "string" ? body : JSON.stringify(body));
}

async function readJson(req) {
  let raw = "";
  for await (const chunk of req) { raw += chunk; if (raw.length > 1e4) throw new Error("body too large"); }
  return raw ? JSON.parse(raw) : {};
}

const server = http.createServer(async (req, res) => {
  const origin = req.headers.origin;
  const url = new URL(req.url, "http://x");
  try {
    if (req.method === "OPTIONS") {
      res.writeHead(204, {
        "Access-Control-Allow-Origin": ORIGINS.includes(origin) || ORIGINS.includes("*") ? origin || "*" : "",
        "Access-Control-Allow-Methods": "GET, PUT, OPTIONS",
        "Access-Control-Allow-Headers": "Content-Type",
        "Access-Control-Max-Age": "86400",
        "Vary": "Origin"
      });
      return res.end();
    }
    if (url.pathname === "/health" || url.pathname === "/") return send(res, 200, "ok", origin);
    if (url.pathname === "/api/progress" && req.method === "GET") return send(res, 200, { done: await store.all() }, origin);

    const m = url.pathname.match(/^\/api\/progress\/([^/]+)$/);
    if (m && req.method === "PUT") {
      const id = decodeURIComponent(m[1]);
      if (!ID.test(id)) return send(res, 400, { error: "bad problem id" }, origin);
      const body = await readJson(req);
      if (typeof body.done !== "boolean") return send(res, 400, { error: "body must be {\"done\": true|false}" }, origin);
      const at = await store.set(id, body.done);
      return send(res, 200, { id, done: body.done, at }, origin);
    }
    send(res, 404, { error: "not found" }, origin);
  } catch (e) {
    console.error(e);
    send(res, e instanceof SyntaxError ? 400 : 500, { error: e instanceof SyntaxError ? "invalid JSON" : "server error" }, origin);
  }
});

server.listen(PORT, () => console.log(`vinland progress server on :${PORT} (storage: ${store.name})`));
