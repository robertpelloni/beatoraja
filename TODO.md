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
- [ ] Edge CDP full route crawl + Muse.ai internal-browser sweep (2026-12-21: `:9222` list 200 OK, Omnifeed pages only, no Muse.ai tab; no game URL observed; existing user tabs left untouched)
- [ ] ROADMAP carryover: LWJGL3 shader/hardware-controller bounds, audio backend duration tracking + TarsosDSP restore, IR ranking (`getIRConnection`), architecture cleanup (Config/PlayConfig singletons, input modularization)
- [ ] Debris + scope decisions: `Config.java.orig` / `EventFactory.java.orig` / root `build_log_*.txt` quarantine, top-level `lr2oraja/` fate (unregistered; only `lr2oraja-endlessdream` in `.gitmodules`)
- [ ] Docs reconcile: `CHANGELOG.md` top `0.10.13` vs `VERSION.md 5.238.0` vs `docs/DASHBOARD.md` test-count claims; needs owning-lane decision, no edit made this pass
