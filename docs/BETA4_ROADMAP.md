# GridMates: Sudoku — Beta 4 roadmap
2026-11-28 | Owner endorsed direction; proposed scope, not shipped features.

## Baseline and release continuity
Beta3 version32 / 1.0.0-beta.3, source b61d46477c0d8e9a8ac38be349594153393f6d7f, signed owner build run 46129668921 artifact 15257039340, APK SHA256 e1d231606dbf809cef67c3082e39390081c5eb66f8cafd08597bb5a411dae08d. Owner reports physical upgrade from Beta2 preserved progress. Owner reports itch page updates complete; independently verify live download/devlog before marking public release confirmed. Preserve exact released binary and source, package com.playereden.gridmates.sudoku.beta and original certificate SHA256 9d7b30b2b5dccaa4b87843fdff6f2d836d6207ea64b726ef837730572a04cf3d. CI artifact expires Dec12; durable archive remains important. Beta4 branch not created yet; start from reviewed accepted baseline, no destructive reset.
## Direction
Make It Yours (working title). Offline-first, cozy, approachable, no accounts/ads/cloud requirement. Group meaningful playable changes, no endless micro-gates. Save preservation and unique valid puzzles mandatory. Separate Amazon Beta3 pilot from Beta4 feature development.
| ID | Scope | Priority |
|---|---|---|
| B4-00 | Baseline, archive, feedback and bug triage | Essential |
| B4-01 | Human difficulty calibration | High |
| B4-02 | Header and in-game wordmark, retain launcher by default | High |
| B4-03 | Collection album browsing, previews and progress | High |
| B4-04 | Companion expressions; reuse original Fox system | Medium-high |
| B4-05 | Optional gifts, rewards, names, collection milestones | Medium |
| B4-06 | Coach, board readability and gameplay polish | High |
| B4-07 | Multiplayer/accessibility fixes based on feedback | As needed |
| B4-08 | Integrated physical QA and signed Beta4 upgrade | Essential |
## B4-01 difficulty calibration
Owner and more experienced spouse report Medium too difficult. Read SUDOKU_DEEP_RESEARCH_AND_GAME_DESIGN_REFERENCE.md (Nov6), V0.8B_HUMAN_DIFFICULTY_CALIBRATION.md, HumanSudoku.kt, PuzzleSupply.kt. Current minimum clue floors 36/29/24; exact grade selection; grader checks naked pair then locked candidate, fails to explicitly classify other advanced techniques. No measured distribution yet.
1. B4-DIFF-01: reproducible baseline ~1000 puzzles total (bounded sample, report per tier, fixed seeds, rejection rate, generation time, clue counts, technique frequencies, available moves/bottlenecks where instrumented). Sample accepted puzzles and raw generator attempts separately. 
2. B4-DIFF-02: prototype explicit technique ceiling and within-band effort; compare bottlenecks, choice availability, deduction frequency; distinguish used versus required techniques. No scientifically validated weights claimed.
3. B4-DIFF-03: calibrate generator for comfortable Easy, engaging Medium, challenging Hard; measure latency and supply failures. Expert optional later.
4. B4-DIFF-04: blinded small playtest comparisons with novice/casual/experienced feedback, time, hints, stuck moments; no mandatory telemetry; two family testers are qualitative not representative.
5. B4-DIFF-05: integrate only validated improvements for newly generated puzzles. Preserve existing saved boards, labels/records, achievements, unlocks, deterministic Daily identity, protocol and signing. Consider rating version metadata if needed.
Sources: Pelanek https://arxiv.org/abs/1403.7373 ; https://www.fi.muni.cz/reports/2011/abstract/FIMU-RS-2011-01.shtml ; HoDoKu https://hodoku.sourceforge.net/en/docs_cre.php ; learning study https://pmc.ncbi.nlm.nih.gov/articles/PMC10898786/ . Prior research is reference, not validation of current game.
## Other scope
Header owner feedback: current colorful launcher icon clashes with in-app typography; use original/reusable simplified mark or wordmark, preserve launcher unless separately approved. Collections: audit actual inventory, maintain stable IDs, no higher existing unlock thresholds; woodland/ocean/garden/farm expansion selective. Weekly gifts, redeem codes, recycling, Expert and router-free play optional, not commitments. Keep LAN offline-first, no remote servers.
## Amazon parallel track
See BETA3_AMAZON_READINESS.md. Owner supports near-term Beta3 Amazon pilot, not long-term parity obligation. Signed itch upgrade and production audit passed; Fire-specific testing, actual delivered signer, privacy URL/contact, policy/audience declarations, rights, native screenshots/icons and LAT remain. No console submission or publication authorized by this planning checkpoint. Prioritize minimum viable compliant submission; avoid redundant automated gates. Google Play later.
## Resume in new chat
Read this file, PROJECT_HANDOFF.md and BETA3_AMAZON_READINESS.md. Next: confirm public Beta3 listing and durable archive, reconcile Amazon prerequisites, establish dedicated Beta4 branch from verified runtime, execute B4-DIFF-01 baseline. No runtime edits made in planning.
