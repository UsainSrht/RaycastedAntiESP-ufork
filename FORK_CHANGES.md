# Changes in this fork

This fork started from [Cubicake/RaycastedAntiESP](https://github.com/Cubicake/RaycastedAntiESP) at upstream commit `587168d9` ("Move ConfigLoadException to Reconfigurate") and is now maintained independently. It is no longer kept in sync with upstream. This file lists everything added or changed on top of that commit. Update it whenever the fork changes.

## Build fixes

- `packetevents` and `platform-paper` now depend on `:reconfigurate`, which the build needed after the Reconfigurate and logging extraction.
- `PaperLoggerAdapter` implements the new `PlatformLogger.debug()` method.
- `RaycastedAntiESP.onDisable` null-checks `metricsCollector`, so a failed enable no longer throws a second error on disable.

## Minecraft 26.4 support

- The test server runs 26.4. The plugin still compiles against the 1.21.4 API on Java 21, so the same jar runs on 1.21.4 through 26.4.
- `PacketEventsPaperBlockInfoResolver`: PacketEvents 2.15 throws `ArrayIndexOutOfBoundsException` when a block state ID passes the end of its table, instead of returning air. This crashed startup. The scan now stops when that happens.

## Reconciliation and eviction log spam

Symptoms: `A task was evicted from the Netty task queue due to being too old!` warnings and `Reconciliation fail: Attempted to cache packet for unknown entity` errors.

Cause: packets for an entity that no longer exists (or is bypassed) looked like they arrived before its spawn packet. They were queued as post-spawn tasks that could never run, then evicted after 16 ticks.

- **Recently destroyed entities** (`NettyData`, `PacketEntityViewController`, `PacketEventsEntityViewController`): each player remembers recently destroyed entity IDs, and trailing packets for them are dropped instead of queued. Entries expire after `EntitySpawnTask.TICKS_BEFORE_EVICTION` ticks, are capped at 16 (oldest dropped first), and are forgotten on spawn and when reconciliation state is cleared. Covered by tests in `PEEntityStateReconciliationTaskTest`.
- **Delayed bypass removal** (`EntityBypassRegistry`): `markEntityDespawned` is called from the main thread on `EntityRemoveEvent`, while Netty threads may still be handling that entity's last packets. The bypass is now kept for 10 seconds after despawn before being removed, and re-bypassing an ID cancels the pending removal. Previously the bypass dropped immediately and those trailing packets were queued and evicted.
