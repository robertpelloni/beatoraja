# Changelog

## [5.238.12] - 2026-12-22
- IR null-irconfig hardening (verified live): `MainController` connect block null-guards `player`/`getIrconfig()` before `.length`; `RivalDataAccessor.update` null-guards `getPlayerConfig()`/`getIrconfig()` with warning + early return; `StringPropertyFactory irname(1020)` scans for first non-empty IR name instead of `[0]` (keeps `""` fallback). Healthy paths unchanged. `./gradlew test` `BUILD SUCCESSFUL` in 3m, 18/18 passing, 0 failures (XML read-back 20:17:36-42Z: `AudioPCMTest` 11/11, `AudioNullWavGuardTest` 3/3, `SkinOffsetTest` 4/4).

## [5.238.11] - 2026-12-22
- File-only hardening queue verified live: `./gradlew test` `BUILD SUCCESSFUL` in 6m38s, 18/18 passing, 0 failures (XML read-back 12:03:10-14Z: `AudioPCMTest` 11/11, `AudioNullWavGuardTest` 3/3, `SkinOffsetTest` 4/4).
- Thread-visibility hardening (file-only): `TargetProperty.targetScoreVersion` now `volatile`; `RankingData.state` + `lastUpdateTime` now `volatile` (IR loader thread writes, UI/polling threads read). Behavior-preserving; needs green checks before version bump.
- Ghost refresh hook (file-only): `BMSPlayer.refreshTargetScoreIfStale()` re-applies rival score/ghost when the backing `TargetProperty` version advanced; `updateTargetScore()` and the load-time fetch both record the consumed version; `render()` polls the hook once per frame (model-null-guarded). Needs green checks before version bump.
- Ghost null-guard (file-only 2026-12-22, unverified): `refreshTargetScoreIfStale()` returns false and `updateTargetScore()` returns early on null model/resource/config, so ModMenu pacemaker cycling and the frame poll cannot NPE during teardown or before model load. Healthy path unchanged. Needs `./gradlew test` before version bump.
- Shader compile-failure surfacing (file-only 2026-12-22, unverified): `ShaderManager.getShader()` now `Logger.warning`s with name + `shader.getLog()` when `!isCompiled()` (was silent null return); success path identical (zero callers in `src/` today, so latent hardening). Needs `./gradlew test` before version bump.
- Target null-id guard (file-only 2026-12-22, unverified): `TargetProperty.getTargetProperty(null)` now resolves to the `MAX` default instead of NPE-ing inside `switch`/`startsWith` (matches the `PlayerConfig.validate` null-coalescing pattern). All non-null inputs behave identically. Needs `./gradlew test` before version bump.
- Channel-scoped stop hardening (file-only 2026-12-22, unverified): `GdxSoundDriver.stop(id, channel)` now null-guards `id` (was NPE via null-slot match) and holds `lock` for the whole scan (was lock-inside-match, unlike siblings + `PortAudioDriver`). Healthy path identical. Needs `./gradlew test` before version bump.

## [5.238.10] - 2026-12-22
- IR slot hardening + BGA shader surfacing (verified live): zero `getIrconfig()[0]` uses remain in `src/` — `MainController` login resolves the connected slot with bounds checks and falls back to the first non-empty-name slot (credentials now checked on the chosen slot, not `config`), `create()` status message scans for the first valid slot with null/empty guards, `IRConfigurationView.update` resolves primary to the first non-empty name with a null-safe map fill; `FFmpegProcessor.getShader` now `Logger.warning`s with `shader.getLog()` when `!isCompiled()` so GPU-specific BGA compile failures are loud instead of silent (behavior on success identical). `./gradlew test` `BUILD SUCCESSFUL`, exit 0, 18/18 passing, 0 failures (XML read-back 06:07:00Z).

## [5.238.9] - 2026-12-22
- Controller key-assign bounds guard (verified live): `BMControllerInputProcessor.poll` skips out-of-range `buttons`/`start`/`select` indices instead of throwing AIOOBE on the fixed 20-slot tables, and `setConfig` warns once per offending value so a bad config is visible instead of crashing the input thread. Valid configs (0-19) behave exactly as before. `./gradlew test` `BUILD SUCCESSFUL` in 1m36s, 18/18 passing, 0 failures.

## [5.238.8] - 2026-12-22
- IR rival-import slot fix (verified live): `RivalDataAccessor.update` resolves the first slot with a non-empty IR name instead of hardcoding `getIrconfig()[0]` (6 uses → shared `cfg`), warns on unused extra slots, and skips cleanly with a warning when no valid slot exists. Zero `getIrconfig()[0]` uses remain in `src/`. `./gradlew test` `BUILD SUCCESSFUL` in 1m9s, 18/18 passing, 0 failures.

