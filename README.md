# Anchor Optimizer

A Fabric mod for Minecraft 1.21.11 that reduces lag from respawn anchor explosions.

## What it does

Vanilla runs every respawn anchor explosion the instant it is triggered. If many anchors go off in the same tick, the server stalls. Anchor Optimizer gives the server a per-tick explosion budget:

- Explosions inside the budget run immediately, exactly like vanilla.
- Extra explosions wait in a first-in-first-out queue and run over the next few ticks.
- A queued anchor that gets broken, or whose chunk unloads, is dropped from the queue.

## Anchor speed menu

Type `/anchoroptimizer` in chat to open the menu.

| Setting | Meaning |
| --- | --- |
| Optimization ON/OFF | Master switch. OFF restores vanilla behaviour. |
| Anchor speed 1x / 2x / 4x / 8x | Multiplies how many anchor explosions are allowed per tick. |

The default is **2x** (8 explosions per tick). Lower speeds are smoother but delay big anchor chains more; higher speeds are closer to vanilla. Press Done to save.

In singleplayer the change applies immediately. On a dedicated server, edit `config/anchor_optimizer.json` on the server and restart:

```json
{
  "enabled": true,
  "baseExplosionsPerTick": 4,
  "speed": 2
}
```

## Building

You need JDK 21 and Gradle (or a Gradle wrapper).

```
gradle wrapper      # only if the project has no wrapper yet
./gradlew build
```

The mod jar is `build/libs/anchor-optimizer-1.0.0.jar`. Put it in your `mods` folder together with Fabric API.

If Gradle can't resolve the Loom or Fabric Loader version in `build.gradle` / `gradle.properties`, replace them with the latest values for 1.21.11 from https://fabricmc.net/develop.

## Notes

- The mixin targets the private method `RespawnAnchorBlock.explode(BlockState, ServerWorld, BlockPos)` using Yarn 1.21.11 names.
- Explosions that are queued are delayed by a few ticks, so this changes timing slightly compared with vanilla. That is the trade-off for avoiding lag spikes.
