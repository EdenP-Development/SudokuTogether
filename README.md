# GridMates: Sudoku

## B4-CLOSE-07 — Current maintenance baseline (2026-12-05)

**Start here: main.** PR #128 merged at d7fe94464bcf08793682dcbc0925f0d408bf4abd after all three final reviewed-head checks passed (core JVM, unsigned Android compile/unit/lint, API36 Versus instrumentation). Main vs reviewed head 9dc662f had zero changed files. Post-merge unsigned check run 47591048961 in progress at inspection; do not claim pass until rechecked. Legacy original-key build jobs disabled on current baseline; manual certificate-only verification retained. No new signed APK, branch deletion, credential or storefront change.

Beta4 Make It Yours Build35 remains frozen at source 3a4cc4f1f76956a8614cc41e09050dd4b4a077e2, APK SHA256 99dcd2c59c5712b06a24ed312af7c85ff587d54cfe5a2f8f0739858f94c88f39. Owner-confirmed itch publication Dec5; exact public download/devlog verification open. Amazon review pending. Original signed ZIP/audit and approved artwork preserved per prior receipts. Outstanding notice/physical/signer recovery evidence remains open, not waived.

Maintenance direction: respond to concrete defects and marketplace feedback; no speculative Beta5 work. Owner-reported startup music restart tracked in https://github.com/EdenP-Development/SudokuTogether/issues/129, deferred for reproduction; no diagnosis or patch yet. Continue from main, use short scoped branches for future changes. Read hub APP_REGISTRY.json and current shared standards. Historical notes below are evidence, not active instructions. Next: verify post-merge CI and fresh storefront evidence when available; Amazon outcome separately. No owner action requested in this checkpoint.

## Current checkpoint — Beta 4 release / maintenance (2026-12-05)

Beta 4 — Make It Yours, signed Build35 (1.0.0-beta.4), owner-accepted and owner-reported published on itch.io Dec5. Amazon submitted Dec5, review pending; estimated go-live is not approval. Frozen runtime source 3a4cc4f1f76956a8614cc41e09050dd4b4a077e2; APK SHA256 99dcd2c59c5712b06a24ed312af7c85ff587d54cfe5a2f8f0739858f94c88f39; signed run 47299058940. Original signed ZIP/audit independently recovered from Drive per hub recovery receipt; approved devlog PNG archived in Git and Drive. Public page recheck Dec5 returned Nov29 Beta3 snapshot; new devlog, download bytes and Sound disclosure unverified. No claim of failed publication or clearance of outstanding component notices, physical matrix or independent signer custody. See [release draft and evidence](docs/BETA4_ITCH_RELEASE_DRAFT.md) and [authoritative handoff](docs/PROJECT_HANDOFF.md). Public game: https://sir-spudacus.itch.io/gridmates-sudoku .

Next: B4-ITCH-08 remains verification-open; verify fresh listing/devlog and exact APK, then reconcile remaining release evidence. Preserve frozen build; proposed feedback-driven maintenance, prioritize actual save/security/crash or gameplay defects and Amazon review response. No Beta5 implementation, pricing change, rebuild, source promotion or storefront mutation in this checkpoint. Historical sections below are not current instructions.

## AUD-08 owner acceptance — 2026-11-25

Audio Review 4 runtime c9ae4e6f8614eddd02f3f2d30af88e86c985eed2: quality gate 45704796002 and preview 45704795724 PASS; artifact 15065366071 (58,119,487 bytes archive, expires 2026-12-09T21:32:27Z). Owner reports “Everything checks out. Closing, opening, persistent, automatic start up”. Accept general handset audio review and explicitly reported closure/relaunch, persistence and automatic startup. Earlier owner reports verified audible music/effects and haptics. No separately itemized confirmation of revised erase vs number, Final Piece intro, completion cue, interruptions, or full device matrix; do not claim independently diagnosed source issue or exhaustive QA. Retain those as targeted regression checks, not a reason to expand feature scope absent reproducible defects. Freeze audio feature scope for Beta 3; advance production promotion audit, preserve original assets, existing package/signing/save identity, and verify actual signed higher-version upgrade. Music remains preview-only until production integration. Canonical hub library and final audio handoff remain pending. No public release authorized.


## Current authoritative checkpoint — 2026-11-25 (supersedes older handoffs)

Active branch: feat/beta3-foundation. Runtime checkpoint c9ae4e6f8614eddd02f3f2d30af88e86c985eed2. Audio Review 3 source 35045b3: quality gate 45695566392 and preview 45695566381 PASS, artifact 15061545957 (58,119,127 bytes archive, expires 2026-12-09T20:33:40Z). Audio Review 4 gate 45704796002 and preview 45704795724 were in progress at this checkpoint; do not mark passed without fresh read. JVM/lint/build and compiled instrumentation are not executed handset tests.

Owner verified bundled music, Music Corner, closing app stops music, haptics, and audible puzzle sounds after enabling the switch. Review 3 feedback: much better overall, number and erase perceptually similar. Review 4 preserves 85ms number and revises erase to 240ms two-stroke friction; pending listening. Owner requested music and puzzle sounds default on, music volume 50%, independent effects volume (chosen 50% default), clear Puzzle sounds label and test buttons. Explicit saved preferences preserved. Automatic music after silent startup and last bundled track identity persistence implemented, still require owner retest; The Final Piece introduction restart/skip not independently diagnosed or accepted. No exact playback timestamp resume. See docs/BETA3_AUDIO_REVIEW_CHECKLIST.md.

