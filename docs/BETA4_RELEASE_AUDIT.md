# Beta 4 release audit — evidence register
2026-12-01. Runtime checkpoint 8fbee0061c054805a399b1f8e3f20acf9fd9d6cc; previous owner APK source 92d4178, not latest polish. GO audit/preparation, HOLD public release.

## AUDIT-01 scope
Compared accepted Beta3 b61d46477c0d8e9a8ac38be349594153393f6d7f to runtime checkpoint (121 commits). Inspected compare runtime file list, GameViewModel/Cosmetics/Gradle patches, current ExperimentalMediumSupply.kt and CompanionEmotes.kt, BETA4_DIFFICULTY_BASELINE.md and BETA4_COMPANION_EXPRESSIONS.md. This is bounded source reconciliation, not exhaustive correctness proof. B4-00 archive outstanding; B4-01 implemented new Solo Medium only; B4-02 header and B4-03 albums implemented and earlier physical screenshots; B4-04 five packs/60 expressions, prior visual acceptance; B4-05 existing rewards/names retained, optional expansion deferred; B4-06 existing Coach plus polish, deeper gameplay audit pending; B4-07 native accessibility and prior core checks, physical LAN/tablet pending; B4-08 earlier signed candidate passed, polished exact package and upgrade pending.

| Finding | Severity | Disposition/evidence |
|---|---|---|
| AUD-01 packaged companion coverage only 12 Fox hashes | Verification gap | Extend production audit to 5 packs x12; require receipt and successful run before final acceptance. |
| AUD-02 historical Medium records not strictly comparable | Disclosure | Preserve records; release notes explicitly describe new Solo-only calibration. No retroactive regrading. |
| AUD-03 emote history renders sender current companion | Accepted design limitation | Stable IDs, fallback Fox, no protocol change. No per-message historical appearance claim. |
| AUD-04 polished exact candidate not signed/retested | Release gate | Prior owner artifact 15458683539 is pre-polish. Verify new package, actual upgrade from owner-installed Beta4 as well as Beta3; plan monotonic version code for distributed correction. |
| AUD-05 updated visual captures | Open | 15497132040 metadata only; inspect before closure. |
| AUD-06 archive expiry | Open | Preserve exact Beta3 and Beta4 owner APK and receipts durably; no archive preservation claim. |

## Remaining workstreams
AUDIT-02 gameplay/progression; AUDIT-03 reliability/data/LAN; AUDIT-04 product/accessibility/performance/assets; AUDIT-05 Amazon Scout and current requirements, Fire testing, rights/privacy/labels, LAT; AUDIT-06 itch listing and distribution; AUDIT-07 exact final candidate and explicit owner approval. Reuse verified evidence rather than repeating unrelated tests. Beta5 hybrid Daily and optional gifts/redeem codes, Expert, router-free play, advanced Coach expansions deferred; no unapproved scope changes.

## Evidence
Latest native integrated 46666133914 and cumulative 46666134163 passed at 8fbee00. Earlier owner physical update retained progress, screenshot observations only; functional audio, multiplayer and final Home retest remain open. No store upload/publication authorized.
