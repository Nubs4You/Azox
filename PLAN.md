# Development Plan

## 1. Project bootstrap
- Create a Maven-based Purpur/Paper plugin structure targeting Java 21.
- Add dependencies for Paper API `1.21.11-R0.1-SNAPSHOT` and Lombok.
- Configure Maven compiler/shade basics for producing a plugin jar.

## 2. Plugin entrypoint and configuration
- Implement the main plugin class with a static plugin instance.
- Add lifecycle setup (`onEnable`/`onDisable`) and register command executors.
- Add `plugin.yml` entries for `/nukeminecart` and `/nukecrystal`.

## 3. Command implementation
- Implement `/nukeminecart`:
  - Validate sender is a player.
  - Resolve the target block being looked at.
  - Spawn 555 TNT minecarts at target location.
  - After 2 seconds (40 ticks), shoot a flaming arrow at the spawned minecarts.
- Implement `/nukecrystal`:
  - Validate sender is a player.
  - Resolve the target block being looked at.
  - Spawn 555 end crystals at target location.
  - After 2 seconds (40 ticks), shoot an arrow at the spawned crystals.

## 4. Safety and robustness
- Add null checks around command registration and target block lookup.
- Ensure meaningful player feedback for invalid usage.
- Keep naming explicit (`player`, `targetBlock`, etc.), use `this` and `final` consistently.

## 5. Verification and delivery
- Build with Maven to verify compilation.
- Commit all changes.
- Create a PR message summarizing implementation and validation.
