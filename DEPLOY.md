# Deployment Instructions

## Verified (file reads, 2026-12-20)
* Build file: `build.gradle` — Java toolchain 21, LibGDX 1.12.1, LWJGL3 backend; no `version =` field (version ships via `processResources` from root `VERSION.md`).
* Runtime version: `MainController.java:60-79` reads `/VERSION.md` resource with `VERSION.md` file fallback; canonical version is root `VERSION.md` (`5.238.0`).
* Standard commands: `./gradlew build`, `./gradlew run`, `./gradlew test`, `./gradlew clean`.

## Verified (live run, 2026-12-21)
* `./gradlew build` → `BUILD SUCCESSFUL` (verified live 2026-12-21, v5.238.2): `compileJava` clean, `test` executes 9 tests (`AudioPCMTest` 5/5, `SkinOffsetTest` 4/4, 0 failures), jar assembled at `build/libs/beatoraja.jar`.
* Do not commit or deploy without green checks per the autonomy ladder. Deploys additionally need unanimous multi-model pass; billing/credential/irreversible steps go to Robert.
* Do not commit or deploy without green checks per the autonomy ladder. Deploys additionally need unanimous multi-model pass; billing/credential/irreversible steps go to Robert.
