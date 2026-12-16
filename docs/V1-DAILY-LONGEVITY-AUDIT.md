# V1-RC-06E — Daily longevity audit

Reviewed DailySchedule, DailyChallenge, DailyCollection, DailyJournal, DailyRewards and their existing regressions. Activation 2027-01-01; deterministic SHA-256 date/attempt seeds; Wednesday Medium, Saturday Hard, other days Easy. Saved sessions retain version; only today's unsaved puzzle can be opened. Annual slots recur across years, same-day canonical Hybrid completion required, assistance allowed, leap day excluded from 365 slots. No online service required. Completed board review limited to 31 days; unfinished sessions preserved up to 128; durable results separate.

Existing tests cover golden boards through 2036, all 366 reward-count boundaries, late/legacy rejection, leap year, duplicate and permanent ownership. Added missed-three-slots cross-year recovery test and ownership integration. No runtime changes.

Important residual risk: Hard generator has 1600 attempts and explicitly errors on exhaustion, not guaranteed indefinite availability. Existing opt-in decadeCandidateAudit generates and checks 3653 dates (including duplicate IDs, logical grade, uniqueness and determinism); normal JVM gate skips its body unless GRIDMATES_DAILY_V2_AUDIT=1. Golden fixtures are not proof of every future date. Need inspect prior full-decade evidence and rerun if generator dependencies changed; physical latency and failure UX remain open. No release authorization. Prior quality49706814330 running at inspection; avoid repeatedly superseding CI before results are available.

## RC07G exact-source decade acceptance
1f20416 run49734939408 passed, 3653 unique scheduled puzzles (2609 Easy,522 Medium,522 Hard), zero generation failures. p95/max microseconds Easy720/4033 Medium5544/14187 Hard152954/390879. Artifact16970030792 size713476 provider SHA256 67b5118ed8c81010f87be088578064528979fcb1f08aa1d0ab79703706834033. Logs reviewed; CSV not independently extracted. Physical timing remains open.
