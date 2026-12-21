# Ideas for Improvements & Innovation

Labels: **verified** = checked live this pass via file read/search; **reported** = prior-record claim, not re-proven. Tiers: T1 core, T2 supporting, T3 long-horizon.

## Core Gameplay
- **Rewind/Fast-Forward in Practice Mode [verified partial, T1]**: `BMSPlayer.setTime()` exists; `resetNoteStates()` is a stub and no scrub UI was found.
- **Dynamic Chart Generator [verified scaffold, T3]**: `AutoChartGenerator` returns an empty model with a TODO for FFT detection; no UI entry.
- **VR Support [verified missing in src, T3]**: No VR path found.

## Multiplayer & Social
- **Live Spectator Mode [verified missing, T3]**: No spectate path in current `ArenaManager`; no UI.
- **Ghost/Rival Overlay [verified partial, T1]**: Ghost encode/decode + target-score recompute live; IR-thread wiring marker left for a threading decision.

## Audio & Visuals
- **Custom Shader Support [verified missing as user feature, T3]**: Shaders exist internally for BGA; no user shader UI found.
- **Vulkan Rendering Pipeline [verified missing in src, T3]**: No Vulkan path found.

## UI/UX
- **In-Game Theme/Skin Editor [verified scaffold, T2]**: FXML + controller exist; save/init/preview unwired.
- **Advanced Replay Analyzer [verified partial, T2]**: Distribution/radar graphs live; no dedicated timeline UI found.

## Platform Support
- **Mobile/Android Port [verified missing in src, T3]**: No Android path found.
- **WebAssembly Build [verified missing in src, T3]**: No TeaVM/GWT path found.

## Code Architecture & Refactoring
- **Resolve LWJGL 3 Migration Errors [verified partial, T1]**: Prior passes report compile fixes complete by inspection; `./gradlew compileJava` still required. Remaining recorded gaps: shader support, hardware-controller bounds.
- **Isolate Network Logic [reported, T2]**: `ArenaManager` TCP decoupling for spectating/ghost work.
- **True Sound Polling [verified stubbed, T1]**: LibGDX `Sound` lacks `isPlaying()`/duration; wrap `Sound` or standardize on `Music` for effect durations.
