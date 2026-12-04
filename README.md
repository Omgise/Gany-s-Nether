Gany's Nether
=============

Adds blocks and functionalities related to the Nether, such as melting blocks into lava and planting glowstone.

[Forum page](http://www.minecraftforum.net/topic/1934065-162-ganys-nether-v130-ganys-mods/)

[CursePage](http://minecraft.curseforge.com/mc-mods/222302-ganys-nether)

GTNH port (`mc1.7` branch)
--------------------------

This fork (`Omgise/Gany-s-Nether`, branch `mc1.7`) is the 1.7.10 GTNH build. Port version **1.8.4**
(upstream was 1.8.3); version is fixed in `gradle.properties`, it is not derived from git tags.

### Build environment

- GTNH RetroFuturaGradle via `com.gtnewhorizons.gtnhconvention` (settings convention 2.0.33),
  Gradle 9.7.1 wrapper, Forge `10.13.4.1614`, MCP `stable`/`12`.
- `enableGenericInjection = false` — the upstream code was written against raw types and does not
  need the injected generics (turning it on would change overridden signatures for no benefit).
- Spotless / Checkstyle disabled: the whole upstream codebase uses tabs and its own import order,
  so running them would reformat every file and bury the port diff.
- Optional integrations are `compileOnly`: CodeChickenCore 1.5.2 + NotEnoughItems 2.9.27-GTNH
  (NEI recipe handlers / overlay) and Thaumcraft 4.2.3.5 (aspects). They are only class-loaded at
  runtime when the mod is installed.
- Removed: the **CraftGuide** and **MineFactoryReloaded** integrations. Neither mod is part of
  GTNH and their APIs are not on the GTNH maven, so those classes made the build unresolvable.
- Eclipse project files (`.classpath` / `.project`) were dropped; the project is Gradle-only.

### Nether plants on nylium (Et Futurum / Netherlicious)

Before this port, world generation always placed **tilled netherrack** under spectre wheat,
quarz berry bush, hell bush and wither shrub (and plain netherrack under glowing reed / blazing
cactoid). In a GTNH nether that leaves farmland-like patches on top of the 1.16-style nylium
terrain.

Now:

- `NetherSoil` recognises nylium blocks without a compile-time dependency on either mod: a block
  counts when its registry name, unlocalised name or class name contains `nylium`. That covers
  Et Futurum's single `etfuturum:nylium` block (crimson meta 0 / warped meta 1) and
  Netherlicious' `CrimsonNylium`, `WarpedNylium`, `FoxfireNylium` and `BubblingNylium`.
- World generation never replaces the ground any more. Plants are placed only when the block
  underneath is vanilla netherrack or nylium.
- All six generated plants accept nylium as soil (`canPlaceBlockOn` / `canBlockStay`), so they do
  not pop off after a neighbour update.
- The five soil crops generate on any netherrack / nylium surface, with no lava requirement.
  The **glowing reed follows Netherlicious' Infernal Reed** instead: netherrack, nylium, soul
  soil, gravel and any `Material.rock` block (stone, blackstone, magma, nether brick, ...) are
  accepted, no lava is needed, and soul sand is no longer accepted (Infernal Reed rejects it too).
- Player farming is unchanged: seeds still have to be planted on tilled netherrack (hoe +
  netherrack), and `TilledNetherrack` keeps its own lava-based wet/dry behaviour. Only
  world-generated plants live on natural soil.

### Verification

- `gradlew build` → `build/libs/ganysnether-1.8.4.jar` (`-dev` / `-sources` alongside).
- Dedicated dev server (`gradlew runServer`, EULA goes to `run/server/eula.txt`): reaches
  `Done!`, loads `ganysnether 1.8.4` with NEI/CodeChickenCore, no mod errors.
- World-gen self-test (temporary class, removed before commit) prepared 8 nether chunks with
  **no lava anywhere**: four filled with synthetic nylium (one matched by registry name, one by
  class name) and four with plain netherrack, then ran `NetherWorldGen` over them. Result: 7
  plants (3 of them glowing reeds), 3 on nylium, 4 on netherrack, **0 on tilled netherrack**,
  all `canBlockStay` true. Reed soil checks: netherrack / nylium / stone / gravel / nether brick
  accepted, soul sand rejected — same set as Netherlicious' Infernal Reed.