Six AAC working copies archived in 20-part verified transfer at 90705a9; extraction script and APK checksum gates. Original source masters and canonical shared hub archive remain pending; source-track rights/provenance must be reviewed before distribution. Music packaging and Music Corner are isolated debug preview only, not production promotion. Next: verify Review 4, resolve CI/physical audio issues, audit and promote production audio, signed higher-version upgrade and portfolio handoff. Sudoku is owner-designated audio pilot; final hub prompt after acceptance, not yet a finalized shared audio standard. Codex review quota does not block regular CI.

Amazon: owner reports Spudacus account review and Sudoku storefront metadata configured. B3-AMZ is a limited storefront publishing rehearsal for Google Play, not an ongoing parity commitment. Amazon re-signing accepted in principle; document cross-store limitations, preserve existing itch package/key, no destructive migration. Fire/tablet, privacy, audience/chat, permanent privacy URL, icons/screenshots and LAT gates remain open. See docs/BETA3_AMAZON_READINESS.md. Google Play is long-term priority, separate future signing strategy and approval. No LAT, store submission or publication authorized.

Public itch Beta2 remains versionCode 31 / 1.0.0-beta.2, package com.playereden.gridmates.sudoku.beta, certificate SHA-256 9d7b30b2b5dccaa4b87843fdff6f2d836d6207ea64b726ef837730572a04cf3d. Preserve existing signing material, saves, 85 cosmetics/47 achievements, and stable identifiers. Actual signed higher-version upgrade, physical multiplayer and broader responsive/accessibility review remain open. No production release changes in this checkpoint.


## Active handoff — 2026-11-24: habitat artwork review

Resume on feat/beta3-foundation. B3-001 and B3-003/004 implemented; unsigned quality gates 45519754181 and 45527791591 completed successfully (core/Android JVM tests, instrumentation compilation, lint, debug assembly; not emulator execution). B3-002 fox launcher artwork and B3-005 new environments generated, but image binaries not committed or integrated. Existing Woodland scene remains unchanged. Owner responded positively to the habitat set. Ocean has two generated candidates (reef/shipwreck and reef/shipwreck/treasure chest); choose final after comparing actual banner crop, do not silently assume a selection. Garden: sunlit cottage garden with rose arch, flowers and path. Farm: red barn, windmill, fence and golden fields. Small environmental creatures are decorative, not equipped companions; verify composition and readability with overlays. Preserve exact masters, no text baked in, left text space and right companion space. Next: resolve binary transfer/archive, create runtime exports, test crops, map resources with safe fallback, integrate approved launcher with adaptive mask checks, then produce isolated visual QA build. If binary transfer blocked, continue targeted gameplay layout work rather than regenerate approved artwork. No production APK change. Physical multiplayer evidence and outstanding release housekeeping remain in foundation audit. Older handoffs below are historical.


## Active Beta 3 roadmap — 2026-11-24

Owner approved the Beta 3 direction and requested a living roadmap. Read [Beta 3 roadmap](docs/BETA3_ROADMAP.md) and [progress checkpoint](docs/BETA3_PROGRESS.md) first. **Next: B3-00 foundation audit**, not implementation yet. Current branch feat/beta2-permanent-identity-staging; preserve accepted Beta 2 source and signing identity. Establish reviewed Beta 3 branch after inspecting main/PR state. Roadmap status and acceptance evidence must be maintained across chats. Existing branding/release records below remain historical evidence. No fresh audit, build, CI or runtime changes in this planning checkpoint.


## Final branding handoff — 2026-11-24

Beta 2 is owner-reported published. Storefront, devlog and evergreen promo designs completed in conversation. Owner selected the first text-free fox/grid icon (plain forest background) for itch favicon and the second (leaf accents) for future Beta 3 Android launcher icon. Retain full fox emblem with title for promotional branding. Do not change the accepted Beta 2 APK. Actual upload of all optional metadata images not individually verified. Android adaptive icon masks, small-size readability and launcher implementation are pending Beta 3. Keep project name and signing identity unchanged.

Evergreen social image: phone/woodland composition, no version/counts; UI is an illustrated approximation, not evidence. Wide cover: woodland group with core features, 21:9. Logo: horizontal fox/grid wordmark, transparent PNG intended; verify alpha and contrast on light/dark backgrounds. Favicon: square plain-background fox/grid. Devlog cover only: Beta 2, 85 cosmetics, 47 achievements. Do not regenerate approved designs simply because a chat changes. See docs/ITCH_PROMO_ASSETS.md and shared hub ITCH_PUBLISHING_GUIDE.md. Actual image binaries must be archived separately; this checkpoint documents selections, not an assertion that binaries are in Git.

NEXT: Beta 3 planning and implementation; optional public download verification, durable APK/art archive and reviewed source promotion remain housekeeping. No new Beta 2 build or storefront redesign required. Public listing and devlog URLs in preceding checkpoint. Keep spouse migration and physical multiplayer deferrals recorded. 


