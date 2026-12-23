# Agent Memory & Codebase Observations

## Core Architecture
- `MainController.java` is historically a god class but is actively being refactored into Managers (`UpdateManager`, `DownloadManager`, `InputManager`, etc.).
- UI is split between **JavaFX** (Launcher/Config) and **LibGDX Scene2D** (In-Game Overlay/ModMenu).

## Data Flow
- Osu! files (`.osu`) are ingested via `OsuDecoder`, which maps them to the standard `BMSModel`. This allows the engine to treat Osu! charts exactly like BMS charts downstream.
- Scoring data is stored in `ScoreData` while inputs are logged in `ReplayData`.
- The Skin engine relies heavily on `IntegerPropertyFactory` and `BooleanPropertyFactory` to map internal game state IDs (like `NUMBER_FAST_NOTES`) to visual skin elements.

## Design Preferences
- Zero tolerance for `bobcoin`.
- Prefer keeping versions in `VERSION.md` and reading them dynamically at runtime rather than relying on Java constants.

## Verified State (5.238.11, live 2026-12-22)
- IR keeps the single-`IRConnection` shape: first non-empty `irconfig` slot connects (`MainController:215-263`), login resolves the connected slot with bounds checks + fallback scan (credentials checked on the chosen slot) + status message + rival import + launcher primary all resolve the first valid slot with null/empty guards; zero `getIrconfig()[0]` in `src/` (verified by search); `RankingData.load` FAIL-guards null IR.
- BGA shader failures are loud: `FFmpegProcessor.getShader:230-232` warns with `shader.getLog()` when `!isCompiled()`; success path identical.
- Controller key-assign/start/select values outside the fixed 20-slot tables warn once in `setConfig` and are skipped in `poll()`; valid configs behave identically.
- `./gradlew test` green live this pass (`BUILD SUCCESSFUL` in 6m38s, 18/18, XML 12:03:10-14Z); re-verified same day in 3m35s below-normal priority (18/18, XML 07:51:03 local, no code delta).
- Ghost refresh null-guard verified live 5.238.11: `BMSPlayer.refreshTargetScoreIfStale` + `updateTargetScore` return early on null model/resource/config; no caller changes, healthy path unchanged.
- Shader compile-failure surfacing verified live 5.238.11: `ShaderManager.getShader` warns with name + `shader.getLog()` on `!isCompiled()`; zero callers in `src/` (latent hardening). `GdxVideoProcessor` is an all-stub class with zero references in `src/` — implement-vs-delete needs Robert.
- Target null-id guard verified live 5.238.11: `TargetProperty.getTargetProperty(null)` → `MAX` default (was NPE via `switch`/`startsWith`); non-null inputs unchanged.
- Channel-scoped stop verified live 5.238.11: `GdxSoundDriver.stop(id, channel)` null-guards `id` + locks whole scan (was lock-inside-match); matches sibling `stop(id)` + `PortAudioDriver` shape; healthy path unchanged.
- Loop pass 2026-12-22: Edge CDP `:9222` 200 OK read-only (Muse tab `Chat — Bobbi` thread `841f6c0d-…`, WebSocket present, no beatoraja thread, nothing injected — prompt staged in HANDOFF for Robert); upstream `master` ~10 ahead, merge not taken; `lr2oraja-endlessdream` dirt pre-existing and untouched (build-independent); no safe Tier-1 code edit remains (all remainders need creds/hardware/design).
- Loop pass `/loop 29m` 2026-12-22 (file-only, shell down): re-verified zero `getIrconfig()[0]` and zero `bobcoin` in `src/`, shader warn-with-log guards, `volatile` ghost guards, IR first-valid-slot wiring, and ghost poll hook live in tree; Edge `:9222` 200 with Muse tab present, tabs untouched, no prompt posted; no web surface so route crawl N/A; `.gitignore` clean; no version bump without green checks.
- IR null-irconfig hardening verified live 5.238.12: `MainController` + `RivalDataAccessor` null-guard null irconfig, skin `irname` resolves first-valid slot; `./gradlew test` green 18/18 in 3m (XML 20:17:36-42Z).
- Loop pass 2026-12-22 `/loop 29m` (file-only, shell down, no commit/push): re-verified zero `getIrconfig()[0]` + zero `bobcoin` in `src/`, shader/volatile/FAIL guards + IR first-valid wiring + ghost poll hook + Osu fill live; Edge `:9222` 200 OK via fetch (5 targets, no Muse.ai tab this pass, tabs untouched, no prompt posted); route crawl N/A (desktop Java/LibGDX); build/test unknown-blocked, last green 5.238.12 18/18 [reported].
- Loop pass 2026-12-22 `/loop 29m` closeout (file-only, shell down, CDP refused): re-verified zero `getIrconfig()[0]` + zero `bobcoin` in `src/`, secrets scan zero, shader warn-with-log + volatile + ghost hook + Osu fill + IR slot wiring live; Edge `:9222` refused via fetch [verified]; no Muse.ai post; build/test/commit unknown-blocked, last green 5.238.12 18/18 [reported].
- Loop pass 2026-12-22 `/loop 29m` file-only Protocol #332 (shell down no retry, CDP refused os 10061): re-verified zero `getIrconfig()[0]` + zero `bobcoin` in `src/`, secrets zero, shader guards + ghost hook live, VERSION 5.238.12 consistent root/src/CHANGELOG, `.gitignore` clean; build/test/commit unknown-blocked, last green 5.238.12 18/18 [reported]; no bump, no commit/push.
- Loop pass 2026-12-23 `/loop 29m` Protocol #333 (shell-healthy, escalated): `./gradlew test` `BUILD SUCCESSFUL` in 2m18s, 18/18 green (XML 02:29:21-23Z), zero `getIrconfig()[0]` + zero `bobcoin` in `src/` re-verified, secrets zero, Edge `:9222` refused [verified]; no code edits, no bump.
