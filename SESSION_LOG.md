# Session Log

Newest first. One short entry per session: what was done, what was decided, what's next.

## 2026-12-14 — Week 1 foundation
**Done**
- Shared the Drive build plan as "anyone with the link can view".
- `docker-compose.yml`: Postgres 18, Redis 8.8, Kafka 4.3 (KRaft, single node); API under the `app` profile.
- `api/`: Spring Boot 4.2 / Java 21 skeleton (webmvc, actuator + Prometheus, JDBC, Flyway, Redis, Kafka), Maven wrapper, Dockerfile.
- Flyway V1: `player_account`, `game` (unique provider + game id for idempotent import), `import_job` (one active job per account).
- Kafka topics `game-import.requested`, `game-analysis.requested` + `.dlt`.
- First commit pushed to private GitHub repo `AshutoshAkkole/chess-for-humans`.
- Deleted the empty duplicate folder `Dev-apps/Chess for Humans`.
- Testcontainers integration tests: 4/4 pass. Full Compose stack verified: health UP, migration applied, topics created.

**Decided**
- Spring Boot 4.2 instead of 3.x (3.5 is out of OSS support).

**Next**
- Install JDK 21 locally (optional). Week 2: chess.com + Lichess importers.

## 2026-12-14 — Linked the Drive build plan
**Done**
- Found the Google Doc "Chess for Humans: build plan" (Java/Spring Boot + Python worker, 8-week MVP).
- Added section "Core idea: plan and system coaching (top priority)" right after its Summary.
- `CLAUDE.md` now points to the Drive doc as the master plan.

**Next**
- Start week 1 of the build plan.

## 2026-12-10 → 12-14 — "Chess coach research"
**Done**
- Researched ChessGPT, Maia (1/2/3), Chessable, ShashGuru thesis (read results: ~3.4/5 quality, 18.75% vs 38.5% factual errors), DecodeChess, Noctie.
- Estimated DecodeChess business numbers and a cost model for a $1M-revenue chess analysis app.
- Wrote `RESEARCH_NOTES.md`, `CLAUDE.md`, this log.

**Decided**
- Product = plan/system-focused analysis coach (see `CLAUDE.md`).
- DecodeChess-style engine narration is not the model to follow; plans and structures come first.

**Next**
- Ask which systems the user plays.
- Start MVP: system detection + plan knowledge base for London vs King's Indian.
