# Media3-first full-game acceptance — AUDIO-05

Scope: isolated Sudoku Media3 QA (.qa.media3game1), not public Beta4. Candidate source 4290c969f1401c7bcbc2bbba04703e47c15a6dc1; packaging run 48115686994. Do not install until exact candidate CI and artifact checks pass. Existing QA/public packages must not be uninstalled or cleared.

## Primary physical checks
Use same handset, output route, track Warm Puzzle Time and 50% volume. For each cold launch force-stop only this QA app; process restart is not necessarily cold hardware. Start with default Media3, no backend selection needed. Listen for first ten seconds of music and record audible gap independently of trace. Copy Music Corner trace after each run. Repeat normal launch three times if practical; one branding skip. Compare legacy only if needed to reproduce or resolve ambiguity.

| ID | Scenario | Expected |
| --- | --- | --- |
| A01 | Fresh install, normal launch | Single game launcher; actual game opens; Media3 selected; no audible interruption |
| A02 | Force-stop and relaunch twice | No audible interruption or unexpected start/release |
| A03 | Skip branding | Game readiness still gates activation; no unintended restart |
| A04 | Disable music, relaunch, enable manually | No music when disabled; manual activation works |
| A05 | Change tracks, adjust volume, stop/play | Correct track, volume and control behavior |
| A06 | Play Solo puzzle with SFX | Music and effects coexist; no unexpected interruption |
| A07 | Background, then resume | Audio releases in background; resumes appropriate position |
| A08 | Return to menu and other screens | Single activity-level controller; no unwanted restart |
| A09 | Fire tablet, if available | Same checks on supported device, separate from Amazon-installed public build |

Record device/API, output category, engine, scenario, audible result, trace and any visual/gameplay regression. Do not equate a monotonically advancing playback clock with acoustic proof. No reported underruns is limited to captured callbacks. Media3 built-in focus differs from legacy; a favorable result is not proof of root cause.

## Exit criteria
Physical owner acceptance of normal startup, no unintended audible gap in observed repeats, working settings/track controls and foreground/background behavior. Broader gameplay and supported-device checks, dependency/license review, signer and store upgrade continuity remain separate gates before any production promotion. If gap persists, compare same-route legacy and collect system-level evidence; do not introduce arbitrary delays or silently warm output without a controlled test.