## Current handoff — November 24, 2026: Beta 2 published (owner reported)

Owner uploaded GridMates-Sudoku-Beta2.apk, hid but retained legacy Beta 1, saved evergreen description/install instructions, replaced cover, added promotional panels, and published the personal short devlog with AI-assisted programming/art disclosure. Public URLs: https://sir-spudacus.itch.io/gridmates-sudoku and https://sir-spudacus.itch.io/gridmates-sudoku/devlog/1804670/gridmates-sudoku-beta-2-growing-our-little-puzzle-game . Recheck on Nov 24 returned cached Beta 1 listing and devlog cache miss; public bytes/layout still not independently verified. Owner publication is not a pending permission request. Candidate code 31, version 1.0.0-beta.2, source c59bdf6860f7ff3ea0e01e28fe63643a7ac5342c, CI 45487842212. No rebuild necessary. Keep exact accepted APK and key backup; durable release archive and source promotion still pending.

NEXT: optional itch Metadata > Promo images: evergreen social image (suggested 1200x630), square favicon using actual app icon, 21:9 wide cover for special homepage featuring (suggested 1680x720), horizontal transparent PNG logo readable on light and dark backgrounds. No Beta numbers in these. Devlog art is version-specific. Use actual cropped screenshots for factual UI (AI-rendered recreations are promotional illustrations, not raw evidence). Owner prefers one task at a time. No changes to itch performed by assistant. After optional promo polish, resume Beta 3: advanced Coach, cohesive art and new collections, personalized habitat polish, success feedback styling, accessibility, game feel, and multiplayer feedback. No premature Google Play work.

Canonical shared hub: https://github.com/EdenP-Development/Eden-Development-Standards . Active branch remains feat/beta2-permanent-identity-staging until reviewed source promotion. Historical checkpoints below superseded where inconsistent.


## Beta 2 publication — 2026-11-24 (owner reported)

Owner reports upload of clean GridMates-Sudoku-Beta2.apk, evergreen listing and installation instructions, new evergreen woodland cover, promotional panels and published Beta 2 devlog. Upload editor screenshots show success and Android selected; legacy Beta 1 retained but hidden. Public project: https://sir-spudacus.itch.io/gridmates-sudoku . Devlog: https://sir-spudacus.itch.io/gridmates-sudoku/devlog/1804670/gridmates-sudoku-beta-2-growing-our-little-puzzle-game . Public web retrieval still returns cached Beta 1 page and devlog fetch unavailable; actual public download checksum, current listing layout and devlog rendering not independently verified. No claim of fresh public verification. Accepted build remains source c59bdf6860f7ff3ea0e01e28fe63643a7ac5342c, CI 45487842212, package com.playereden.gridmates.sudoku.beta, code 31. Owner reported same-version reinstall and retained progress. Keep original backups and migration instructions. Next: verify live download, durable archive, reviewed source promotion, then Beta 3. Promotional illustrations are AI-assisted; use actual cropped original screenshots for factual UI evidence, not generated recreations. No private data committed.


## Release preparation checkpoint — 2026-11-24

Accepted candidate remains build 31 from c59bdf6860f7ff3ea0e01e28fe63643a7ac5342c. No gameplay rebuild requested. Owner reports same-version reinstall with retained progress; sufficient physical acceptance for beta preparation, not higher-version upgrade evidence. Final public announcement and migration guide in docs/BETA2_ITCH_RELEASE_DRAFT.md. Publication and durable archive still pending; no direct release-asset or itch publishing capability confirmed. Do not claim published. Keep legacy download and player backups. Next: owner publication decision/upload and record actual public release URL, then promote reviewed source and resume Beta 3. Independent owner key backup remains unconfirmed.


## Owner acceptance checkpoint — 2026-11-24

Owner reports signed Beta 2 APK installed over existing signed Beta 2 without uninstall and existing progress retained. This is physical same-version reinstall evidence, not a higher-version upgrade or independent cold-restart check. Earlier positive visual review and portable migration evidence remain valid. Beta 2 publication pending explicit approval; public itch.io remains Beta 1. Preserve legacy app and backup; do not regenerate signing key. Next: archive candidate and prepare publication. No private player data recorded.


## Latest release checkpoint — 2026-11-24 (signed Beta 2 candidate)

