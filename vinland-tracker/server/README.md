# Vinland progress server

Saves which DSA problems are ticked. One user, no login.

## Run locally

```bash
cd vinland-tracker/server
npm install
npm start          # http://localhost:8787, saves to data/progress.json
```

The site uses `http://localhost:8787` automatically when it runs on localhost.

## Deploy to Render

1. New → **Web Service**, pick this repo.
   - Root directory: `vinland-tracker/server`
   - Build command: `npm install`
   - Start command: `npm start`
2. Add a Postgres database, because Render's free disk is wiped on every restart and deploy.
   Render Postgres works; so does a free Neon or Supabase database. Then set these environment variables:
   - `DATABASE_URL`: the database's connection string. The table is created on first start.
   - `ALLOWED_ORIGINS`: `https://vinland-tracker.vercel.app` (comma-separate more sites if needed)
3. Copy the service URL (e.g. `https://vinland-progress.onrender.com`) into `PROGRESS_API` near the top of
   the "DSA progress" block in `../app.js`, then redeploy the site on Vercel.

## API

| Method | Path | Body | Returns |
| --- | --- | --- | --- |
| GET | `/health` | | `ok` |
| GET | `/api/progress` | | `{"done": {"12": "2026-12-20T08:00:00.000Z"}}` |
| PUT | `/api/progress/:problem` | `{"done": true}` or `{"done": false}` | `{"id", "done", "at"}` |
