## Owner approved — Hybrid Daily system (2026-11-30)
Owner accepted hybrid direction and authorized development. Fresh deterministic full-date puzzles shared identically across devices; Wednesday Medium, Saturday Hard, other days Easy; annually recurring month/day cosmetic opportunities and 365-slot collection, distinct from full-date results. No retroactive new Daily play or exclusive credit, no anti-cheat infrastructure, no revocation of earned rewards. Historical results viewable; preserve existing legacy saves and ownership; explicit legacy resume/migration rules required. Keep Home compact, dedicated Daily menu. Beta4 scope: compact entry, today play/resume/review, existing seven-day activity, recorded distinct dates and existing nearest unearned Daily cosmetic progress, no generator/schema/reward changes. Beta5: pinned versioned full-date puzzle identity and weekday schedule with cross-device golden fixtures, durable idempotent full-date results and month/day collection ledger, calendar/stats/rewards sections, weekly/monthly accomplishments, recurring cosmetic exclusives and shareable date/difficulty/time/hints/checks/puzzle ID without solution; offline self-reported comparisons. Leap day optional bonus, monthly master optional, reward catalog/activation date not finalized. Integrated interface workflow 46547330811 passed at 126d8bf; screenshot review pending. Owner download only at consolidated signed save-compatible candidate. Next implement Beta4 dedicated Daily menu and update native tests; no public release authorization.

## Shared Daily identity — refined direction (2026-11-30)
Owner clarified primary requirement: all devices must receive the identical puzzle for a given full calendar date so completion times can be compared and shared. Annual repetition of exact boards is not essential to that requirement. Owner explicitly accepts offline device-date changes; no anti-cheat infrastructure. Recommended hybrid (not yet final implementation approval): fresh deterministic full-date puzzles, Wednesday Medium/Saturday Hard/other days Easy, annually recurring month/day collectible eligibility, no retroactive Daily play, durable separate full-date completion and month/day collection identities. Preserve prior v1 puzzles, saves and ownership; pin generation/selection contract with golden board fingerprints across releases, no silent algorithm drift. Same-date puzzle identity independent of device/player/history; local calendar date determines eligibility, not simultaneous global rollover. Proposed result sharing includes full date, difficulty, completion time, hints/checks and stable puzzle identity, no solution or private data; offline self-reported results only. Dedicated compact Daily menu remains Beta4 presentation scope; new schedule, ledger, exclusives and sharing require separately gated implementation. No runtime changes authorized by this note.

## Daily annual collection direction — owner discussion (2026-11-30)
Owner explicitly rejects unrestricted past-date play: historical dates viewable, new exclusive credit available only on the current date, missed dates recur next year. Owner wants the same puzzle on each of 365 month/day slots annually, cross-device identity and date-exclusive cosmetics, with compact Home and a dedicated Daily menu/calendar. Supersedes earlier proposed retroactive play/late stamp credit; preserve existing saved boards and legacy records, do not revoke earned rewards. Existing unfinished legacy review/resume handling must be explicitly designed before rollout. Proposed engineering decisions awaiting owner acceptance: fixed month/day difficulty assignment (weekday difficulty cannot remain fixed across years simultaneously), reference-year distribution 261 Easy/52 Medium/52 Hard, leap-day optional bonus excluded from 365 completion, separate annual-date collection keys and full-date result keys, first qualifying completion grants exclusive once, recurring annual attempts can improve results, assisted finishes qualify with visible assistance metadata. Stable versioned puzzle bank/manifest with fixed clues, solution uniqueness, difficulty and canonical IDs; no generator drift. Current date uses local device time; offline clock manipulation cannot be reliably prevented, no verified competitive leaderboard claims. Existing date-seeded v1 remains unchanged for Beta4 presentation pass unless separately approved with migration gates. Future exclusives cosmetic only; no paid skips, lost ownership or mandatory streaks. Dedicated menu/calendar, weekly/monthly statistics and share cards scoped separately. No new reward IDs, rules, activation date or runtime changes approved by this note.

## Owner-approved direction — 2026-11-30
Beta 4 Make It Yours is the intended Amazon Fire tablet pilot candidate, conditional on exact release and hub Scout gates; supersedes Beta 3 pilot preference. itch remains primary; Google Play later. Preserve existing signing and saves; no console submission authorized. Near end of Beta 4, time-box a small Daily presentation refinement using existing data (today status, recorded distinct completions, existing unlock progress and completion feedback). Do not alter deterministic Daily identity, save schema or introduce new rewards for this pass. Beta 5 candidate: Daily Journal, monthly stamps, cumulative nonconsecutive milestones and cosmetic-only rewards with durable idempotent ledger; no missed-day penalties or mandatory streaks, assisted completions count. Thresholds and title A Little Every Day are provisional. Finish companion optical sizing and accessibility evidence first; then reconcile Medium, header, albums and coach before feature freeze.

