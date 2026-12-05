Gany's Nether
=============

Adds blocks and functionalities related to the Nether, such as melting blocks into lava and planting glowstone.

[Forum page](http://www.minecraftforum.net/topic/1934065-162-ganys-nether-v130-ganys-mods/)

[CursePage](http://minecraft.curseforge.com/mc-mods/222302-ganys-nether)

GTNH port (`mc1.7` branch)
--------------------------

This fork (`Omgise/Gany-s-Nether`, branch `mc1.7`) is the 1.7.10 GTNH build. Port version **1.9.9**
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
  - **spectre wheat** — any nether biome (`Hell`, Et Futurum / Netherlicious Crimson Forest,
    Warped Forest, Soul Sand Valley, ...), wherever the soil matches. Soil: nylium, Netherlicious'
    soul farmland, BoP overgrown netherrack, soul sand, soul soil, and plain netherrack; basalt /
    blackstone are **not** soil; tilled netherrack still works for player farming. Generated
    mature (stage 7), so it can be harvested right away;
  - **quarz berry bush, hell bush, wither shrub** — vanilla netherrack only, and only in the
    `Hell` biome (`BiomeGenBase.hell`; modded nether biomes such as Crimson Forest / Basalt
    Deltas / Soul Sand Valley are excluded);
  - **blazing cactoid** — vanilla netherrack only, only in the `Hell` biome, and only when lava
    is next to it (the original rule, except that the ground is no longer replaced with
    netherrack);
  - **glowing reed** — Netherlicious' Infernal Reed soil list (netherrack, nylium, **soul sand**,
    soul soil, gravel and any `Material.rock` block) **plus its root rule**: it only generates
    (and keeps standing) next to lava or Netherlicious' **SpectralDew** (matched by name, no
    compile dependency). The soil list and the dew alternative follow Netherlicious; the
    generation density stays Gany's (one placement check per chunk).
- Player farming is unchanged except that the hoe now also tills **nylium** (Et Futurum /
  Netherlicious) into tilled netherrack, alongside vanilla netherrack. Seeds still have to be
  planted on tilled netherrack, and `TilledNetherrack` keeps its own lava-based wet/dry
  behaviour. Only world-generated plants live on natural soil.
- Fertilising is unchanged from upstream: **bone meal is intentionally inert** on these crops and
  `LivingSoul` advances them by one stage per use.

### Undertaker

World generation used to accept any non-air, non-lava block as ground (`fire` included), so a
coffin could be placed on top of a fire block and appear to float one block above the
netherrack. It now requires a solid top face (`World.isSideSolid(..., UP)`), so it only spawns on
real ground.

### Functional blocks / NPE hardening

A null-safety pass over the tile-entity blocks (`ExtendedSpawner`, `MagmaticCentrifuge`,
`Reproducer`, `ThermalSmelter`, `VolcanicFurnace`, `SoulChest`, `Undertaker`,
`HorseArmourStand`):

- container blocks (soul chest, undertaker, centrifuge, reproducer, thermal smelter, volcanic
  furnace) used to feed a missing tile entity straight into
  `Container.calcRedstoneFromInventory` when a comparator was next to them; it now returns 0;
- the spawner's sneak-right-click upgrade list called `.getClass()` on `SpawnEggHelper.getEntity`
  even when it returned null (eggs from mods it does not know about); it falls back to the item
  name;
- the centrifuge now no-ops when its recipe is null or an input slot is empty instead of
  dereferencing the recipe; `RecipeInput.matches` treats a null target as "no match";
- `SpawnerUpgrade` guards the tile entity retrieved right after `setBlock`, and its tooltip /
  colour lookup no longer indexes `UpgradeType` with an out-of-range damage value;
- the GUI handler returns no GUI when the tile entity is missing (server and client), instead of
  constructing containers/guis around null;
- `FuelHandler`, `VolcanicFurnaceHandler.getBurnTime`, `ReproducerRecipes` ("is this a spawn egg",
  "egg → drop") all treat a null stack as "not applicable";
- the volcanic furnace skips bucket filling when the container has no registered fluid data;
- the spawner's tier colour is bounds-checked, and the thermal smelter's saved direction list
  ignores invalid ordinals from NBT.

### Verification

- `gradlew build` → `build/libs/ganysnether-1.9.9.jar` (`-dev` / `-sources` alongside).
- Dedicated dev server (`gradlew runServer`, EULA goes to `run/server/eula.txt`): reaches
  `Done!`, loads `ganysnether 1.9.9` with NEI/CodeChickenCore, no mod errors.
- Rules self-test (temporary classes, removed before commit), running `NetherWorldGen` over
  prepared nether chunks with the chunk biome array forced to `Hell` or `Plains`:
  - Hell + netherrack: bushes generate, **0 spectre wheat**;
  - Hell + netherrack + lava: **blazing cactoids** and bushes generate, **0 spectre wheat**;
  - Plains + netherrack: **0 bushes, 0 cactoid, 0 wheat**;
  - Hell + nylium / soul farmland / overgrown netherrack: **spectre wheat** generates;
- Spectre wheat biome test (separate run, synthetic Crimson Forest / Basalt Deltas / Soul Sand
  Valley biomes): crimson forest + nylium **2 wheat**, basalt deltas + basalt **0** (basalt is
  not soil), soul valley + soul sand **2**, Hell + netherrack **2**, Plains + stone **0**;
  0 `canBlockStay` failures.
- Spectre wheat maturity test (separate run): all 5 generated plants had stage 7 and their drops
  contained the spectre wheat item, not just seeds.
- Reed on soul sand test (separate run): soul sand counts as reed soil, `canPlaceBlockAt`
  returns true with lava next to the root and false without it; 24 soul-sand chunks produced
  5 reeds, all with `canBlockStay`.
- Reed SpectralDew test (separate run): a synthetic `spectral_dew` block next to the root makes
  `canPlaceBlockAt` true (same as lava) while nothing next to it returns false; 24 dew chunks
  produced 4 reeds, all with `canBlockStay`.
- Hoe test (separate run): a diamond hoe turned netherrack into tilled netherrack, turned nylium
  into tilled netherrack, and left stone untouched.
  - 0 `canBlockStay` failures.
- Reed lava test (separate run): `canPlaceBlockAt` is false without adjacent lava and true with
  it; 24 no-lava chunks produced **0 reeds**, 24 lava chunks produced **4 reeds**.
- Reed soil checks (separate run): netherrack / nylium / stone / gravel / nether brick accepted,
  soul sand rejected — same set as Netherlicious' Infernal Reed.
- Undertaker test (separate run): fire is not a solid top face, netherrack is; with
  `undertakerRate = 1`, 128 netherrack columns produced **128 coffins**, the 128 fire columns
  produced **0**.
- Fertiliser test (separate run): bone meal on a stage-0 spectre wheat returns false, leaves the
  stage unchanged and does not consume the item; `LivingSoul` advances exactly one stage and is
  consumed.
- NPE test (separate run): comparator override on a reproducer with its tile entity removed
  returns 0; the spawner guide with an unresolvable spawn egg (`spawn_egg` damage 200) builds
  without throwing; `getRecipe(null, null)` returns null; null fuel / burn-time / egg helpers
  return their safe defaults.
