## B4-MP-02B — Versus active-race portrait header
Active race now uses two 48dp tappable equipped portraits, centered VS, existing aggregate fill counts and progress bars. Full names and current race counts appear in dialogs; no new network fields or opponent cell information. Waiting seat disabled; existing phase, reconnect and completed results retained. Updated native tests for profile names, board geometry, large text and role reversal. Source committed; compile/native execution pending, including remaining test consumers of legacy labels. Next unify identity dialogs and inspect profile/save/protocol models.

## B4-MP-01B/02A — Co-op portrait-first implementation
Replaced below-board duplicate identity strip and normal stacked status with existing partner portrait (48dp control) beside shared progress; tap opens session-keyed profile dialog with actual equipped portrait/name/presence, no new protocol or fake stats. Waiting placeholder disabled; attention wording remains visible; reconnect paths retained. Wide rail uses same component. Added native dialog/board-bounds test. Source-only, compile/native tests pending; check legacy assertions and narrow/large-text geometry before acceptance. Next compact Versus header and shared profile model.

# Beta 4 multiplayer cohesion — execution checklist
Baseline: owner accepted signed build34, retained unchanged; branch feat/beta4-calibration reopened by owner. No public release until revised candidate accepted.

- B4-MP-01 IN PROGRESS: compact header; first source change moves shared board style into Game details and removes forced two-line Co-op status. Existing reconnect and race semantics preserved. UI regression updated; execution pending.
- B4-MP-02: portrait-first identity: Co-op partner icon; Versus both equipped portraits with centered VS and compact race progress; tap to inspect overlay without resizing board. Replace redundant identity strip only after verification.
- B4-MP-03/04: optional bounded peer profile summary from existing statistics/unlocks, featured earned achievements (up to three); self-reported, no remote entitlement grants; legacy compatibility, validation and save migration first.
- B4-MP-05: measure board/control geometry at phone, Fire, landscape and large text; never shrink targets or hide reconnect.
- B4-MP-06: stable Quick Chat bottom sheet, independently scrolling history/picker, compact categories, actual illustrated emotes, preset-only, mute retained.
- B4-MP-06A/B: floating incoming preview with no reserved height/reflow; gentle synthesized ding only for genuinely new incoming message/emote while chat closed and SFX/communication enabled; cooldown, no replay/self notification; unread retained.
- B4-MP-07: integrated native/core, mixed-version protocol, saved progress, physical phone/Fire, exact signed upgrade candidate >34, overall product/store audits and privacy/rights closure before public release. Beta5 hybrid Daily unchanged.

Fire7 12th generation: owner supplied physical launch and Co-op matching board/appearance evidence; intentional disconnect for screenshot explained by owner; received preset and expression seen in phone captures. Full offline, persistence, audio, reconnect, sustained play and Versus acceptance pending. No new build or test run in this checkpoint.
