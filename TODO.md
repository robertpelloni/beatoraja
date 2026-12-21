# Immediate Todo

## Verified complete (file-only, build not yet confirmed)
- [x] Fix LWJGL 3 migration compiler errors
- [x] Detach LWJGL 2 array bounds syntax
- [x] Restore proxy methods to input handlers
- [x] Refactor Font rendering calls
- [x] Replace MainStateType enum usages
- [x] Stub broken TarsosDSP integrations
- [x] Stub missing IR/Ranking integrations
- [x] Bypass missing configurations in the Launcher UI
- [x] Version reconcile (2026-12-20, file-only): root `VERSION.md` `5.238.0` canonical; `src/VERSION.md` synced; `CHANGELOG.md` entry added

## Pending (blocked on shell / needs human or build)
- [x] Run `./gradlew compileJava` and `./gradlew test` — DONE 2026-12-21, both `BUILD SUCCESSFUL` (19 errors fixed; `test` vacuous, 0 test sources in scope)
- [x] Add real test coverage — DONE 2026-12-21 (`src/test/java` created; `AudioPCMTest` 5/5 + `SkinOffsetTest` 4/4, 9 tests passing live; submodule `ScoreDataTest.java` still unwired)
- [x] BytePCM time-stretch conversion — DONE live 2026-12-21 (committed in 5.238.4): `TimeStretchProcessor.toFloatArray()` converts the signed-8-bit slice; 3 new tests (identity/null-guard/WSOLA end-to-end), 12/12 green via `--rerun-tasks`; one earlier attempt flaked on test-executor connect timeout under load, clean retry green
- [x] PCM.load file-decoding restoration — DONE live 2026-12-21 (committed in 5.238.5): `PCM.load()` decodes via `PCM(Path)` (null contract preserved), dead duplicate stub removed; 3 new tests (real-WAV decode, missing-file null, slice support), 15/15 green (`./gradlew test` 14m28s; run outlived the exec wait window but completed green, XML read-back confirms)
- [ ] Edge CDP full route crawl + Muse.ai internal-browser sweep (desktop Java/LibGDX has no web surface to crawl — route crawl N/A by architecture. 2026-12-21 ninth pass: `web_fetch :9222` 200 OK, Muse tab is landing only (no project thread, no beatoraja surface), no prompt posted, tabs untouched. `./gradlew test` re-verified green this pass: EXIT 0, XML read-back 9/9, 0 failures)
- [x] Verify ThemeEditor fix — DONE live 2026-12-21 (`#258`, committed in 5.238.3): `./gradlew compileJava` `BUILD SUCCESSFUL`, 9/9 tests green; `onRevert` clears fields + logs, `onSaveSkin` validates + logs values, FXML handlers resolve. Still open: JavaFX FXML runtime load check + JSON write path + preview canvas
- [x] Verify Arena fixes — DONE live 2026-12-21 (`#256/#257`, committed in 5.238.3): `./gradlew compileJava` `BUILD SUCCESSFUL`, 9/9 tests green; broadcast + `implements ArenaListener` + register/unregister + host-mismatch guard all compile. Still open: live host/client sync + mismatch-path check (needs two running instances)
- [ ] ROADMAP carryover: LWJGL3 shader/hardware-controller bounds, audio backend duration tracking + full DSP retune (WSOLA path proven live via stretch test in 5.238.4; `ShortPCM.getAudioData` slice-to-bytes live, `changeTempo` still no-op by design), IR ranking (`getIRConnection`), architecture cleanup (Config/PlayConfig singletons, input modularization)
- [ ] Debris + scope decisions: `Config.java.orig` / `EventFactory.java.orig` / root `build_log_*.txt` quarantine, top-level `lr2oraja/` fate (unregistered; only `lr2oraja-endlessdream` in `.gitmodules`). File-only re-check 2026-12-21: `archive/debris-20261221/` holds `build_log_0.10.12.txt` + `Config.java.orig` (read back); scoped globs hit archive copies only, full-tree confirmation + any delete needs shell + Robert's call; `lr2oraja/LICENSE` present, fate still Robert's call
- [x] Docs reconcile — DONE 2026-12-21: `CHANGELOG.md` top entry `5.238.3` == root `VERSION.md` == `src/VERSION.md` == `docs/DASHBOARD.md` version cell; DASHBOARD test cell matches live results (9 tests passing). Older entries below the top are release history, kept as-is
