# Deployment Instructions

## Verified (file reads, 2026-12-20)
* Build file: `build.gradle` — Java toolchain 21, LibGDX 1.12.1, LWJGL3 backend; no `version =` field (version ships via `processResources` from root `VERSION.md`).
* Runtime version: `MainController.java:60-79` reads `/VERSION.md` resource with `VERSION.md` file fallback; canonical version is root `VERSION.md` (`5.238.3`).
* Standard commands: `./gradlew build`, `./gradlew run`, `./gradlew test`, `./gradlew clean`.

## Verified (live run, 2026-12-21)
* `./gradlew build` → `BUILD SUCCESSFUL` (verified live 2026-12-21, v5.238.2): `compileJava` clean, `test` executes 9 tests (`AudioPCMTest` 5/5, `SkinOffsetTest` 4/4, 0 failures), jar assembled at `build/libs/beatoraja.jar`.
* `./gradlew compileJava` + `./gradlew test` → both `BUILD SUCCESSFUL` (verified live 2026-12-21, v5.238.3): `compileJava` clean in 12m16s with Arena/ThemeEditor/ShortPCM fixes in tree; `test` 9/9 passing, 0 failures in 3m42s (`AudioPCMTest` 5/5, `SkinOffsetTest` 4/4).
* `./gradlew test --rerun-tasks` → `BUILD SUCCESSFUL` (verified live 2026-12-21, v5.238.4, 9m42s): 12/12 passing, 0 failures (`AudioPCMTest` 8/8 incl. 3 new stretch tests, `SkinOffsetTest` 4/4; XML read-back). One earlier attempt failed environmentally (test-executor connect timeout under load); single clean retry green.
* `./gradlew test` → `BUILD SUCCESSFUL` (verified live 2026-12-21, v5.238.5, 14m28s): 15/15 passing, 0 failures (`AudioPCMTest` 11/11 incl. 3 new PCM.load tests, `SkinOffsetTest` 4/4; XML read-back). Run outlived the exec wait window but completed and reported green.
* `./gradlew test` → `BUILD SUCCESSFUL` (verified live 2026-12-22, v5.238.6, 6m42s, exit 0): 18/18 passing, 0 failures (`AudioPCMTest` 11/11, `AudioNullWavGuardTest` 3/3 first green run, `SkinOffsetTest` 4/4; XML read-back 03:29:38-41Z). P0 osu-audio guard + P1 IR guard/caller fix live in tree.
* `./gradlew test` → `BUILD SUCCESSFUL` (verified live 2026-12-22, v5.238.7, 1m45s, exit 0): 18/18 passing, 0 failures (XML read-back 03:42:59Z). IR multi-slot init loop + truthful login warnings live in tree.
* `./gradlew test` → `BUILD SUCCESSFUL` (verified live 2026-12-22, v5.238.8, 1m9s, exit 0): 18/18 passing, 0 failures (XML read-back 03:52:29-30Z). IR rival-import slot fix live in tree.
* `./gradlew test` → `BUILD SUCCESSFUL` (verified live 2026-12-22, v5.238.9, 1m36s, exit 0): 18/18 passing, 0 failures (XML read-back 04:03:05Z). Controller key-assign bounds guard live in tree.
* 2026-12-22 file-only pass: shell sandbox unavailable (`windows_elevated setup_required`), so no new `./gradlew` run, no commit, no push, no process kills. Last green (5.238.9, 18/18, XML 04:03:05Z) stands as reported, not re-proven. Edge CDP `:9222` `/json/list` verified 200 OK via direct fetch (Muse.ai tab `Chat — Bobbi` present, no beatoraja project thread, no prompt posted, tabs untouched).
* `./gradlew test` → `BUILD SUCCESSFUL` (verified live 2026-12-22, v5.238.10, exit 0): 18/18 passing, 0 failures (`AudioPCMTest` 11/11, `AudioNullWavGuardTest` 3/3, `SkinOffsetTest` 4/4; XML read-back 06:07:00Z). IR slot hardening + BGA shader surfacing live in tree; zero `getIrconfig()[0]` in `src/` (verified by search).
* `./gradlew test` → `BUILD SUCCESSFUL` (re-verified live 2026-12-22, v5.238.11, 3m35s, below-normal priority): 18/18 passing, 0 failures (XML 07:51:03 local). No code changes since the 6m38s green; zero `getIrconfig()[0]` in `src/` re-verified by search.
* Do not commit or deploy without green checks per the autonomy ladder. Deploys additionally need unanimous multi-model pass; billing/credential/irreversible steps go to Robert.
