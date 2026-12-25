# V1-FUT-13 — Consolidated physical acceptance receipt
Prepared 2026-12-15; NOT EXECUTED. Supersedes overlapping historical owner checklists for V1 preparation only. No candidate signing or installation authorized. Source baseline 1aa09cf32c45e1210326afd361b4b92db0a9c9f1; documentation-only checkpoint. Hub c6beb1c unchanged.

## Identity and safe setup
Existing itch baseline: Build36 / 1.0.0-beta.4.1, package com.playereden.gridmates.sudoku.beta, source 631b28ff0665764648a83fb3fea04772449b0929, APK 58161969 bytes, SHA256 7d4f92695edb980e550d4e60c399fbe4ed4ccdfdd3fed4a3be2273cba33de906, certificate SHA256 9d7b30b2b5dccaa4b87843fdff6f2d836d6207ea64b726ef837730572a04cf3d. Hub records prior actual itch download match; no fresh retrieval here. Independent signer recovery and Build36 archive recovery remain open. Amazon store-delivered identity must be verified separately; owner-reported Fire update is historical, not V1 acceptance. Play package/signing selection remains open.
Before testing record exact candidate source, version, package, certificate, APK digest, device model/OS/API, date, orientation and font scale. Use complete cumulative build, noncritical seeded progress and separate backup. Never uninstall or clear sole save; no cross-store install-over assumption. Isolated QA is not production signer continuity. Do not distribute unsigned APK.

## Single consolidated session matrix
All rows NOT RUN for V1. Use phone and available Fire tablet, recording each applicable device separately. Where only one device is relevant mark other N/A with reason. P0/P1/P2 are proposed severity defaults; actual impact controls release disposition.
| ID | Priority | Scenario | Required observation |
| --- | --- | --- | --- |
| P01 | P0 | Actual Build36 install-over | Exact source and signer/version preflight; seeded identity, active Solo/Daily, notes, records, earned rewards, settings and saved room preserved; subsequent save/restart |
| P02 | P1 | Cold launch and offline | No account/network requirement, Home, music starts smoothly; background/foreground/lock and offline launch |
| P03 | P1 | Solo Easy/Medium/Hard and Coach | Start, enter, erase, notes, undo, checks/hints; valid proof, difficulty behavior, one completion record |
| P04 | P0 | Resume and storage | Leave active board, force-stop/reopen, verify cells/notes/elapsed/assistance; no destructive recovery |
| P05 | P1 | Daily and calendar | Today's puzzle, historical journal, completion once, annual ledger; use isolated clock/fixture for rollover only, restore device time |
| P06 | P1 | Rewards and cosmetics | Earn/equip valid items, lock unavailable items, archived milestone display, names and journal, persist restart |
| P07 | P1 | Little Coo gift | On synthetic non-owner profile redeem approved gift, display feedback, repeat idempotently, restart and find gift collection; retain exact failure stage |
| P08 | P0 | Backup and capacity | Export, preview/cancel, restore synthetic combined-capacity backup, retain destination identity, archive/Daily/rewards, subsequent restart; measure actual latency and bytes; no credentials in export |
| P09 | P1 | LAN Co-op | Two devices trusted Wi-Fi without internet if possible; discover, join/code, edits, notes, reconnect, chat/emotes, finish/rematch; record once |
| P10 | P1 | LAN Versus | Independent boards, outcome, reconnect/rematch, retained count label, earned rewards and profile compatibility; repeat with actual supported older release, both host directions |
| P11 | P1 | Accessibility/layout | Phone/tablet portrait/landscape, large text, TalkBack focus and semantics; no inaccessible critical controls |
| P12 | P1 | Sound and haptics | Six tracks, Music Corner, volume/off persistence, interruptions, no duplicate cues, no unwanted background playback |
| P13 | P1 | Stability | Sustained play, cold-launch and save/restore timings, responsiveness, observe thermal/battery; no invented performance threshold |
| P14 | P2 | Visual evidence | Actual Home, puzzle, Collection, Daily/Coach and settings; approved assets, readable layout, sanitized captures |
| P15 | P0 | Channel candidate acceptance | Exact signed artifact, permissions/dependencies/rights/privacy and actual prior-channel install-over; separate Play/Amazon delivery and signing checks; owner approval before publication |

### RC08L — Personal result sharing extension (NOT RUN)
For P03/P11/P14 on the cumulative candidate: finish Solo and Daily (assisted and unassisted), verify preview statistics and original result survive cancel; check 200% text and landscape access. In airplane mode generate the PNG and open the Android Sharesheet; send to a suitable installed local target or inspect the granted image without posting personal data. Verify correct 1080×1350 image, no puzzle digits or personal/room identifiers, no write grant and no unrelated files. Share/copy text explicitly, verify anonymous result and the exact public game page link; image has no link. Confirm no automatic share or network requirement; actual recipient handling may differ. Cancel/return and resume normal navigation. Record unavailable targets and tests as NOT RUN or justified N/A, not a pass. Do not share private test data or post publicly for this test. Multiplayer sharing stays deferred until real P09/P10 acceptance.

## Evidence entry
ID / PASS, FAIL, BLOCKED, NOT RUN or justified N/A / exact source and APK digest / package, version, certificate / device and OS / actual steps, expected and observed / timing where applicable / sanitized evidence / issue or fix commit / rerun status.
No critical security, data loss, rights or identity waiver. Other low-risk deferrals require explicit scoped owner disposition. Keep physical evidence distinct from automated results. No publication or sign-off from this template.

## Current CI
1aa09cf Android 49644520616 passed. Integrated 49644520617 and targeted 49644520834 running at inspection; no runtime acceptance claimed. Prior gift intermittency remains open. New combined-capacity test compiles but execution pending. Next inspect all exact-source test results and actual artifacts before preparing cumulative candidate. Separate actual signed upgrade from isolated owner QA.

## V1-FUT-14 — Automated reliability acceptance
Exact tested source 1aa09cf: Android49644520616 success; integrated49644520617 success (178 native tests, capture set validation passed, artifact16930752739, 6700415 bytes, SHA256 577bbacf87992dbb7761d08d360b485ed33cb22667432a28056a4b227195b33c); targeted49644520834 success (five Settings class executions and one combined capacity execution per fail-accumulating workflow, artifact16929412552,451618 bytes, SHA256 fc8d93690d346cd6ff184748c953fb35666b035b20fe6dcb051d9600275c0a97). Prior 2da2d5b Android49643005474/native49643005440 also passed. Provider logs/receipts inspected; individual XML, timing metrics and capture bytes not independently retrieved. No recurrence observed in targeted job; root cause unproven, physical gift acceptance retained. Combined synthetic 10000 records/40000 Daily/archived Solo pruning, reopen/export/restore passed; physical performance, worst-case payload and rollback at combined capacity remain open. Documentation-only successors do not alter tested runtime. Next recover exact artifacts, review candidate packaging/identity and release-channel requirements before cumulative physical QA. No signing/publication.


## RC08A isolated RC2 review
Build38, package com.playereden.gridmates.sudoku.qa.v1rc2, version 1.0.0-rc.2-qa; exact digest/certificate pending CI. Fresh installation side-by-side; use copied backup from RC1/public only, never clear existing game. P01 and P15 not satisfied by isolated RC2. All physical rows require actual observations; do not assume prior scoped RC1 pass applies.