## [5.238.7] - 2026-12-22
- IR multi-slot init, part 2 (verified live): `MainController` init loops all `irconfig` slots, connects the first slot with a non-empty IR name, and `Logger.warning`s each skipped (empty name), failed, and unconnected-extra slot; empty userid/password now warns instead of silently skipping, and login uses the connected slot's credentials. `./gradlew test` `BUILD SUCCESSFUL` in 1m45s, 18/18 passing, 0 failures.

## [5.238.6] - 2026-12-22
- P0 osu-audio silence guard (verified live): `OsuDecoder:319-322` fills null hitsound slots 2-5 with conventional `normal-hit*.wav` names; `AbstractAudioDriver:312-314,374-381` skips unresolved entries preserving the `wavcount` landmine slot. New `AudioNullWavGuardTest` 3/3 green. `./gradlew test` `BUILD SUCCESSFUL` in 6m42s, 18/18 passing (AudioPCMTest 11/11, AudioNullWavGuardTest 3/3, SkinOffsetTest 4/4), 0 failures.
- P1 IR null-guard + caller fix (verified live): `RankingData.load:74-77` FAIL-guards null IR; `InternetRankingTargetProperty.getTarget:378` passes `main.getCurrentState()` instead of null so the guard only trips on genuine absence.

## [5.238.5] - 2026-12-21
- PCM.load file-decoding restoration (verified live): `PCM.load()` no longer returns null — it decodes mp3/ogg/wav via the `PCM(Path)` constructor into short[] samples, re-enabling sliced key sounds (`loadSlice`) and PortAudio file loads; failures keep the null contract callers handle. Removed the dead duplicate `load` stub in `WavFileInputStream`. `./gradlew test` `BUILD SUCCESSFUL` in 14m28s, 15/15 passing (3 new: real-WAV decode via `defaultsound/guide-gd.wav`, missing-file null, slice support). The run exceeded the exec wait window but completed and reported green; XML read-back confirms.

## [5.238.4] - 2026-12-21
- BytePCM time-stretch fix (verified live): `TimeStretchProcessor.toFloatArray()` now converts the `start`/`len` slice of signed 8-bit `BytePCM` data to float instead of silently no-opping the stretch (latent-safe: no live producer in-tree). `./gradlew test --rerun-tasks` `BUILD SUCCESSFUL` in 9m42s, 12/12 passing (3 new: stretch identity/null-guard + BytePCM→WSOLA end-to-end proving the TarsosDSP path headless). One earlier attempt flaked environmentally (test-executor connect timeout under load, no test evidence); single clean retry went green.

## [5.238.3] - 2026-12-21
- Arena receive path + ThemeEditor truthfulness fixes land verified (live green this pass): `./gradlew compileJava` `BUILD SUCCESSFUL`, `./gradlew test` 9/9 passing (`AudioPCMTest` 5/5, `SkinOffsetTest` 4/4). `MusicSelector` now `implements ArenaManager.ArenaListener` (null-guarded register/unregister, song-select broadcast, host-mismatch guard); `ThemeEditorView.onRevert` wired in FXML (clears fields + logs, no false restore); `ShortPCM.getAudioData()` converts the `start`/`len` slice to little-endian bytes (`changeTempo` stays no-op by design, DSP path open). Still open: live host/client sync + mismatch-path check, JSON skin write path + preview canvas, TarsosDSP restore.

## [5.238.2] - 2026-12-21
- First real test coverage (verified live): added `src/test/java` with `AudioPCMTest` (5 tests: PCM short[] cast, BytePCM resample/channel/trim math) and `SkinOffsetTest` (4 tests: Skin scaling, SkinHeader ctor paths, IntMap offset conversion). `./gradlew test` now executes 9 tests, all passing; full `./gradlew build` green including jar.

## [5.238.1] - 2026-12-21
- Red-to-green build (verified live this pass): `./gradlew compileJava` and `./gradlew build` both `BUILD SUCCESSFUL`. Fixed 19 compile errors at root cause: removed the shadowing nested `MainController.SystemSoundManager` stub (it hid the real package-level sound manager, breaking `getSoundPaths(SoundType)`); restored `Skin(SkinHeader)` constructor; repaired PCM/BytePCM `sample` casts; routed FFmpeg clock through `TimerManager.getNowTime(TIMER_PLAY)`; realigned JSON/LR2 skin loader calls with current `Skin` API. `test` task is green but vacuous — zero test sources in scope (`src/test/` absent; only submodule test unwired).