**Resume on `feat/beta2-permanent-identity-staging`.** Public itch.io remains Beta 1; no publication yet. Signed candidate source c59bdf6860f7ff3ea0e01e28fe63643a7ac5342c, [CI run 45487842212](https://github.com/EdenP-Development/SudokuTogether/actions/runs/45487842212), job 138777865597: all steps passed, including approved art gate, dedicated signer, core tests/release lint/assembly, package/version/certificate/permission checks and exact six artwork hashes resolved through the compiled Android resource table. [Candidate ZIP](https://github.com/EdenP-Development/SudokuTogether/actions/runs/45487842212/artifacts/14962779795), archive size 29144606 bytes, SHA-256 0dc6b20ac75db841f5b2fd407e4991111764301d6f9f28faead74c01afd9b432, expires 2026-12-08T21:12:14Z. This is archive metadata, not APK hash; independent downloaded-byte verification pending. Receipt inside artifact.

- New beta package com.playereden.gridmates.sudoku.beta, code 31, version 1.0.0-beta.2, certificate SHA-256 9d7b30b2b5dccaa4b87843fdff6f2d836d6207ea64b726ef837730572a04cf3d. Organization secrets verified; owner independent backup not confirmed. Do not regenerate signer. Legacy public package remains separate.
- Owner's signed-candidate phone screenshots show launch/home, intended dynamic equipped companion (explicitly liked and retained), approved Co-op Fox/Owl and Versus Bear/Rabbit, profile counts matching earlier restore, 47-achievement catalog and detailed assisted/unassisted statistics. Positive visual feedback; not a complete signed-candidate migration, cold restart, puzzle or two-phone test. Wife and additional two-phone tests deferred by owner. No personal screenshots or save contents committed.
- Scope frozen at 85 cosmetics / 47 achievements. Earlier 113 Android regression checks and 750-record portable rehearsal remain recorded below. Beta 3 backlog: success banner semantics, profile name wrapping, audit Farm companion wording and explore themed habitats, advanced Coach, collections and visual polish. No extra Beta 2 features.
- NEXT: independently verify candidate receipt/APK if accessible, confirm signed-candidate acceptance and same-beta-identity update continuity, prepare durable release archive and public migration instructions (keep legacy installed), obtain explicit publication approval and publish to itch.io. No automatic publication. Shared hub canonical URL https://github.com/EdenP-Development/Eden-Development-Standards. Owner directs, assistant handles technical work. Keep beta processes proportionate.

Earlier checkpoints retained below; this section supersedes conflicting status.


## Latest authoritative release checkpoint — 2026-11-24

Repository transferred to EdenP-Development/SudokuTogether; organization installation and read/write access verified. **Resume on `feat/beta2-permanent-identity-staging`**, not main or the older integrated review PR #126. Latest verified staging source d490fc32d7c4a381b07b4d542b6bd685e1824813. Public itch.io remains Beta 1. No signed Beta 2 APK published.

- Game scope frozen: 85 cosmetics, 47 achievements; 113 Android regression tests passed at ba620d247d10e9d4cbe7ecaeb0a4dc6819a69ff0. Owner physical Beta1 QA -> Beta2 reviewer backup restore matched visible counts and equipped portrait. 750-record automated portable migration passed; temporary signer install-over passed. Wife's individual and two-phone tests deferred by owner; not passed. Actual production migration/restart/full save comparison not yet verified.
- New itch.io beta package `com.playereden.gridmates.sudoku.beta`, versionCode 31, versionName 1.0.0-beta.2. Legacy public package/signature preserved, original key unresolved. Proposed future Play package com.playereden.gridmates.sudoku; no promised beta-to-Play progress migration. Existing QA unchanged.
- Dedicated beta signer SHA-256 `9d7b30b2b5dccaa4b87843fdff6f2d836d6207ea64b726ef837730572a04cf3d`; alias gridmates-sudoku-beta. Organization secrets GRIDMATES_SUDOKU_BETA_KEYSTORE_BASE64 and GRIDMATES_SUDOKU_BETA_KEYSTORE_PASSWORD restricted to this repository per owner setup. [Signing preflight PASSED](https://github.com/EdenP-Development/SudokuTogether/actions/runs/45479430913): matching cert and private-key proof. [Unsigned staging PASSED](https://github.com/EdenP-Development/SudokuTogether/actions/runs/45479430644): build/lint/package/permissions. Owner independent backup still unconfirmed; secrets are not recoverable backup.
- NEXT: implement dedicated fail-closed signed beta build (do not use legacy secrets), promote exact owner-approved artwork and verify art guard, verify signed APK package/version/cert/digest/permissions/non-debug status, test launch/restore/restart and future update continuity, obtain owner release acceptance, publish with one-time migration instructions. Never uninstall legacy before verifying transfer. See docs/BETA2_ITCH_RELEASE_DRAFT.md. No automatic publication. Minor notification/profile polish, expanded collections and advanced Coach deferred to Beta 3.
- Owner is design director; assistant handles engineering. Keep beta processes proportionate. Other projects must audit existing signers before generating anything; no reuse of Sudoku key across projects.
- Prior reviewer APK digest claims in older comments not independently substantiated by this checkpoint; use CI evidence, verify actual bytes before asserting exact APK hash. No private save data or credentials in GitHub.

Historical checkpoints below are retained for context, superseded by this section where inconsistent.


## Current Beta 2 checkpoint — November 24, 2026

**This section supersedes all historical checkpoints below.** Active draft [PR #126](https://github.com/PlayerEden/SudokuTogether/pull/126), branch `feat/beta2-integrated-rc3-review`. Last tested game source `ba620d247d10e9d4cbe7ecaeb0a4dc6819a69ff0`; subsequent test/documentation-only integration does not alter game runtime. Public itch.io remains Beta 1; Beta 2 is not published.

- 85 cosmetics (43 portraits, 12 Basic insignias, 11 boards, 10 inks, 9 fonts), 47 achievements. Approved Versus V9, Co-op V5, Solo/Home retained, five illustrated replacement portraits and Ocean art frozen. No new Beta 2 content.
- [Android regression](https://github.com/PlayerEden/SudokuTogether/actions/runs/45451955312) attempt 2: 113/113 passed, same source as first attempt's capture timeout. [Isolated reviewer archive](https://github.com/PlayerEden/SudokuTogether/actions/runs/45451955312/artifacts/14952310625), expires Dec 8; not a production update. ZIP digest e3d9cb58ff346681368b383e359100dea61f6591946e974870c65d6dbc3300cf. Independent latest APK hash check pending.
- [Install-over rehearsal](https://github.com/PlayerEden/SudokuTogether/actions/runs/45451955470) GREEN with temporary matching test signer, exact Beta1 source -> Beta2, not actual public signing continuity.
- [Portable migration rehearsal](https://github.com/PlayerEden/SudokuTogether/actions/runs/45464118951) GREEN: test-only commit `70cf8e186d5b07961b2e0cb7a9ec4ac8bc014e7d`, original Beta1 source 76cbfc149569938b97286f3efe4ad44e08c5934f and separate Beta2 reviewer package. Two instrumentation tests passed, 750 synthetic records, Solo/Daily, notes, Undo/hints, preferences, equipped cosmetics, retroactive medals (solo-750 earned, solo-1000 locked), destination identity and reopened save verified; old profile/settings byte-identical. Actual family save and published APK not tested. Tests integrated below scripts/portable-migration-fixtures and workflow; use manual workflow dispatch or dedicated staging branch. No production key generated.
- Owner deferred physical two-phone retest to public feedback/Beta3; not a passed check. Focused multiplayer source audit found unchanged HostServer, GuestClient, Protocol, SessionStore, RoomDiscovery, TransportTest; GameSession emoji fix and ViewModel round/input/error refinements. Trusted local Wi-Fi, unencrypted transport. Critical data-loss/security/broken functionality remains release-blocking.
- **BLOCKED: original production signing custody.** Package com.playereden.sudokutogether, Beta1 code30, intended Beta2 code31, cert SHA256 d362dab018a255ccb313582df1e3cf836246e7da1778a198eb1da03a7cfe7cd1. Last preflight missing original secrets. Never generate substitute for existing package; no uninstall/clear data. Original APK exposes public certificate only. Private original backup location unknown.
- Shared [Eden Development Standards](https://github.com/PlayerEden/Eden-Development-Standards): release, signing, backup, save and recovery rules and APP_REGISTRY.json. Owner-controlled encrypted vault and independent recovery copy still unverified. Keep keys/passwords out of Git, logs and chat.
- Preferred release: recover original key, certificate preflight, owner-authorized release art flag, inspect actual production APK and rehearse actual public install-over on backed-up noncritical data. Fallback only with owner approval: distinct permanent package and securely backed-up new signer, export/restore using Settings -> Progress, preserve original app until actual migration verified. Existing live room credentials not portable; destination player ID retained. No new identity or public release authorized.
- Next: check signing backup custody, verify latest reviewer APK receipt/hash, finish release variant permissions/art/ancestry checks and approved support/privacy/disclosure copy. Update current handoff and shared registry with evidence; no secrets. Beta3 advanced Coach, longer-term collectibles, further art and multiplayer feedback. See [release tracker #115](https://github.com/PlayerEden/SudokuTogether/issues/115) and [audit #127](https://github.com/PlayerEden/SudokuTogether/issues/127).

---



**Current development source — Woodland V5.1 (November 19, 2026):** [PR #92](https://github.com/PlayerEden/SudokuTogether/pull/92) is merged into `main`. The approved gamefront has unique Home/Solo, Co-op and Versus woodland illustrations, including a cleaned-up Versus race scene. [Android 16 visual review](https://github.com/PlayerEden/SudokuTogether/actions/runs/44633405848) passed 13/13 connected UI tests; the [main PR quality gate](https://github.com/PlayerEden/SudokuTogether/actions/runs/44633601301) passed. Full [art inventory, verification, and next steps](docs/WOODLAND_V51_CURRENT_BASELINE.md). **Public itch.io release is still Beta 1; source merge is not a published Beta 2 APK or safe production-signed upgrade.**

**Release status — November 17, 2026 (US Eastern):** **Beta 1 remains the public Android release on itch.io.** The `main` source is preparing Beta 2 (`1.0.0-beta.2`, versionCode **31**) with permanent earned-Collection ownership and consumer-facing polish. It has **not** been distributed as a public Beta 2 update. The first production signer check [blocked safely](https://github.com/PlayerEden/SudokuTogether/actions/runs/44214878784) because the original signing secrets are unavailable. [PR #71](https://github.com/PlayerEden/SudokuTogether/pull/71) additionally prevents automatic uploading of a release-candidate artifact from this public repository.

**What we have verified:** The original Beta 1 source and Beta 2 source passed an [Android install-over rehearsal](docs/BETA2_ACTUAL_APK_INSTALL_OVER_QA.md) with the **same temporary debug signer**, preserving Solo/Daily progress, notes, records, preferences and earned cosmetics. [Beta 2 UI QA](docs/BETA2_PLAYER_FACING_RELEASE_QA.md) also passed for About, restore information and installer-sharing eligibility. **These tests are not proof of a production-signed upgrade over the real itch.io Beta 1 APK.** To publish safely, recover the original key, verify the exact old and new APKs, and run an actual production-signed update and owner-phone review. Do not uninstall the existing game to bypass an Android signature mismatch.

**Latest safe phone review:** [Verified isolated Beta 2 owner-preview APK](https://github.com/PlayerEden/SudokuTogether/actions/runs/44219560802/artifacts/14390417112) (GitHub Actions run [44219560802](https://github.com/PlayerEden/SudokuTogether/actions/runs/44219560802) passed core/Android unit/lint, APK package/signature/checksum validation and Android 36 emulator install/launch). Launcher **Sudoku B2 Review**; separate app package `com.playereden.sudokutogether.qa.beta2owner` and separate saves. **It does not update public Beta 1 or earlier QA versions** and must not be published as the public itch.io APK. GitHub artifact retention ends Dec 2, 2026 UTC. [Full owner-preview handoff](CONTINUE_HERE.md).

**Player-facing release preparation:** [Unpublished Beta 2 changelog](docs/GRIDMATES_BETA2_CHANGELOG_DRAFT.md) · [Itch listing draft](docs/GRIDMATES_ITCH_BETA2_LISTING_DRAFT.md) · [Production signing gate](docs/BETA2_PRODUCTION_SIGNING_GATE.md) · [Current handoff](CONTINUE_HERE.md) · [Roadmap](docs/GRIDMATES_DELIVERY_PLAN.md).

The public Beta 1 APK was built from source [`76cbfc1`](https://github.com/PlayerEden/SudokuTogether/commit/76cbfc149569938b97286f3efe4ad44e08c5934f). Preview and QA apps use separate Android packages/data, and must not be described as compatible updates of public Beta 1. Existing players should use **Settings → Progress → Back up progress** before moving devices or applying a verified future public update.

---

## Development history (historical checkpoints, not current release status)

**Beta 1.1 quality work (November 16, 2026):** [PR #46](https://github.com/PlayerEden/SudokuTogether/pull/46) introduced a lightweight, secret-free, core-only [GitHub Actions test workflow](.github/workflows/sudoku-core-ci.yml) (path-filtered, 15-minute cap); its [first run passed](https://github.com/PlayerEden/SudokuTogether/actions/runs/43996910731). [PR #45](https://github.com/PlayerEden/SudokuTogether/pull/45) added solution-consistency checks for human grading and Coach; [its core test run also passed](https://github.com/PlayerEden/SudokuTogether/actions/runs/43997216944) and the test-only change was merged. The [Versus nickname/emoji UI improvement in PR #44](https://github.com/PlayerEden/SudokuTogether/pull/44) is now merged to `main`: its [API 36 Android instrumentation passed 5/5 tests](https://github.com/PlayerEden/SudokuTogether/actions/runs/43999395717), including names, large text and Versus results. [PR #47](https://github.com/PlayerEden/SudokuTogether/pull/47) also repaired Android SDK initialization in the three manual build/QA workflows. The [emoji-safe names and saved Versus-room restart checks in PR #48](https://github.com/PlayerEden/SudokuTogether/pull/48) were also merged after [a passing full core CI run](https://github.com/PlayerEden/SudokuTogether/actions/runs/44001131055). **Real-phone Beta 1.1 visual, install-over, Co-op and rematch tests are still pending.** The planned [owner phone playtest steps](docs/BETA_1_1_OWNER_PHONE_PLAYTEST.md) are available now. A separate [Beta 1.1 **Sudoku Preview** APK](https://github.com/PlayerEden/SudokuTogether/actions/runs/44003023663) is now available for side-by-side phone testing (package `com.playereden.sudokutogether.qa.preview`, **not** an update for existing QA saves). Its full core/Android unit/lint build and APK identity checks passed. The original QA install-over build is blocked because the repository does not have the original QA signing secret configured. The published itch.io production app and installed QA package remain Beta 1. Full checklist: [issue #43](https://github.com/PlayerEden/SudokuTogether/issues/43).

**v1 Beta 1** brings a consistent board progress count, shorter help with direct access to Coach practice, and Co-op solves on Profile. [Beta packages and publishing](docs/GRIDMATES_V1_BETA_RELEASE.md)

**v0.11D QA** adds both players' identities and progress to the Versus screen, reconnect feedback, and consistent bundled number styles. The signed update uses the installed Sudoku QA app's identity. [Repository audit and upgrade evidence](docs/V0.11D_INTEGRATION_AND_QA.md)

**v0.11M** adds a swipeable row for player icon sets in Collection. [Collection swipe and signed update QA](docs/V0.11M_COLLECTION_SWIPE_QA.md)

**v0.11L** adds four Garden portraits, three number colors, and the Rounded and Pencil fonts. Existing completed games count toward the new unlocks. [Garden collection and update QA](docs/V0.11L_GARDEN_COSMETICS_QA.md)

**v0.11K** brings a compact Profile card, available items above locked ones in Collection, board thumbnails, and a choice of number colors or fonts. [Profile and Collection QA](docs/V0.11K_PROFILE_COLLECTION_QA.md)

**v0.11I** adds six one-move lessons in Coach practice. Open **How to play → Coach practice** from Home. [Practice and signed upgrade evidence](docs/V0.11I_COACH_PRACTICE_QA.md)

**v0.11H** adds hidden-pair and X-Wing explanations, a direct return to the suggested square and an optional one-number reveal on a stalled board. [Coach and signed upgrade evidence](docs/V0.11H_COACH_DEPTH_QA.md)

**v0.11G** adds Coach proof steps and six Ocean portraits. [QA evidence](docs/V0.11G_COACH_OCEAN_QA.md) · [Delivery plan](docs/GRIDMATES_DELIVERY_PLAN.md)

**v0.11F** introduced shared Co-op themes, Versus finish summaries and a same-room rematch. [QA evidence](docs/V0.11F_LOCAL_MULTIPLAYER_QA.md)

**v0.11E** introduced Profile and Collection, portable progress backup, and the Android 16 build and signing path. [Candidate PR #33](https://github.com/PlayerEden/SudokuTogether/pull/33) · [QA evidence](docs/V0.11E_PROFILE_PROGRESS_QA.md)

## Earlier QA milestones

> **v0.11C rollback QA** introduced open nearby joining, optional remembered code protection and 12 earned Woodland portraits. [Native QA audit](docs/V0.11C_NEARBY_WOODLAND_QA.md) · [APK receipt](docs/V0.11C_DELIVERY_RECEIPT.md)

> **v0.11B rollback QA** on [feat/gridmates-coach-launcher](https://github.com/PlayerEden/SudokuTogether/tree/feat/gridmates-coach-launcher), stacked on v0.11A. Launcher **Sudoku**, full **GridMates: Sudoku** brand retained; explicit Solo/Daily entry checks with saved assistance. **103 JVM +46 API26 native cases passed**, lint0 errors/14 warnings, exact17→18 update verified. [QA audit](docs/V0.11B_COACH_LAUNCHER_QA.md) · [Delivery plan](docs/GRIDMATES_DELIVERY_PLAN.md) · [Recovery log](docs/V0.11B_RECOVERY_LOG.md). Main/development and earlier checkpoints remain unchanged.

[v0.11A GridMates identity and concise UI — draft PR26](https://github.com/PlayerEden/SudokuTogether/pull/26)

> **Earlier identity milestone: GridMates v0.11A**, on [`feat/gridmates-brand-copy`](https://github.com/PlayerEden/SudokuTogether/tree/feat/gridmates-brand-copy). [Brand/copy audit](docs/V0.11A_GRIDMATES_QA.md). The approved public name is GridMates: Sudoku; logo concepts remain provisional. The earlier v0.10D source is preserved below.

> **v0.11A QA:** version17 / `0.11.0-dev1-qa`; 87 JVM tests and 31 accepted API26 native cases passed, lint0 errors/20 warnings. The exact APK updated v0.10D while preserving the seeded profile, active puzzle/note, identity and preferences. [QA checkpoint](https://github.com/PlayerEden/SudokuTogether/tree/checkpoint/v0.11a-gridmates-qa-green). Two-phone/device release gates remain open.

> **Earlier v0.10D Visual QA**, stacked on the verified v0.10C source. [Visual QA audit](docs/V0.10D_VISUAL_QA.md)

> **Changes:** a cohesive native game theme and icon; immediate Solo Resume and Daily access; Play/Records/Collection/Settings navigation; cosmetic previews; framed grid, clearer controls, adaptive landscape/large-text layouts, improved results and Join keyboard flow. QA `0.10.0-dev4-qa`  / code16. The v0.10C save integrity work remains intact. 87 JVM tests and 42 API26 native cases passed; lint 0 errors/18 warnings. Both independent-review regressions are GREEN after observed RED fixtures. Physical two-phone testing remains deferred; this is not a Play release.

> **Historical notes below** document the original v0.1–v0.4 development stages, including test-status statements from those stages. They are preserved for traceability, not the current build status.

A native Android Sudoku game built for **solo, local Wi-Fi co-op, and head-to-head racing**. Co-op and versus use two phones: one hosts, the other joins on the same home Wi-Fi. Solo and local personal records work offline. A cloud account, internet rooms, and synced leaderboards are **not** included.

GridMates: Sudoku is the approved public name. The logo is provisional; see the [identity brief](docs/GRIDMATES_VISUAL_IDENTITY_BRIEF.md). The game uses its own implementation and original generated puzzles.

## v0.4 experimental: player badges and earned milestones

The stacked `feat/player-identity-v0.4` branch adds **six earned player emblems**, **nine achievements with progress**, compact opponent identity cards, and a post-game co-op summary showing each partner's *final filled entries*. Achievements derive from locally saved completed games; they are not verified by an online server. Player-selected emblems are now exchanged over protocol **v4** on matching Android `0.4.0-dev` APKs.

Players can enable **Classic number display** to show all entries in a uniform, readable style only on their own device. The cosmetic identity still belongs to the author in the underlying game state. This pass also repairs unread-chat counts while the chat sheet is open and expands local record retention to 10,000 finished games.

**Development status:** source and new test cases committed, with a static source pass that caught and fixed two missing Kotlin parentheses. The app has **not** been compiled, signed, or physically tested on two phones in this environment. [Detailed v0.4 handoff and QA](docs/V0.4_HANDOFF.md).

## v0.3 experimental: player identity and local chat

The stacked `feat/chat-cosmetics-v0.3` branch introduces an optional collapsible room chat for co-op and versus, with quick phrases and a 30-line memory-only chat history. It also adds earned number colors, local board backgrounds and built-in font choices under **My profile & records**.

In co-op, numbers written by each player carry that player's equipped color and number font. The starting clues stay neutral; undo restores the previous contributor's style. In versus, an opponent's equipped cosmetic set is visible as a small identity label, but their private solution entries remain hidden. Profile unlocks are earned from device-local saved achievements, not online accounts or a store.

**Status:** source and tests have been authored; compilation, Android tests, signing and two-phone acceptance are pending. Wi-Fi protocol **v3** and Android `0.3.0-dev` require both players to upgrade together. [Implementation and QA handoff](docs/V0.3_HANDOFF.md).

## v0.2 development branch: solo, versus, and player records

Branch: `feat/solo-profiles-race-v0.2` (based on the existing v0.1 co-op branch).

- **Solo:** Standard 9×9 Sudoku, pencil marks, erase, undo, running active-play timer, resume after leaving, and save-on-edit. Solo progress is stored separately from any hosted multiplayer room.
- **Versus:** host or join a same-Wi-Fi race; each phone gets the same starting clues on its own independent grid; the host accepts the first fully valid solution as the winner. Both players see fill counts, **never the opponent's values or notes**. Games pause if a phone leaves; host can create a fresh race, resume the room, or replace the rival.
- **Personal profile:** solved count, best solo time, accumulated solo solving time, head-to-head W/L/D, co-op completions and recent results. Records and a random local profile ID are persisted atomically on the device and duplicate completions are prevented.
- Existing v0.1 co-op remains the default `Host a puzzle` option, with `Host a versus race` offered separately.

**Development status:** Source and regression/smoke tests are committed, but the new Android build and two-phone v0.2 acceptance tests **have not yet run**. Do not treat this branch as a validated release APK. All v0.2 test phones must install the same updated APK because the LAN wire protocol advances to version 2. The Android versionCode is 2 (`0.2.0-dev`).

**No cloud sync yet:** local stats survive ordinary restarts and upgrades using the same package/signing key, but clearing app storage or uninstalling can erase them. Sync, sign-in, account recovery, and leaderboards require a separate secured service in a later milestone. See [v0.2 handoff](docs/V0.2_HANDOFF.md).

## First test version (v0.1 co-op baseline)

- Simultaneous shared entries and pencil marks.
- Nearby-room discovery, a six-digit room code, and manual IP/port fallback.
- Partner selection markers and shared conflict highlighting.
- Own-move undo that preserves a partner's subsequent edits.
- Automatic host saves, backup recovery, and credential-backed guest rejoining.
- Eight original Standard puzzles generated locally from bundled seeds.
- An in-app **Share APK** action to send the installed app using Android's sharing menu.

## Play on two phones

1. Install the same accepted QA APK on both Android phones (Android 8 or newer). If Sudoku is already installed, open the APK and choose **Update** to keep your progress.
2. Connect both phones to the same home Wi-Fi. Guest networks with device isolation can block connections.
3. Host a co-op puzzle or Versus race on one phone. On the other, choose **Join a game** and select the nearby room. Enter the displayed code if the host enabled **Require a code**.
4. If the room is missing from the list, enter the complete host address, including its port. Supply the code for a protected room.
5. Both people can enter numbers and shared notes freely. Starting clues stay fixed. Duplicate numbers are highlighted; wrong guesses do not end the game.
6. Keep both apps visible while playing. If either phone leaves the game, entries pause. Return to the apps, or use **Reconnect** and select the host's room again. The host can reopen **Resume your puzzle** after a restart.

Play multiplayer on a trusted home network. Optional room codes control who can join.

## Build

Install JDK 17, Android SDK Platform 36 and Build Tools 35.0.0. Set `ANDROID_HOME` to the SDK directory (or use an untracked `local.properties`).

```bash
./gradlew :core:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

For an update to the installed Sudoku QA app, follow the original-signer and increasing-version checks in the [QA update guide](docs/GRIDMATES_UPDATE_AND_SAVE_PREPARATION.md). The ordinary developer build above uses the local debug signer. The manual QA workflow builds the selected revision and verifies APK identity. The production signing workflow serves the separate production app. [Actions](https://github.com/PlayerEden/SudokuTogether/actions) · [Development notes](docs/DEVELOPMENT.md)

## Project records

- [Approved design](docs/superpowers/specs/2026-10-25-sudoku-together-design.md)
- [Implementation plan](docs/superpowers/plans/2026-10-25-local-coop-implementation.md)
- [Verification and device checklist](docs/TESTING.md)
- [Development and signing](docs/DEVELOPMENT.md)
