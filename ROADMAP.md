# ROADMAP

Source of truth for version: root `VERSION.md` (`5.238.2`, canonical; `src/VERSION.md` synced 2026-12-21). Build status: **green** — `./gradlew build` `BUILD SUCCESSFUL` with 9 real tests passing (verified live 2026-12-21).

## Tier 1 — Core / high urgency (verified gaps unless noted)
* **LWJGL 3 Integration [verified partial]:** Migration compiles per prior file-only passes, but shader support and hardware-controller bounds still need a live build + runtime check.
* **Audio Backend [verified green 2026-12-21]:** Full build passes with 9 headless tests (`AudioPCMTest` locks PCM/BytePCM behavior). `TimeStretchProcessor` + drivers compile; `GdxSoundDriver.isPlaying()` scans the live voice table and `stop()` clears slots, but exact polling still needs duration tracking since LibGDX `Sound` has no native `isPlaying()`. Still open: TarsosDSP restore, and `ShortPCM`/`ShortDirectPCM` no-op stubs (`changeTempo` returns `this`, `getAudioData` returns empty) need real implementations.
* **Rewind / Fast-Forward [verified partial]:** `BMSPlayer.setTime()` now drives `JudgeManager.rewind()` (lane re-seek, future-note reset, in-flight LN clear) + `BGAProcessor.seekTo()`; score/gauge totals are not rebuilt (documented in code) and no scrub UI exists yet. Backend seeks live, UI + score recompute open.
* **IR Ranking [reported]:** `IRConnection` interface + `IRConnectionManager` exist; `MainController.getIRConnection()` refactor to handle ranking data fully is still the recorded gap.
* **Ghost / Rival Target Score [verified partial]:** Score ghost encode/decode, `updateTargetScore()`, and ModMenu pacemaker cycling are live; `InternetRankingTargetProperty` sync/async paths now share one synchronized `applyFinishedRanking()` with null-guard and daemon loader thread (old `TargetProperty.java:410` marker removed). Reader-side refresh notification still open.

## Tier 2 — Active supporting
* **Arena song-select wiring [verified partial]:** `ArenaManager` listener/send path exists, but `MusicSelector.java:715` send call is commented out.
* **Theme / Skin Editor [verified partial]:** `ThemeEditorView.java` + FXML exist; `initialize` now discovers `./skin` directories and tracks selection, `onSaveSkin` validates numeric fields and logs (file persistence awaits a `JSONSkinLoader` write path); preview canvas still a future integration point.
* **Replay Analyzer [verified partial]:** `SkinNoteDistributionGraph` + `SkinRadarGraph` are live; no dedicated timeline analyzer UI was found.
* **BGA Thumbnails [reported]:** `MainState IMAGE_STAGEFILE` path exists; thumbnail UI still needs live verification.
* **Architecture Cleanup [reported]:** Move constants out of static namespaces into singletons; modularize input handling for LibGDX vs standalone contexts.

## Tier 3 — Long horizon (deliberate thin slice; do not starve)
* **Dynamic Chart Generator [verified scaffold]:** `AutoChartGenerator` returns an empty model with a TODO for FFT beat detection; no UI entry.
* **Spectator Mode [verified missing]:** No `TYPE_SPECTATE` path found in current `ArenaManager`; no spectator UI.
* **Custom Shaders / Vulkan / VR / Mobile / WebAssembly [verified missing in src]:** BGA uses internal `ShaderProgram`, but no user custom-shader UI; no Vulkan, VR, Android, or TeaVM/GWT paths found.
