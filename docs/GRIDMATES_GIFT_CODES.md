# LONG-04R — Offline cosmetic gifts

## Owner-approved first pack
Owner requested a pigeon-themed redeem gift dedicated to his wife and approved the four-cosmetic bundle (pigeon portrait, pigeon emblem, feather emblem, heart emblem).

Candidate campaign: A Little Coo
Candidate code: PIGEONLOVE (case-insensitive, spaces/hyphens tolerated).
Names/code are implementation proposals, not separately owner-confirmed.

| Stable proposed ID | Display name | Type |
|---|---|---|
| gift_pigeon_friend | Little Coo | Companion portrait |
| gift_pigeon_emblem | Feathered Friend | Emblem |
| gift_soft_feather | Soft Feather | Emblem |
| gift_cozy_heart | With Love | Emblem |

Use a dedicated Gifts album and existing animal portrait/expression pipeline. No new chat emoji protocol or separate currency. Dedicated gift-only eligibility; ordinary progression must not grant these IDs. No annual reward bypass. Gift codes intentionally shareable, not secrets or entitlements. No accounts, servers, expiration or paid-content bypass. Atomic local ownership writes and backup/restore through existing ledgers. Unknown/duplicate codes leave progress unchanged. Legacy multiplayer safe fallback for new gift styles until compatibility verified.

Keep campaign inactive until all four assets, catalog, persistence, UI, and compatibility tests are ready. No public release changes.

## Evidence
Daily Collection corrected integrated run 49200149090 passed. CosmeticRedeem foundation 937a645 committed; production campaign map empty. Next add dedicated gift allowlist, tests, asset pipeline inventory, gift catalog and atomic Settings redemption.
