# Chess for Human — Project Knowledge Base

> Claude loads this file automatically at the start of every session in this folder.
> Keep it short and current. Detailed research lives in the files linked below.

## Master plan (source of truth)
The build plan is the Google Doc **"Chess for Humans: build plan"** on the user's Drive
(https://docs.google.com/document/d/1jwuP_pMIAk1mh_UVt0vRB-DA3_IQLMUdQMULiBTEd0w/edit).
Read it with the Google Drive connector at the start of planning work. Key points from it:
- **Stack:** Java 21 + Spring Boot 3 backend, Python engine worker (FastAPI/gRPC around Maia-2), Stockfish over UCI in a process pool, PostgreSQL + Flyway, Redis position cache, Kafka jobs, Resilience4j, Micrometer/Prometheus/Grafana, JUnit + Testcontainers, Next.js + react-chessboard frontend, Docker Compose.
- **Two goals:** a useful chess product, and a backend portfolio project for Java job interviews (queues, caching, scaling, measured numbers).
- **MVP (8 weeks, ~10 h/week, from Mon 2026-12-14):** game import (chess.com + Lichess), Stockfish vs Maia human-move analysis, mistake finder, grounded LLM explanations, repertoire tree with leaks. Drills, practical-line search, accounts come after.
- **Section "Core idea: plan and system coaching (top priority)"** was added on 2026-12-14: the plan/system coaching below is the most important feature.

## What we're building (core idea, top priority)
A chess **game-analysis coach that teaches systems and long-term positional plans**, not just engine best moves.

For each game it should:
1. **Identify each side's system/setup** (e.g. London vs King's Indian), by piece/pawn patterns, not just the ECO name.
2. **Explain the plan** for that matchup: what to aim for, pawn breaks, ideal piece squares, what to avoid.
3. **Jump to 3–5 key moments** where the player drifted from the system's plan, even if the engine says the move is fine.
4. Across many games, give **repertoire advice**, e.g. "don't play London vs KID; try a Catalan/g3 setup, or delay Bf4 until Black commits to ...g6 / ...Bb4."

Inspiration: plan-first, human-style teaching (like slow, conceptual streamer explanations).
**Rule:** never use a real streamer's name, voice or likeness in the product.

## Why (the gap)
- Existing explainers (e.g. DecodeChess) narrate Stockfish moves via local features: OK for tactics, **bad for positional/system play**. The user tested it and finds the explanations poor.
- Human-like engines (Maia, Noctie) play like people but don't explain.
- No open tool combines human-like play with grounded, plan-level explanations.

## Architecture (proposed, not built yet)
Import games (Lichess/Chess.com APIs) → system detection (python-chess setup templates) → pawn-structure classifier → **plan knowledge base** (hand-curated YAML per matchup/structure) → **deviation detector** (plan alignment + Stockfish eval + Maia human-likelihood) → LLM writes the coaching text **only from those grounded facts** → repertoire stats (Lichess opening explorer).

Steps "plan knowledge base" and "deviation detector" are the core advantage and the hardest part.

### Design principles
- Plans and structures come first; the engine is only a tactical sanity check.
- The LLM phrases explanations; it never invents chess facts (ShashGuru showed ungrounded LLMs make ~38% factual errors).
- Narrow and deep beats broad and shallow: perfect a few matchups before adding more.

## MVP scope
- White systems: London, Catalan/g3 (maybe QGD lines). Black setups: KID, QGD, Slav, Nimzo/...Bb4.
- Output: a single-game report (systems, plan, key moments).
- Stack: follow the Drive build plan (Java/Spring Boot API + Python worker); chess logic like system detection can live in the Python worker (python-chess).
- First plan/system slice: system detection + plan knowledge base for **London vs King's Indian**.

## Current status
- **Phase:** week 1 (Foundation) of the 8-week plan, started 2026-12-14. Built: `docker-compose.yml` (Postgres 18, Redis 8.8, Kafka 4.3 KRaft), `api/` Spring Boot skeleton, Flyway V1 (player_account, game, import_job), Kafka job topics + DLTs, Testcontainers integration tests (4 passing). Next: week 2 importers.
- **Decision (2026-12-14):** use **Spring Boot 4.2** instead of the plan's "Spring Boot 3": 3.5 reached end of OSS support in June 2026. Testcontainers 2.x.
- **Dev setup:** no local JDK yet; builds/tests run in the `maven:3.9-eclipse-temurin-21` container (see README). Docker Desktop must be running.
- **Gap:** the plan's weekly milestones don't schedule system detection / plan knowledge base yet; place it (likely weeks 4–6) before week 3.
- **Open question:** which systems does the user actually play? Start the plan knowledge base with those.

## Files
- **GitHub:** https://github.com/AshutoshAkkole/chess-for-humans (private), branch `main`, SSH remote `origin`.
- `RESEARCH_NOTES.md`: competitor analysis (Maia, Noctie, DecodeChess, ShashGuru, ChessGPT, Chessable), research papers, DecodeChess business estimates, cost model at $1M revenue.
- `SESSION_LOG.md`: short dated log of what each session did and decided.

## Working agreement for Claude
- At the end of a session (or when the user says "save the session"), update **Current status** here and add an entry to `SESSION_LOG.md`.
- Record new decisions here; put long research in `RESEARCH_NOTES.md`.
