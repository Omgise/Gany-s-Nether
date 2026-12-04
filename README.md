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
- World generation never replaces the ground any more; each plant stays on the block below it.
- Soil per plant (used by world generation and by the plant's own `canPlaceBlockOn` /
  `canBlockStay`, so nothing pops off after a neighbour update):
  - **spectre wheat** — vanilla netherrack or nylium;
  - **quarz berry bush, hell bush, wither shrub** — vanilla netherrack only, and only in the
    `Hell` biome (`BiomeGenBase.hell`; modded nether biomes such as Crimson Forest / Basalt
    Deltas / Soul Sand Valley are excluded);
  - **blazing cactoid** — vanilla netherrack only, only in the `Hell` biome, and only when lava
    is next to it (the original rule, except that the ground is no longer replaced with
    netherrack);
  - **glowing reed** — Netherlicious' Infernal Reed rules: netherrack, nylium, soul soil, gravel
    and any `Material.rock` block (stone, blackstone, magma, nether brick, ...), no lava needed,
    soul sand rejected (Infernal Reed rejects it too).
- Player farming is unchanged: seeds still have to be planted on tilled netherrack (hoe +
  netherrack), and `TilledNetherrack` keeps its own lava-based wet/dry behaviour. Only
  world-generated plants live on natural soil.

### Verification

- `gradlew build` → `build/libs/ganysnether-1.8.4.jar` (`-dev` / `-sources` alongside).
- Dedicated dev server (`gradlew runServer`, EULA goes to `run/server/eula.txt`): reaches
  `Done!`, loads `ganysnether 1.8.4` with NEI/CodeChickenCore, no mod errors.
- World-gen self-test (temporary class, removed before commit), running `NetherWorldGen` over
  prepared nether chunks:
  - synthetic nylium chunks, 24 with and without lava: 6 plants, **0 bushes, 0 cactoid** — only
    spectre wheat and glowing reed grow there;
  - plain netherrack without lava, 12 chunks: 9 plants, **0 cactoid**, bushes present;
  - plain netherrack with lava, 24 chunks: 17 plants including **2 blazing cactoids** and the
    three bush types;
  - no plant on tilled netherrack, no `canBlockStay` failure.
- Biome self-test (temporary class, removed before commit): forced a chunk's biome array to
  `Hell` vs `Plains` and ran the generator on netherrack:
  - Hell, no lava: 8 plants, **4 bushes** (2 quarz, 2 hell), 2 spectre wheat, 2 reeds;
  - Plains, no lava: 4 plants (spectre wheat + reed only), **0 bushes**;
  - Hell, with lava: 22 plants, **7 blazing cactoids**, 7 bushes;
  - Plains, with lava: 3 plants (spectre wheat + reed), **0 cactoids**;
  - 0 `canBlockStay` failures.
- Reed soil checks (separate run): netherrack / nylium / stone / gravel / nether brick accepted,
  soul sand rejected — same set as Netherlicious' Infernal Reed.
