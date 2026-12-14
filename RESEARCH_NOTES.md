# Chess for Human — Research & Product Notes

_Session saved 2026-12-11_

## Product vision
A game-analysis coach that explains **systems and long-term positional plans**, not just best moves.
Inspired by plan-first, human-style teaching (don't use any real streamer's name/likeness in the product).

For each game:
1. **System identification** — each side's setup (e.g. London vs King's Indian), detected by piece/pawn patterns, not just ECO name (transpositions).
2. **The plan** — what each side should aim for in this matchup: pawn breaks, piece placement, what to avoid.
3. **3–5 key moments** — moves where the player drifted from the system's plan, flagged *even if the engine says they're fine*.

Across many games:
4. **Repertoire advice** — e.g. "Your London scores 38% vs KID setups; try a g3/Catalan setup, or delay Bf4 until Black commits to ...g6 / ...Bb4."

## Proposed pipeline
| Step | What | Tools |
|---|---|---|
| 1. Import | User's games | Lichess / Chess.com public APIs, PGN |
| 2. System detection | Setup templates per side | python-chess |
| 3. Structure classifier | Carlsbad, IQP, closed center... per move | rule-based |
| 4. Plan knowledge base | Per matchup/structure: goals, breaks, ideal squares, common mistakes | hand-curated YAML, validated on master games |
| 5. Deviation detector | Plan-alignment score + engine eval + Maia human-likelihood | custom + Stockfish + Maia |
| 6. Explanation | LLM writes coaching text ONLY from facts of steps 2–5 | LLM API |
| 7. Repertoire stats | User results per matchup vs master/online stats | Lichess opening explorer |

Steps 4–5 are the moat and the hardest part (no existing library scores "plan alignment").

### MVP scope
- White: London, Catalan/g3, maybe QGD lines. Black setups: KID, QGD, Slav, Nimzo/...Bb4.
- Output: single-game report (systems, plan, key moments).
- Stack: Python (python-chess, Stockfish, Maia) + simple web board UI + LLM.
- Narrow and deep beats broad and shallow. Start with systems the user actually plays.

## Competitive landscape
| | Plays human-like | Explains in words | Notes |
|---|---|---|---|
| **Maia** (U of T / Cornell / Microsoft) | yes (research, open source) | no | Maia-3 ~57.1% human move-match; 600–2600 rating; maiachess.com |
| **Noctie** (Noctie AB, Sweden) | yes (product) | some feedback | 25 levels, opening practice, exercises from mistakes; ~$14.99 tier |
| **DecodeChess** (Decodea, Israel) | no | yes (closed) | Explains Stockfish moves; good for tactics, **weak for positional/system play** (user's own assessment, matches reviews) |
| **ShashGuru** (Bologna thesis) | no | yes (prototype, open) | ShashChess + LLaMA 3.1-8B, no fine-tuning; 16 raters; scores ~3.4/5; preferred 4.25/5 over raw DeepSeek; factual error rate 18.75% vs 38.5%. Code: github.com/Bosslibra/ShashGuru |
| **ChessGPT** (UCL et al., NeurIPS 2023) | weak | yes (research) | RedPajama-3B fine-tuned on games + chess text; can't reliably play full games. github.com/waterhorse1/ChessGPT |
| **Chessable** | — | — | No AI explanation/Maia product found. Only link: Chessiverse (separate co.) Bots 4.0 on Maia2 quoted a Chessable co-founder. |

**Gap:** nobody combines human-like play + grounded, concept/plan-level explanations, open-source.

### Why engine-explainers fail at positional play
They narrate the engine's move via local features (threats, piece activity). Engines have no explicit "plan" concepts, and system-vs-system knowledge lives in human master experience, not in the engine. Fix: classify structure first, retrieve plans + master game examples, use engine only as a tactical sanity check, LLM only for phrasing.

Related research: McGrath et al. 2022 (PNAS) — AlphaZero learns human concepts; POSTECH concept-guided commentary (arXiv 2410.20811); Meta engine-controlled commentary (arXiv 2212.08195).

## DecodeChess business data (all estimates, unverified)
- Self-reported 200K+ members, 50M+ positions decoded. Paying subscribers: not disclosed.
- Revenue: ZoomInfo "<$5M". Funding: PitchBook ~$50K (TAU Ventures accelerator, 2018) vs Tracxn "unfunded".
- Traffic ~157K visits/month (Similarweb, Feb 2026). Price ~$84/yr or $10–$19/mo tiers.

## Cost model at $1M ARR (benchmark-based estimate)
- Payment fees ~$40–50K (web; app stores would be $150–300K).
- Compute ~$30–120K (engine analysis ~$0.002–0.01/game; LLM ~$0.001–0.01/explanation).
- Salaries dominate: lean 2–3 people → ~$400–700K total opex (30–60% margin); 5–7 people → roughly break-even.

## Next step (pending)
Start MVP: system detection + plan knowledge base for London vs King's Indian.
Open question for user: which systems do they personally play? (Start there.)
