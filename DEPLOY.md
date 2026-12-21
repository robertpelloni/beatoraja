# Deployment Instructions

## Verified (file reads, 2026-12-20)
* Build file: `build.gradle` — Java toolchain 21, LibGDX 1.12.1, LWJGL3 backend; no `version =` field (version ships via `processResources` from root `VERSION.md`).
* Runtime version: `MainController.java:60-79` reads `/VERSION.md` resource with `VERSION.md` file fallback; canonical version is root `VERSION.md` (`5.238.0`).
* Standard commands: `./gradlew build`, `./gradlew run`, `./gradlew test`, `./gradlew clean`.

## Verified (live run, 2026-12-21)
* `./gradlew compileJava` → `BUILD SUCCESSFUL`. `./gradlew test` → `BUILD SUCCESSFUL` (vacuous: `NO-SOURCE`, zero test classes in scope). `./gradlew build` → `BUILD SUCCESSFUL`, jar assembled at `build/libs/beatoraja.jar`.
* Do not commit or deploy without green checks per the autonomy ladder. Deploys additionally need unanimous multi-model pass; billing/credential/irreversible steps go to Robert.
* Do not commit or deploy without green checks per the autonomy ladder. Deploys additionally need unanimous multi-model pass; billing/credential/irreversible steps go to Robert.
