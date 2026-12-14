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

## Little Coo V1 — owner-approved artwork preservation (2026-12-13)
Owner approved the simplified forest-green-outline artwork after comparison with original Fox, Owl, Robin and Honeybee. Final neutral portrait, twelve expressions and three gift emblems approved. Prepared archive reported 34 files, 3,273,493 bytes, expected SHA-256 fbc232dfe7645c870b8729cf91eff7e85488aa54c2f1b69e0ed3f9f1d5195249. Drive upload accepted: https://drive.google.com/file/d/1kdEwn8_e0-H7Z67_-uWuKsw1ytKe5_SD/view?usp=drivesdk. Uploaded bytes have not yet been independently downloaded and checked against receipt; GitHub binary transfer pending. Preserve source artwork, no regeneration. Hub main observed d37958848dd8c30e99eaff4b1d2aa7333cd3f4da; full delta review pending. Campaign remains inactive. Next verify archive bytes, transfer approved assets, integrate gift-only IDs, atomic save and native Settings UI; no public release changes.


## Owner-approved visibility rule (December 14, 2026)
Settings redemption is always discoverable. Gifts album appears only when at least one gift is owned; only owned gifts are displayed. No locked silhouettes, undiscovered counts or ordinary Collection completion denominator changes. Explicit restore may remove ownership and hide the album again. Keep campaign inactive until native acceptance. Runtime assets committed at 7e917a0; renderer at 6f0f565. Legacy room appearance uses safe fallback until capability negotiation is accepted.

## Owner decision — itch.io supporter pilot (2026-12-14)
A Little Coo is the first experimental supporter pack, dedicated to the owner's wife, who receives the code directly at no charge. Other players may obtain the same shareable offline code through optional paid support on itch.io. Owner explicitly accepts sharing; no DRM, accounts, unique-code service, expiration, competitive advantage or purchase verification. This is optional cosmetic support, not a paid gameplay entitlement. Proposed delivery: individually priced bonus download containing redemption instructions; price remains undecided. Keep base game access independent and do not require limited-quantity rewards. Official reference: https://itch.io/docs/creators/pricing and https://itch.io/docs/creators/exclusive-content. Do not publish or sell before the compatible build and redemption lifecycle are accepted; review other storefront rules independently before enabling paid external redemption there. No storefront mutation or activation authorized by this decision alone.


## Owner delivery decision — automated bonus download (2026-12-14)
Owner selected individually priced itch.io bonus download, $0.99 minimum, unlimited availability, instead of manually fulfilled Rewards. Preserve base game access. Deliver a gift card with approved art and instructions automatically through itch; no unique codes or new commerce infrastructure. Do not publish until acceptance and activation. Prior price-undecided and delivery-proposed wording is superseded. CI 49340320894 and 49342134375 completed successfully; actual targeted test execution and gift lifecycle acceptance remain separate. Full bundle test source 1dfdf9d. No storefront changes performed.

## Active continuation checkpoint — 2026-12-14
Supersedes the earlier implementation-next statements above; keep them as historical evidence.
- Branch: feat/beta5-longevity; reviewed source 1f8661a8672b1c0cd662cfd7bd41c8d1d2fcbc81.
- ESIP hub reviewed at cd02a42265313c2c5a5b8ce2f49210ba5f087d61. Compared against bf14a1bc8ba3eb7a05f35e1b8ac703c34620f2e0: nine commits ahead, changed-file inventory restricted to portfolio registry and website/devlog automation; no gift monetization or itch guide changes. No shared standards amendment required for product-local QA.
- Verified integrated workflow runs: 49351786476 (hidden Gifts album), 49352372929 (local persistence), 49355221806 (portable backup, including equipped gift appearance correction 699ecaf), 49357821090 (multiplayer socket acceptance), 49358647958 (synthetic receipt native storage transaction, repeat/no-write and failed-write).
- Pending at checkpoint: 49359139551 (Settings inactive code), 49360216118 (named pack grouping), 49360796935 (19 required native captures including six gift states). Latest capture artifact list empty at review; do not claim visual acceptance.
- Gift code remains inactive. Production success through Settings is not yet accepted. Synthetic native receipt is not proof of production catalog redemption. Physical mixed-version APK testing remains outstanding.
- Compatibility limitation to resolve: combined capability advertisement is not recognized by historical hosts that compare hello.text exactly to profile-summary-v1. Verify acceptable downgrade or design an explicit compatible negotiation; do not claim legacy profile exchange in both directions.
- Next: reconcile CI and inspect actual capture pixels; address failures and any presentation defects; update inactive-code assertions when activating; test successful Settings redemption, repeat, restart, and backup. Preserve Beta 4.1 and defer public storefront changes until approved compatible release. Prepare approved-art supporter card only after acceptance; $0.99 individually priced bonus download, no unique-code infrastructure.

## LONG-04R — Owner-approved supporter card preserved (2026-12-14)
Owner approved native visual presentation and the final A Little Coo supporter PDF. Production campaign PIGEONLOVE active only on feat/beta5-longevity (dac41b4); final Settings, restart, repeat and Collection regression committed through 7131fe4. Prior integrated visual and legacy profile compatibility run 49385428330 passed all 19 captures; owner approved visual evidence. Settings capture improved to include redeem button. Emblem naming retry 49385810988 passed after external Maven HTTP429. Production campaign run 49395219514 still in progress at checkpoint; do not claim production acceptance yet. Approved PDF privately archived in Drive: https://drive.google.com/file/d/1eqYHm0mXEcXSw_d2ubhDFfsHmdKlmK86/view ; 914892 bytes, SHA256 2503e523363f9796345d18d85fb795fecfa61ce263c9a0e6755fcd120068bcfd matches local bytes and Drive metadata. Original artwork archive SHA256 fbc232dfe7645c870b8729cf91eff7e85488aa54c2f1b69e0ed3f9f1d5195249. Keep approved PDF unchanged. No storefront mutation; $0.99 automatic bonus download only after compatible release. Next reconcile final campaign CI, retain evidence, close LONG-04R, reconcile LONG-03 activation/annual rewards and outstanding LONG-02 Android acceptance before Beta5 release candidate. Physical mixed-version APK verification still open. Beta4.1 remains protected.

## LONG-04R — Integrated campaign acceptance (2026-12-14)
Run 49395219514 job 152029845372 completed successfully at source 7131fe4. Owner-approved artwork and PDF preserved; production gift campaign enabled on development branch only. Public release, physical mixed-version testing and storefront publication remain separate. Next LONG-03F: verify Android Daily golden fixtures, annual reward lifecycle, legacy resume and ledger performance. Proposed common activation 2027-01-01 conditional on release readiness; not selected in source. Hub observed 35ae3fc79f4c1a4591aa4ed0155d9fac468cb008, compared with cd02a422: registry/branding/website changes, no gift standards changes.
