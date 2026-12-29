# Luci Ultimate v2.6: Testing report

| Round | Result |
|---|---|
| 1. Build | PASS: manual aapt2 + javac + dx build, Android 34 stubs, signature verified. Gradle not run here. |
| 2. UI/navigation | Code review only. NEEDS DEVICE. |
| 3. Buttons | Coach alert rules 8/8 passed. Button taps NEED DEVICE. |
| 4. Permissions/overlay | Manifest reviewed. NEEDS DEVICE. |
| 5. Performance/memory | Not profiled. NEEDS DEVICE. |
| 6. Regression | Rebuild and rule tests only. NEEDS DEVICE. |

## Done
Home dashboard, floating controls (opacity, size, shortcuts), audio faders and two presets, six character cards with voices and alerts, monitor (battery, temperature, RAM, ping, temperature history), 10 color themes, wallpaper color matching and reset.

## Not done
- Kotlin / Jetpack Compose: needs Google libraries that cannot be downloaded here. UI is Java.
- Real FPS, frame time, CPU/GPU usage, graphics settings of other games: not available to a normal app.
- Theme art (anime, galaxy, sakura, dragon): these are color themes only, no artwork or custom icons.
- Wallpaper preview/save step (it applies immediately), app icon change, game library, auto game detection.
- AI chat: characters speak fixed rule-based lines, they are not AI.
