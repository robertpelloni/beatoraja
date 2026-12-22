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

## Verified State (5.238.10, live 2026-12-22)
- IR keeps the single-`IRConnection` shape: first non-empty `irconfig` slot connects (`MainController:215-263`), login resolves the connected slot with bounds checks + fallback scan (credentials checked on the chosen slot) + status message + rival import + launcher primary all resolve the first valid slot with null/empty guards; zero `getIrconfig()[0]` in `src/` (verified by search); `RankingData.load` FAIL-guards null IR.
- BGA shader failures are loud: `FFmpegProcessor.getShader:230-232` warns with `shader.getLog()` when `!isCompiled()`; success path identical.
- Controller key-assign/start/select values outside the fixed 20-slot tables warn once in `setConfig` and are skipped in `poll()`; valid configs behave identically.
- `./gradlew test` green live this pass (exit 0, 18/18, XML 06:07:00Z).