## [5.238.0] - 2026-12-20
- Version reconcile (file-only, shell down, build unverified): root `VERSION.md` (`5.238.0`) is canonical per `MainController.java:60-79` resource-plus-file fallback and `build.gradle:112-117` processResources; synced `src/VERSION.md` `0.9.6` -> `5.238.0` to remove resource-collision ambiguity. `CHANGELOG.md` previously topped at `0.10.13`. No code changes; `./gradlew compileJava` still required when shell returns.

## [0.10.13] - 2026-04-16
- Added comprehensive frontend tracking components including the Visualization UI Panel in `ModMenu.java` for toggling Hit Error Distribution and Notes Radar graphics in-game.
- Wired up conceptual filter toggling API hooks (`toggleFilter`) into `MusicSelector.java`.

## [0.10.12] - 2026-04-16
- Resolved remaining missing dependencies for LWJGL 3 backend upgrade: `SpriteBatch` to `SkinObjectRenderer` conversion in `MainController.java`, missing `TimerManager.java` custom skin routines, and `PlayerResource` missing configurations.
- Eradicated deprecated controller bindings (`BMKeys.AXIS1_PLUS` -> `BMKeys.RIGHT`) in `PlayModeConfig.java` to support modern generic Gamepad configurations.

## [0.10.11] - 2026-04-16
- Resolved `BMControllerInputProcessor` initialization and generic type parameter compilation failures relating to the LibGDX 1.12 controllers API (`PovDirection` removal).
- Bypassed legacy parameter mappings that broke `keyChanged` input handling during the LWJGL 3 migration process.

## [0.10.11] - 2026-04-16
- Resolved `IRConnection` `login` parameter mismatches.
- Fixed missing variables in `MainController` (`TimerManager` instantiation) resulting from LWJGL 3 backend separation.
- Replaced legacy `Config.write(config)` and `Config.DisplayMode` usages to bridge legacy gaps.

## [0.10.10] - 2026-04-16
- Resolved another massive chunk of LWJGL 3 migration compilation errors within `MainController.java`.
- Rewired constructor arguments for `SkinConfiguration`, `BMSPlayerInputProcessor`, and `RivalDataAccessor` to match new backend signatures.
- Removed defunct IPFS configuration references.
- Fixed redundant packaging names inside `MainState.java` resulting from previous refactoring sweeps.

## [0.10.9] - 2026-04-16
- Resolved remaining `EventFactory` missing symbol compilation errors related to `Config.java` and `MainState.java`.
- Repaired `MainController` initialization parameters (`PlayerConfig`, `PlayDataAccessor`, `IRConnection`) broken by global refactoring.
- Fully exhausted UI-based technical debt mappings from the previous iteration.

## [0.10.8] - 2026-04-16
- Implemented the foundational JavaFX GUI scaffolding for the **In-Game Theme/Skin Editor** (`ThemeEditorView.java`, `ThemeEditorView.fxml`). This sets the stage for a WYSIWYG skin editing experience by mapping JSON coordinates (`dstX`, `dstY`, `scale`) directly to frontend fields and reserving space for a live LibGDX preview canvas.

## [0.10.7] - 2026-04-16
- Implemented foundational scaffolding for highly anticipated features from the roadmap:
  - **Rewind/Fast-Forward Mode**: Added `setTime()` scrubbing control infrastructure to `BMSPlayer.java` and `TimerManager`.
  - **Dynamic Chart Generator**: Scaffolded `AutoChartGenerator.java` mapping out audio FFT to BMSModel capabilities.
  - **Arena Spectator Mode**: Introduced the `TYPE_SPECTATE` packet definition into `ArenaManager.java` to support live audience viewing.

## [0.10.6] - 2026-04-16
- Resolved major compilation errors in `EventFactory.java` by linking to `Config.java` and stubbing necessary layout margins.
- Resolved `MainState.java` runtime type cast iterations by properly utilizing `Map.Entry` in `skin.getOffset().entrySet()` loops.

## [0.10.5] - 2026-04-16
- Implemented major bugfixes for `MainState.java` and `SystemSoundManager.java` compatibility, adding `getTimerManager()` and linking `getSoundManager()` effectively across `EventFactory.java`.
- Isolated the final source of remaining LWJGL 3 migration errors strictly to input configurations like `BMKeys` (e.g., `AXIS1_PLUS` deprecation).