# GridMates — Future Daily Puzzle Rewards (parked for later)

**Status:** Idea bank only — not part of the current Beta 2 owner-review scope. Requested during the Nov 22 collection/progression work. No rewards, currencies, claim timers, unlock IDs, or additional prompts are implemented by this document.

## Product goal

Daily Sudoku should have its **own gentle, satisfying reward loop** alongside the regular Collection. Players should feel that returning to a different day's puzzle means something, without turning a relaxing, local-first puzzle game into a mandatory login habit or a punishing streak challenge.

## Current implementation and constraints (verified in source)

- Each local date has a stable, unique, deterministic Sudoku puzzle; the existing Daily screen shows the last **seven days** and recent completion history.
- Saved DAILY/SOLVED GameRecords include a unique record ID, local `dailyDate`, duration, hints and assistance. `DailyChallenge.completedDays` counts distinct dates. Duplicate callbacks and duplicate IDs must never grant twice.
- The Daily play history preserves unfinished sessions; it retains only 31 completed boards for review while completion records are stored separately (up to MAX_RECORDS). Long-term reward ownership cannot rely solely on the 7-day visual history or 31 completed boards.
- No current streak bonuses or check-in requirement; don't quietly introduce mandatory consecutive-day goals.
- Current Beta 2 portrait progression will *also* offer several alternate goals based on 2/3/4/5/7/10 different Daily completions. A dedicated Daily reward category must coexist with those goals, without treating one completion as two different Daily *dates*.

## Candidate direction — for discussion, NOT approved implementation

**A quiet Daily Journal**: finishing a unique daily puzzle earns a local stamp for that date. The journal records dates solved and shows satisfying progress, not a timer-driven pressure system.

Possible separate reward tracks:
1. **Calendar stamps**: one visible collectible stamp per distinct solved day, organized by month.
2. **Weekly accomplishment**: optional milestones for any 3/5/7 daily puzzles in one calendar week, not required to be consecutive; weekly completion resets display progress but never removes earned collectibles.
3. **Long-term collection**: modest Daily-exclusive illustrated frames, page corners, number accents, or other *cosmetic-only* rewards for cumulative milestones. Keep their number small and distinct from Woodland/Ocean/Garden/Farm portraits.
4. **Special finishes**: an optional extra flourish for finishing without hints or checks. Any assisted completed Daily must still earn the regular daily stamp.

**Explicitly avoid for now**: daily currency, loot boxes, forced advertisements, disappearing rewards, penalty for missed days, paywalls, login requirements, cloud-dependent seasons, mandatory streaks or progression traps.

## Engineering questions for the future feature pass

- Where is a *durable, idempotent reward ledger* stored, and how will it survive GameRecord pruning, backup/restore and same-package upgrades?
- How should a user-facing Journal distinguish completed-but-assisted and completed-unassisted dates without devaluing normal completion?
- What is the simplest one-screen home for stamps/rewards for older and nontechnical players—Daily card expansion, Journal tab, or Collection subcategory?
- What weekly calendar convention is appropriate and how are local date/clock changes handled? No extra rewards by changing time zone or replaying the same date.
- How many rewards and how frequently? Prototype a small pilot first, then assess pacing based on actual gameplay and player choice.
- Do we permit late completion of unfinished past Daily puzzles to count toward a stamp, matching current daily-save behavior? Prefer yes if legitimate completion and records corroborate it.
- Add deterministic tests for unique dates, multiple same-date attempts, older records, zero-hint vs assisted, snapshot restores, ledger migration, idempotent rewards, and no streak penalties.

## Ordering

Finish current draft [PR #110](https://github.com/PlayerEden/SudokuTogether/pull/110) first: verify gallery chapter layout, alternate unlock criteria, original Woodland scale correction and Android owner reviewer. Evaluate proposed seven Farm/Garden/Ocean portraits separately. Return to **Daily Rewards** as its own design/implementation milestone, after the base cosmetic collection becomes stable. Do not add a prototype Daily-only item silently to the 79-item catalog.
