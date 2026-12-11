# JJK — Performance Audit (Minecraft 26.3 / NeoForge 26.3.0.119)

This file is the running record of performance and stability work on the mod. Pass 1 (`JJK-PERF-001`..`018`) was an
audit written before implementation; all of its items have since been committed (`914ef7527`..`3ddd863e1`) and are
summarised in [Previously fixed](#previously-fixed-pass-1). Pass 2 (this document's main body, `JJK-PERF-019`..)
is measured: every number below comes from a run described in [Method](#method). Nothing in pass 2 is committed.

## Summary

| ID | Area | Severity | Status |
|---|---|---|---|
| JJK-PERF-019 | Domains — closed-domain clash teardown rebuilds the survivor's whole sphere in one tick | Critical (1.97 s freeze) | Fixed, measured |
| JJK-PERF-020 | Unlimited Void / any closed domain — sky-block renderer allocates a render state for every hidden sky block, every frame | High (client) | Fixed, measured |
| JJK-PERF-021 | Jogoat — Idle Transfiguration soul summons bypass the soul cost (unbounded mob growth) | Critical (bug) | Fixed, measured |
| JJK-PERF-022 | Disaster Plants — Forest Roots / Forest Wave entities run a projectile hit-scan every tick; roots attach to every entity type | High | Fixed, measured |
| JJK-PERF-023 | Blue — per-block allocation and explosion construction; pulled blocks drop items and outlive Blue | High | Fixed, measured |
| JJK-PERF-024 | Dismantle — every slash scans all nearby entities (incl. other slashes) and builds an explosion per block | Medium | Fixed, measured |
| JJK-PERF-025 | Boogie Woogie Shuffle — AI scans all entities in a 30-block cube every tick | Medium | Fixed |
| JJK-BUG-026 | Sukuna without a vessel type crashes the client renderer and cannot be saved | Critical (crash / data loss) | Fixed, verified |
| JJK-BUG-027 | Malevolent Shrine — a blocked cleave leaves the target permanently (and persistently) immune | High (gameplay) | Fixed, GameTest |
| JJK-BUG-029 | Spiderweb channelled by a mob crashes a dedicated server (client-only class on the server) | Critical (crash) | Fixed, verified |
| JJK-BUG-030 | Segmented entities (Body Repel, Worm Curse, Great Serpent, Rainbow Dragon) rendered with the parent's renderer — client crash | Critical (crash) | Fixed, verified |
| JJK-OBS-028 | Remaining hot spots not changed in this pass | — | Documented |

Details, evidence and before/after numbers follow. Change summaries are written to be usable as commit messages.

## Method

**Hardware/software.** Intel i9-14900HX, Linux, Java 25 (Temurin), 4 GiB heap (`-Xms4G -Xmx4G`), G1. Minecraft 26.3,
NeoForge 26.3.0.119, GeckoLib 5.5.7, Curios 17.0.2.

**Harness (kept outside the repo).** A temporary probe class (not part of the change set) adds `/jjkperf cast` (trigger
an ability on a mob) and `/jjkperf target`, records server tick time (`ServerTickEvent.Pre`→`Post`) and client frame
time (`RenderFrameEvent.Post`), samples the particle count and counts sounds played (`PlaySoundEvent`). Scenarios are
scripts of timed commands, run against a copy of the same pre-generated world (seed 8675309; plains spawn, a jungle and a
bamboo jungle) so each run starts identical.

- Server scenarios: dedicated server, `pause-when-empty-seconds=0`, JFR (`settings=profile`) plus GC log.
- Client scenarios: `runClient` with quick-play into the same world (render distance 10, simulation 8, vsync off,
  260 FPS cap), spectator camera teleported to a fixed spot, JFR on the client.
- Baseline = HEAD `3ddd863e1` + probe; after = HEAD + this pass's working-tree diff + probe. Same scripts, same world.

**Scenarios.** `idle` (600 ticks); `blue` (Gojo casts Blue ×4, 440 ticks); `shrine` (NoAI Sukuna casts Malevolent
Shrine over 20 villagers, 600 ticks); `jogo` (Jogo vs Jogo, 1200 ticks); `jogoat` (Jogoat vs Jogoat, 1200 ticks — the
maximum-stress case); `gojo_sukuna` (plains) and `gojo_sukuna_bamboo` (bamboo jungle, 1200 ticks each); `bamboo_blue`;
`allout` (eight bosses fighting, overlapping domains, 1200 ticks); client-only `void` (camera inside Unlimited Void).

**Metrics.** avg / p50 / p95 / p99 / max; "worst 1 %" = mean of the slowest 1 % of ticks or frames; "> 50 ms" = count of
ticks/frames over 50 ms. Entity counts are taken at the end of the window.

**Limitations.** One machine. Server scenarios were run once per build (the fights are AI-driven, so individual spikes
vary run-to-run; treat single-run maxima as indicative). The Unlimited Void client comparison was run three times per
build after a harness race (camera teleport not applied in some runs) was found and fixed; only runs where the probe
confirmed the camera inside the domain are used. GPU time was not measured separately.

## Results

### Server (dedicated server, tick time in ms, one run per build)

| Scenario | Build | avg | p99 | max | worst 1 % | ticks > 50 ms | entities at end |
|---|---|---:|---:|---:|---:|---:|---|
| idle | before | 1.30 | 2.84 | 5.60 | 3.78 | 0 | 25 |
| | after | 1.50 | 2.92 | 116.52 | 22.49 | 1 | 25 |
| blue | before | 5.18 | 12.57 | 66.43 | 28.72 | 1 | 226 (item 150, falling_block 51) |
| | after | 4.84 | 13.02 | 66.53 | 27.40 | 1 | 102 (item 76, falling_block 1) |
| bamboo_blue | before | 3.86 | 15.98 | 127.04 | 56.46 | 2 | 181 (item 108, falling_block 71) |
| | after | 3.16 | 10.84 | 69.99 | 28.69 | 1 | 48 (item 46) |
| shrine | before | 2.30 | 8.62 | 42.57 | 15.94 | 0 | 50 |
| | after | 2.47 | 8.65 | 56.66 | 19.50 | 1 | 50 |
| jogo vs jogo | before | 2.13 | 13.61 | 101.57 | 28.62 | 1 | 36 |
| | after | 1.97 | 11.83 | 85.24 | 21.08 | 1 | 38 |
| **jogoat vs jogoat** | before | **54.67** | 615.48 | 981.50 | 730.50 | **289** / 1200 | **5,814** |
| | after | **11.66** | 142.31 | 1152.58 | 450.95 | **31** / 1200 | **837** |
| gojo vs sukuna (plains) | before | 1.37 | 12.33 | 32.47 | 16.34 | 0 | 46 |
| | after | 4.14 | 17.66 | 95.97 | 30.43 | 1 | 540 (falling_block 293, item 223) |
| gojo vs sukuna (bamboo) | before | 8.35 | 69.85 | 128.46 | 82.98 | 30 | 1,566 (dismantle 1,011) |
| | after | 1.95 | 6.35 | 39.81 | 12.84 | 0 | 25 |
| allout (8 bosses) | before | 13.96 | 81.00 | **1966.03** | 304.39 | 30 | 1,006 |
| | after | 10.00 | 80.14 | **1310.13** | 211.50 | 31 | 366 |

Reading these honestly:

- **jogoat** is the clearest result: average tick 54.7 → 11.7 ms, ticks over 50 ms 289 → 31, live entities
  5,814 → 837, server-thread allocation 11.2 GB → 2.2 GB. The first "after" attempt crashed the dedicated server
  (JJK-BUG-029, pre-existing); the numbers are from the rerun with that fixed.
- **allout**: the 1,966 ms freeze from JJK-PERF-019 is gone. The new maximum (1,310 ms) is a different cost —
  several domains building at the same time (see JJK-OBS-028), present in the baseline too but hidden behind the larger
  freeze.
- **The two Gojo-vs-Sukuna fights are not like-for-like.** The AI chose different techniques: the plains "after" run
  had Blue pulling terrain (293 falling blocks in flight at the end), and the bamboo "after" run never escalated to mass
  Dismantle. They show no crash or freeze, not a speed-up or slow-down.
- **idle after**: a single 116 ms tick with no JJK entities present (world/GC); everything else matches the baseline.
- Blue's tick time is about the same. The change shows up in what is left behind: items 150 → 76 and falling blocks
  51 → 1 (the remaining items come from blocks broken by other means, e.g. vegetation).

### Client (integrated server + client, frame time in ms)

| Scenario | Build | avg | p95 | p99 | max | worst 1 % | frames > 50 ms | notes |
|---|---|---:|---:|---:|---:|---:|---:|---|
| idle | before | 11.02 | 15.48 | 17.80 | 29.02 | 19.44 | 0 | reference |
| **Unlimited Void** (camera inside, 3 runs each) | before | 27.8–33.8 | 54.8–58.9 | 63.8–85.5 | 369–460 | 147–167 | **131–216** | 66,419 sky block entities |
| | after | 23.9–27.3 | 37.7–39.3 | 52.3–68.4 | 320–402 | 117–143 | **12–13** | same domain, same view |
| blue | before | 8.94 | 17.78 | 22.24 | 38.43 | 24.94 | 0 | max particles 2,291 |
| | after | 8.40 | 16.24 | 20.89 | 40.86 | 23.09 | 0 | max particles 1,956 |
| shrine | before | 11.43 | 14.96 | 17.00 | 63.48 | 22.43 | 1 | baseline needed JJK-BUG-026's fix to run |
| | after | 13.33 | 22.09 | 26.49 | 53.60 | 30.03 | 1 | single run; camera re-teleported at the mark |
| jogo vs jogo | before | 11.70 | 16.97 | 23.29 | 89.71 | 30.61 | 3 | AI-driven |
| | after | 6.68 | 12.05 | 14.92 | 38.25 | 16.67 | 0 | AI-driven |
| jogoat vs jogoat | before | 8.68 | 22.41 | 42.02 | 576.49 | 71.24 | 60 | |
| | after | 8.12 | 14.26 | 40.66 | 157.72 | 67.22 | 51 | 33 JJK entity types in play |
| gojo vs sukuna (bamboo) | before | 7.11 | 11.49 | 14.03 | 22.31 | 15.78 | 0 | |
| | after | 7.23 | 11.87 | 14.58 | 29.23 | 16.80 | 0 | |

Client stability, which matters more than the frame times here:

- **Before:** the `shrine` client run crashed as soon as Sukuna was summoned (JJK-BUG-026).
- **Before:** a scenario with segmented entities crashed on the first Body Repel (JJK-BUG-030). An earlier "after"
  Jogoat client run crashed the same way, ~4 s after logging hundreds of "Maximum sound pool size 247 reached". That is
  the same pattern as the user's own crash log from 2026-12-11 11:00.
- **After:** every client scenario ran to completion, including Jogoat vs Jogoat and the segmented-entity scenario (the
  probe confirmed `body_repel` on the client while it ran).

## Findings and changes

### JJK-PERF-019 — Closed-domain clash teardown freezes the server

- **Category / severity:** Domains, server tick — Critical.
- **Location:** `entity/domain/ClosedDomainExpansionEntity.java` — `remove()`, `createBarrier()`, `tick()`.
- **Problem:** In `allout`, one tick took **1,966 ms**.
- **Evidence:** JFR samples in that second: `ClosedDomainExpansionEntity.remove → createBarrier → createBlock`, reached
  from `SorcererData.unsummonByClass ← AbilityHandler.untrigger ← SorcererGoal`, together with
  `TemporaryBlockEntity.replacePreservingInventory` and `VeilHandler.getOwner`.
- **Root cause:** When a closed domain is removed, every other closed domain overlapping it calls
  `createBarrier(true)` — an *instant* rebuild of its entire sphere (radius 32: ~137k positions, each a block-entity
  placement) inside the removing tick.
- **Correction:** The survivor re-places blocks through its normal staggered build queue (`createBarrier(false, …)`)
  and only for positions inside the removed domain's bounds — the only region the removed domain could have overwritten.
  If the survivor is still building, it restarts its full staggered build as before. The build step is now measured
  from when the build started (`buildStart`) instead of from tick 1, so a rebuild started later in the domain's life
  runs; the 20-tick integrity `check()` is skipped while a rebuild is pending so a partly rebuilt shell is not mistaken
  for a broken one.
- **Validation:** All closed-domain GameTests pass (restore, overlap, teardown). `allout` after: see Results.
- **Trade-off:** The overlap is re-sealed over up to `2 × radius` ticks (~3 s at radius 32) instead of instantly.

> perf(domain): rebuild only the overlap, staggered, when a clashing closed domain is removed (JJK-PERF-019)
>
> Removing a closed domain made every overlapping closed domain rebuild its whole sphere synchronously, a ~2 s
> server freeze at radius 32. Re-place only positions inside the removed domain's bounds through the normal staggered
> build queue, time build steps from the build start, and skip the integrity check while a rebuild is pending.

### JJK-PERF-020 — Domain sky blocks: hidden blocks pay full per-frame render cost

- **Category / severity:** Client rendering — High.
- **Location:** `client/render/block/DomainSkyBlockRenderer.java`.
- **Problem:** Standing inside Unlimited Void averaged ~31 ms/frame with 131–216 frames over 50 ms per 30 s, versus
  ~11 ms idle.
- **Evidence:** The domain contains **66,419** `DomainSkyBlockEntity` (counted on both server and client). Client JFR
  over 30 s: **30 GB** allocated on the render thread, 20 GB of it in `BlockEntityRenderState` construction
  (`createRenderState` → `Reference2ObjectOpenHashMap`) for sky blocks; 42 % of render-thread samples in
  `DomainSkyBlockRenderer.extractRenderState`, 14.5 % in `DeferredHolder` lookups of `JJKBlocks.DOMAIN_SKY` from the
  neighbour test.
- **Root cause:** Face culling was done in `extractRenderState`, which the dispatcher calls only *after* allocating a
  render state and computing light. Most sky blocks have no camera-facing exposed face, so they were allocated, lit and
  discarded every frame. The neighbour test also resolved the registry holder and did a full chunk lookup per face.
- **Correction:** Compute the visible-face mask in `shouldRender` (which runs before allocation) and reuse it in
  `extractRenderState`; compare the neighbour with `instanceof DomainSkyBlock`; read same-chunk neighbours from the
  already-resolved chunk. The visual output is unchanged (same faces, same texture; screenshots compared).
- **Validation:** Three runs per build, camera confirmed inside the domain — see Results.
- **Remaining:** Vanilla still iterates every renderable block entity in visible sections each frame (its
  `destructionProgress` lookup per block entity is now the top sample). Removing that cost requires not representing
  the domain shell as tens of thousands of block entities (e.g. baking the sky faces into section geometry or one mesh
  per domain) — an architectural change, not made here.

> perf(render): cull hidden domain sky blocks before render-state allocation (JJK-PERF-020)
>
> Sky blocks whose camera-facing faces are all covered were still given a render state, light lookup and texture
> lookup every frame (66k block entities in Unlimited Void). Decide visibility in shouldRender, test neighbours with
> instanceof and read same-chunk neighbours from the block's chunk.

### JJK-PERF-021 — Jogoat summons transfigured souls without paying for them

- **Category / severity:** Abilities / entities — Critical (unbounded growth).
- **Location:** `ability/idle_transfiguration/base/TransfiguredSoul.java`.
- **Problem:** Two Jogoats produced ~240 transfigured-soul mobs in 60 s; mob AI (`SummonEntity.aiStep`, mostly vanilla
  pathfinding) was 49 % of server-thread samples.
- **Root cause:** The soul cost is enforced in `isValid`, but `JJKAbilities.hasAbility` short-circuits for owners that
  are granted every ability (Jogoat) and never calls `isValid`, so the summon was free and repeated by the AI ~3×/s.
- **Correction:** `isTriggerable` also requires `getTransfiguredSouls() >= getSoulCost()`.
- **Gameplay:** Brings Jogoat in line with every other user of the technique; Jogoat can still summon souls once it has
  collected them.

> fix(idle-transfiguration): enforce soul cost for owners that bypass isValid (JJK-PERF-021)

### JJK-PERF-022 — Forest Roots / Forest Wave

- **Category / severity:** Abilities / entities — High.
- **Location:** `ability/disaster_plants/ForestRoots.java`, `entity/effect/ForestRootsEntity.java`,
  `entity/effect/ForestWaveEntity.java`.
- **Problem:** In `jogoat`, ~600 `forest_wave` and ~600 `forest_roots` entities; 15 % of server samples in their ticks.
- **Root cause:** Both extend `JujutsuProjectile`, whose tick runs a projectile hit-scan against nearby entities each
  tick — O(N²) when hundreds are packed together — although they are stationary and have no `onHit`. Forest Roots also
  attached a roots entity to *every* entity in range: items, falling blocks, projectiles and other Forest Wave entities.
- **Correction:** `isProjectile()` returns `false` for both; Forest Roots only targets `LivingEntity`.

> perf(disaster-plants): skip projectile hit-scan for stationary plant entities; root only living entities (JJK-PERF-022)

### JJK-PERF-023 — Blue

- **Category / severity:** Abilities / world — High.
- **Location:** `entity/projectile/BlueProjectile.java`.
- **Problem:** Blue tick p99 12.6 ms, max 66 ms; after four casts, 150 item entities and 51 falling blocks remained.
- **Evidence:** `pullBlocks` 9.5 % and `breakBlocks` 7.9 % of server samples; allocation dominated by `BlockPos`,
  `Vec3`, `AABB` and a new `ServerExplosion` per block checked.
- **Root cause:** One `ServerExplosion` and several immutable objects per candidate block; `Math.sqrt(Math.pow…)` per
  block. Pulled blocks are `FallingBlockEntity` with `noPhysics`; any not absorbed when Blue ends keep drifting through
  terrain for 600 ticks and then drop as items, although Blue destroys blocks with `dropBlock = false`. The code also
  re-added an entity that `FallingBlockEntity.fall` had already added.
- **Correction:** Squared-distance test with a mutable position, one destroy-check explosion per pass, `dropItem = false`
  on pulled blocks, discard leftover pulled blocks when Blue is removed, drop the redundant `addFreshEntity`.
- **Behaviour change (approved):** pulled blocks still in flight now disappear when Blue ends instead of drifting
  through the ground for 30 s and turning into item drops. A closer match to the anime would be restoring gravity on
  release so debris falls; not done, as it brings back leftover blocks.

> perf(blue): reuse destroy check and mutable positions; stop pulled blocks outliving Blue as item drops (JJK-PERF-023)

### JJK-PERF-024 — Dismantle

- **Location:** `entity/projectile/DismantleProjectile.java` `getHits`.
- **Problem / root cause:** `gojo_sukuna_bamboo` ended with 1,011 dismantle entities. Each slash queried *all* entities
  in a 16-block cube (mostly other slashes, items and falling blocks) although only living entities are acted on, and
  built a `ServerExplosion` per destructible-block check.
- **Correction:** Query `LivingEntity` only; one lazily created explosion per pass.

> perf(dismantle): query only living targets and reuse one destroy check per pass (JJK-PERF-024)

### JJK-PERF-025 — Boogie Woogie Shuffle AI trigger

- **Location:** `ability/boogie_woogie/Shuffle.java` `shouldTrigger`.
- **Problem:** Called every AI tick; built the full list of swappable entities in a 30-block cube (each with a
  line-of-sight raycast) only to test whether the current target is in it. `Shuffle` + `SwapSelf.canSwap` were 3 % of
  `jogoat` server samples and 430 MB of allocation.
- **Correction:** Roll the 1/40 chance first, then test only the target (same range box, same `canSwap`). Equivalent
  result.

> perf(boogie-woogie): test only the current target in Shuffle.shouldTrigger (JJK-PERF-025)

### JJK-BUG-026 — Sukuna without a vessel type

- **Location:** `entity/sorcerer/SukunaEntity.java`, `client/render/entity/sorcerer/SukunaRenderer.java`.
- **Problem:** A Sukuna that was summoned (not created from a vessel) has an empty `entity` field. `getEntity()` called
  `orElseThrow()`: `addAdditionalSaveData` threw, so the entity could not be saved, and on the client `SukunaRenderer`
  threw during render-state extraction — **the client crashed** (`NoSuchElementException`, "Extracting render state for
  an entity in world") as soon as such a Sukuna was in view (reproduced in the `shrine` client scenario).
- **Correction:** `getEntity()` returns `null` for an empty/unknown type; save writes the raw string; the renderer falls
  back to the default skin. The renderer also cached nothing before — it constructed a new vessel mob every frame — and
  now keeps one per Sukuna (`WeakHashMap`).
- **Validation:** GameTest `sukuna_without_vessel_type_saves`; the `shrine` client scenario now runs to completion.

> fix(sukuna): tolerate a missing vessel type when saving and rendering (JJK-BUG-026)

### JJK-BUG-027 — Malevolent Shrine permanent immunity

- **Location:** `ability/shrine/MalevolentShrine.java`, `ability/shrine/Cleave.java`, `data/registry/JJKAttachmentTypes.java`.
- **Problem:** The shrine marks a target `CLEAVED` while a cleave is running; the flag was cleared only after a
  *successful* hurt of a Mob/Player. If the hit was blocked (Infinity, invulnerability, owner died/unloaded before the
  delayed damage) the flag stayed set forever, and it was serialized, so the target stayed immune to the shrine even
  after a restart.
- **Correction:** `CLEAVED` is now a transient game-time deadline (`time + Cleave.DURATION + 1`) instead of a saved
  boolean. A legacy saved boolean is ignored on load (logged by NeoForge), which removes existing stuck immunity.
- **Validation:** GameTest `malevolent_shrine_recleaves_after_blocked_hit` (an invulnerable target must be cleaved again
  after `Cleave.DURATION`); `MigrationSmokeTests` updated to assert that the legacy flag no longer survives loading. The
  new test was not run against the old code: it uses the new `Long` attachment and `Cleave.DURATION`, which the old code
  lacks.

> fix(shrine): make the cleave guard a transient deadline so blocked hits cannot grant permanent immunity (JJK-BUG-027)

### JJK-BUG-029 — Spiderweb crashes a dedicated server

- **Location:** `ability/shrine/Spiderweb.java` `run`.
- **Problem:** `run` called `ClientWrapper.setOverlayMessage` for every owner on both sides. When a mob (Sukuna, Jogoat)
  channelled Spiderweb on a dedicated server, the server crashed (`ClassNotFoundException:
  net.minecraft.client.multiplayer.ClientLevel`, "Ticking entity"), as happened in the `jogoat` server run. In
  singleplayer, a mob's charge percentage was written to the player's HUD from the server thread.
- **Correction:** Show the charge message only for a player on the client, like `BodyRepel`, `FerociousBodyRepel` and
  `Slam`. The stun and swing still apply to every owner. No other unguarded `ClientWrapper` call exists outside
  client-bound packet handlers.
- **Validation:** The `jogoat` server scenario that crashed now completes.

> fix(spiderweb): only show the charge overlay for a client-side player (JJK-BUG-029)

### JJK-BUG-030 — Part entities rendered by the parent's renderer

- **Location:** `mixin/client/EntityRenderDispatcherMixin.java`, `mixin/client/EntityRendererMixin.java`.
- **Problem:** The client crashed with `NullPointerException` in `BodyRepelRenderer.preRenderPass` ("data is null")
  whenever Body Repel's segments were rendered.
- **Root cause:** Part entities report their parent's entity type, so `EntityRenderDispatcher.getRenderer(state)` returns
  the *parent's* renderer for a part's render state. JJK fixes this by tagging part states with
  `RENDERER_OVERRIDE` in a mixin on `EntityRenderer.createRenderState(Entity, float)`. GeckoLib's `GeoEntityRenderer`
  overrides that method (as `final`) without calling super, so the tag was never set for GeckoLib part renderers:
  Body Repel, Worm Curse, Great Serpent and Rainbow Dragon segments. The parent renderer then read its own data ticket
  from the segment's state. That crashes for Body Repel; for the others it silently uses the wrong renderer.
- **Correction:** Tag part-entity states at `EntityRenderDispatcher.extractEntity`, which every renderer's state passes
  through. The `EntityRenderer` mixin keeps only its `SkinRenderer` case.
- **Validation:** Segment scenario (Worm Curse, Great Serpent, Rainbow Dragon, Jogoat casting Body Repel at the
  camera): crashed before the fix, completed after it, with `body_repel` confirmed on the client.

> fix(render): tag part-entity render states at dispatcher extraction so GeckoLib part renderers are used (JJK-BUG-030)

### JJK-OBS-028 — Investigated, not changed

- **Jogoat vs Jogoat is still over budget** (11.7 ms average, 31 ticks over 50 ms per minute, max 1.15 s). 44 % of
  server samples are summon AI (`SummonEntity.aiStep`: Nue Totality, cursed spirits, Rika), mostly vanilla pathfinding.
  Further gains need design decisions such as caps on concurrent summons per owner or AI cast throttles. Those are
  gameplay changes and need approval.
- **Closed-domain build bursts** (the remaining `allout` spike). A radius-32 domain places ~137k blocks over ~30 build
  steps, peaking at several thousand block-entity placements in one tick. Several domains opening together stack up.
  Spreading each step over two ticks would halve the peak while still finishing before the domain counts as complete
  (`2 × radius` ticks). That makes the visible expansion about twice as slow, so it needs approval.
- **Domain shell as block entities.** Even after JJK-PERF-020, vanilla walks every sky block entity in view each
  frame. A real fix renders the shell as section geometry or one mesh per domain: an architectural change.
- **Cleave sounds.** Cleave plays 12 sounds per target per hit, 10 of them at volume 0.005 (inaudible, but still sent:
  vanilla's send radius is 16 blocks for any volume ≤ 1). The client scenario could not confirm hits in view, so the
  client cost is unmeasured. Not changed: removing them is an audio change.
- **Sound-pool exhaustion** ("Maximum sound pool size 247 reached"): seen in the user's 11:00 session log (6,097 lines)
  and in one of three Jogoat client runs here, both times just before the JJK-BUG-030 crash. The rerun after the fix
  had none. The top measured sources in Jogoat fights are vanilla explosion and block-break sounds
  (`entity.generic.explode` 140–361 per 60 s). Reducing them is an audio trade-off and was not made.
- **`ExplosionHandler`** (5 % of `jogoat` samples) and the open-domain `onHitNonLiving` scan (~0.6 ms/tick under
  Malevolent Shrine) were profiled; both are already incremental after pass 1 and were left as is.
- **`Infinity.FrozenProjectileData.tick`** returns instead of continuing when a capability is missing; not reachable with
  current callers, left unchanged.
- **JFR attribution note:** client samples labelled `ServerChunkCache.getChunk` under `ClientLevel` calls were checked
  with an in-game probe (no server block entities reached the client renderer); they are a profiler attribution
  artifact, not a threading bug.

## Previously fixed (pass 1)

All committed; see `git log 914ef7527^..3ddd863e1`.

| ID | Summary | Commit(s) |
|---|---|---|
| JJK-PERF-001 | Open-domain scan and `VeilHandler` lookups hoisted | `f79c5c4b2` |
| JJK-PERF-002 | Domain/veil blocks no longer tick; `DOMAIN_AIR` without block entities | `865935cba`, `19cc5bf4e` |
| JJK-PERF-003 | Technique ability sets cached; allocation-free `hasAbility` | `db7c215ed` |
| JJK-PERF-004 | Capability cached per entity; hot-path allocation removed | `914ef7527`, `23a656f95` |
| JJK-PERF-005 | Domain/veil layer re-scans and packet floods | `b30d26ddb` |
| JJK-PERF-006 | Batched destruction checks, `ServerExplosion` reuse | `ce5d697b6` |
| JJK-PERF-007 | Client mixins guarded | `34aa6ec9d` |
| JJK-PERF-008 | Occluded sky faces culled; renderer particles moved to tick | `c70063262` |
| JJK-PERF-009 | Sorcerer data tick gating, offline player reads | `ce51bdc0d` |
| JJK-PERF-010 | Server-side particle loops guarded | `2d728a0ac` |
| JJK-PERF-011 | Infinity/DA saved data dirtiness | `e5c2e4d5c` |
| JJK-PERF-012 | Visual sync packets binary-encoded and scoped; CME on encode fixed | `f689ac131`, `3ddd863e1` |
| JJK-PERF-013 | HUD/Curios allocations | `c26f9c786` |
| JJK-PERF-014 | Battle index for experience | `67ce691c4` |
| JJK-PERF-015 | Mission/spawner scans | `f2c16138e` |
| JJK-PERF-016 | Rigid-body slicing physics | `9b06cab80` |
| JJK-PERF-017 | Duplicate goal creation, target pre-filter | `f4feeff81` |
| JJK-PERF-018 | Gradle daemon/cache/parallel | `75fda51a3` |