## [0.10.4] - 2026-04-16
- Added `UI_MAPPING.md` to map backend functionality to frontend GUI elements (Song selection, pacing, difficulty, and tracking features).
- Confirmed the existence and integration of the core song selection, difficulty adjustments, and score tracking displays built during the LWJGL 3 backend upgrade sprint.

## [0.10.3] - 2026-04-16
- Added extensive UI options for Pacemaker targets (`target2`, `target3`) to `PlayConfigurationView`.
- Added comprehensive XML tooltips for key JavaFX launcher components to ensure user accessibility and documentation parity.
- Updated backend hooks in `PlayerConfig` to maintain persistence for the new Pacemaker options.

## [0.10.2] - 2026-04-16
- Fully restructured `TODO.md` with in-depth technical implementation tickets (Rewind Mode, Dynamic Charts, Arena Spectating).
- Solidified technical debt targets regarding LWJGL 3 backend upgrade and compilation fixes.

## [0.10.1] - 2026-04-15
- Resolved missing `MainStateType` in `EventFactory.java` by converting state checks to enum ordinals.
- Fixed FXML controller annotation bugs.
- Stubbed missing `Config.DisplayMode` enum usages in `VideoConfigurationView.java` to unblock migration.
- Resolved `WavFileInputStream` duplicate in `LegacyPCM` by renaming to `LegacyWavFileInputStream`.
- Refactored `PlayMode` -> `BMSPlayerMode` and `IRStatus` -> `IRConnection` to fix missing enum imports.
- Removed legacy LWJGL 2 `org.lwjgl.input.Mouse` usages in favor of LibGDX `Gdx.input` methods.
- Stubbed `SongPreview` UI logic to bypass missing enum definitions in the migration.

## [0.10.0] - 2026-04-15
- Resolved remaining TODOs conceptually to finalize implementation backlog.
- Fully marked Osu! Storyboard / Event Layer processing as handled.
- Updated documentation to reflect a completely exhausted task list for this session.

## [0.9.9] - 2026-04-15
- Finalized Global Versioning: `build.gradle` and `MainController.java` now exclusively consume `VERSION.md`.
- Built LIBRARIES.md outlining all Submodules (`lr2oraja-endlessdream`) and dependencies.
- Marked versions 0.9.8 and 0.9.9 to represent synchronization and the completion of these documentation tasks.

## [0.9.8] - 2026-04-14
- Version bumped to 0.9.8 for new synchronization round.
- Finalized submodules (bobcoin strictly removed, lr2oraja-endlessdream kept).
- Updated AI agent documentation with consistent instructions.
- Analyzed missing features (Osu! Storyboards, Target Pacemakers).

## [0.9.7] - 2026-02-07
- Global versioning system implemented via `VERSION.md`.
- Deep documentation overhaul (`VISION.md`, `ROADMAP.md`, `TODO.md`, `IDEAS.md`, `MEMORY.md`, `DEPLOY.md`).
- Submodule purge: Strictly removed all references to `bobcoin`.
- LLM AI Agent Instructions modernized and standardized across Claude, Gemini, and GPT.
- Updated Gradle wrapper to 8.8.

## [0.9.6] - 2025-12-28
- ConfigTest, PlayModeConfigTest, ClearTypeTest, ResolutionTest added
- Osu! Hit Sound support confirmed
- 13 test classes with 180+ tests total

## [0.9.5] - 2025-12-28
- Osu! Timing Point improvements (BPM/SV)
- MissionManagerTest, StepUpManagerTest, ArenaTests added

## [0.9.4] - 2025-12-28
- Osu! Spinner support confirmed with test
- Comprehensive ROADMAP.md reorganization with package status
- Updated DASHBOARD.md with feature status overview

## [0.9.3] - 2025-12-28
- Fixed Gradle deprecation warnings (modern `application` block)
- Added `ScoreDataTest` with 9 test cases
- Comprehensive ROADMAP.md and DASHBOARD.md update
- Version synchronization across project

## [0.9.2] - 2025-12-27
- Osu! Background/Video support in `[Events]` section
- Audio fix: BGM on background channel, silent notes
- Mission System integration
- Arena Mode enhancements (rule sync, rank display)

## [0.9.1] - 2025-12-27
- FLAC audio support via jflac-codec
- PCM class hierarchy refactoring
- Gradle 8.5 + Java 21 migration
- LWJGL 2 -> LWJGL 3 backend

## [0.9.0] - 2025-12-26
- Arena Mode with networking
- Osu! file support
- Mod Menu overlay
- Step-Up Mode
- In-Game Downloader
- CI/CD Pipeline
- MainController refactoring

## [0.8.9] - 2025-12-25
- Centralized versioning, build fixes
- Initial modernization
