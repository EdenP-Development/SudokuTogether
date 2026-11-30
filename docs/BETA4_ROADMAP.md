## Owner-approved direction — 2026-11-30
Beta 4 Make It Yours is the intended Amazon Fire tablet pilot candidate, conditional on exact release and hub Scout gates; supersedes Beta 3 pilot preference. itch remains primary; Google Play later. Preserve existing signing and saves; no console submission authorized. Near end of Beta 4, time-box a small Daily presentation refinement using existing data (today status, recorded distinct completions, existing unlock progress and completion feedback). Do not alter deterministic Daily identity, save schema or introduce new rewards for this pass. Beta 5 candidate: Daily Journal, monthly stamps, cumulative nonconsecutive milestones and cosmetic-only rewards with durable idempotent ledger; no missed-day penalties or mandatory streaks, assisted completions count. Thresholds and title A Little Every Day are provisional. Finish companion optical sizing and accessibility evidence first; then reconcile Medium, header, albums and coach before feature freeze.


## B4-DIFF-04 — Owner decision: feedback-driven beta calibration (2026-11-28)
Owner explicitly directs proceeding with Beta4 development on successful code/test evidence, not holding development or beta release for family difficulty reports. Revised singles-only Medium is the intended Beta4 candidate for newly generated Solo puzzles, subject to ordinary integrated regression/save compatibility checks. Preserve historical puzzle labels, records, Daily identity, multiplayer rules and signing; historical vs revised Medium scores are not strictly comparable, document this in release notes. Human feedback from owner/family and later beta players is welcome but nonblocking; tune after feedback, reopen immediately for correctness or reliability defects. Preview run 46218498490 passed; no physical acceptance claimed. No production activation in this checkpoint. Next B4-02 header/wordmark refinement, then collection and other Beta4 scope; integrate revised Medium in cumulative candidate before normal release QA. Amazon remains independent.


## B4-DIFF-01A — Active Beta 4 checkpoint (2026-11-28)
Owner confirmed separate workstreams: Amazon audit owned by central scout chat ([hub playbook](https://github.com/EdenP-Development/Eden-Development-Standards/blob/main/AMAZON_APPSTORE_READINESS.md), [Sudoku scout](https://github.com/EdenP-Development/Eden-Development-Standards/blob/main/SUDOKU_AMAZON_SCOUT.md)); product chat owns gameplay and addresses only concrete application blockers. New branch feat/beta4-calibration created from 881b8fc, preserving Beta3 branch and runtime b61d464. Root handoff now supersedes stale STAB-10.08. Beta4 roadmap docs/BETA4_ROADMAP.md. B4-DIFF-01A adds opt-in JUnit raw generator audit at 09c284c: 334 fixed seeds per floor 36/29/24 (1002 raw candidates), records legacy grade, uniqueness, completion, clue count, placements, elimination count, highest technique, technique frequencies and JVM elapsed microseconds. Run GRIDMATES_DIFFICULTY_AUDIT=1 ./gradlew :core:test --tests '*Beta4DifficultyBaselineTest' --rerun-tasks. Not compiled or executed yet; results not measured. Next run audit, separately sample accepted production supplier with rejection counts, then inspect bottlenecks and compare explicit rating options. Historical v0.8B 48-seed-per-floor findings are not current measurements. No gameplay/save/version/signing changes. Public itch reconciliation and durable archive remain open; Amazon scout owns readiness, not submission approval.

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
