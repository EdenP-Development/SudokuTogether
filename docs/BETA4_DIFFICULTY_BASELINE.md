# B4-DIFF-01B — Raw puzzle baseline results
2026-11-28 local / 2026-11-29 UTC. Source 6d4d7d465c2c3381eff7bded1cc52edb9bc90349; run 46209747351 job 141180557712 all steps success. Artifact 15288854513, 42108 bytes, ZIP SHA256 08f5690eea041aa44b1e9fd9682c541cc9d8a6e6f6257fe59045ee4e537ebd96 expires 2026-12-13T01:10:08Z. Logs parsed independently: 1002 rows, 334 seeds 10001–10334 per floor, workflow validated distinct floor/seed and unique solutions. Archive not independently downloaded/rehashed.
| Floor | Easy | Medium | Hard | Beyond |
|---|---:|---:|---:|---:|
|36|330|2|0|2|
|29|266|18|2|48|
|24|168|51|9|106|
Exact target matches 330/334 (98.8%), 18/334 (5.4%), 9/334 (2.7%). Raw sample, not actual supplier attempts or phone timing. Matched Easy: 36 clues, 45 placements, zero eliminations, 277 naked-single-only, 53 hidden-single highest. Matched Medium: 29 clues, 52 placements, 1–6 elimination steps, upper middle 2, all locked candidate highest. Matched Hard: 24–28 clues, 53–57 placements, 3–12 eliminations, median 7, all naked pair highest. Example Medium seed10242 floor29 six locked steps; Hard seed10095 floor24 twelve eliminations. No observed advanced-technique misclassification among these matched samples; source limitation remains. Beyond means supported trace did not finish, not invalid.
Hypothesis: Medium requires elimination technique even for casual players; explore challenging singles-only and gentle locked-candidate bands. Need actual supplier sample, bottleneck analysis and playtest; no arbitrary thresholds adopted. No production changes.

## B4-DIFF-01C — Accepted supplier results
Run 46211278732 job 141185332984 SUCCESS at 4685a710db5a18637fe5ab94c6a9d429c2ea383b. Artifact 15289482878 (19009 bytes, ZIP digest ce2fd4353ef7952b194e1d6758309d218b2b6572639b8a92922dcfdb41408d6e; expires 2026-12-13T01:28:47Z); metadata checked, archive not rehashed. Parsed all 300 job-log rows. All 100 requests per tier succeeded and trace replay passed. Deterministic Random(82417+grade.ordinal), recent ID retention enabled.
| Metric | Easy | Medium | Hard |
|---|---:|---:|---:|
| mean attempts | 1.01 | 21.87 | 38.02 |
| max attempts | 2 | 102 | 158 |
| median duration us | 2366 | 22137 | 40843 |
| p90 duration us | 4655 | 67117 | 211635 |
| mean available singles (mean per puzzle) | 11.7902 | 5.9790 | 5.6001 |
| mean one-single states | 1 | 3.93 | 5.27 |
| mean zero-single states / elimination steps | 0 | 2.18 | 5.78 |
| max consecutive eliminations | 0 | 7 | 12 |
| clue range | 36 | 29 | 24–27 |
Findings: Medium roughly halves available singles vs Easy; Hard has more elimination bottlenecks, but mean singles similar to Medium. Terminal one-single state included. Zero-single states are measured per solver iteration, not distinct human stuck episodes. Measurements depend on deterministic trace and solver-maintained candidates; not human time or calibrated perception. CI timing not phone latency. No production change. Next experimental audit of raw singles-only at intermediate clue floors with same trace metrics, then compare limited locked-candidate alternatives. Preserve existing tier IDs, saves, Daily, scoring and signing.

## B4-DIFF-02A/B — Experimental bands and isolated supplier
Run 46216913551 job 141202982450 SUCCESS at 16e8f6c. Parsed 1200 rows; 300 paired seeds per floor. Artifact 15291973210 digest 9cae91fdf76f875d7b8f1b75984f5ef99d16af2025c20709b82774d24fe9bf64, expires Dec13 UTC; metadata only.
|Floor|Relaxed|Challenging|Low-choice|Light locked|Sustained locked|Pairs|Unsolved|
|---|---:|---:|---:|---:|---:|---:|---:|
|34|247|41|3|1|1|0|7|
|32|201|78|2|1|3|2|13|
|30|136|116|9|1|7|2|29|
|29|100|134|17|0|11|3|35|
Choose experimental Medium floor30, singles-only with mean available singles 6–9 inclusive; 116/300 observed yield. Light locked only 3/1200; defer. Isolated ExperimentalMediumSupply 3f279e7, tests 4ed6d1f for known candidate, repeat rejection, 100 independent requests. Not wired into UI, Daily, multiplayer or production selection. Core verification pending. Next verify tests then offer isolated playable comparison with explicit rating metadata/record handling, no public release or save changes. Thresholds provisional, no human validation.
