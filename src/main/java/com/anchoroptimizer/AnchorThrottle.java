package com.anchoroptimizer;

import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/**
 * Spreads respawn anchor explosions over several ticks.
 *
 * Vanilla runs every anchor explosion the instant it is triggered. When many anchors go off
 * in one tick (PvP anchor bombing, farms, griefing) the server stalls. This keeps a per-tick
 * budget: explosions inside the budget run immediately exactly like vanilla, the rest queue
 * up first-in-first-out and run on the following ticks.
 *
 * All methods are called from the server thread only.
 */
public final class AnchorThrottle {
	private record Pending(ServerWorld world, BlockPos pos, String key, Runnable task) {
	}

	private static final ArrayDeque<Pending> QUEUE = new ArrayDeque<>();
	private static final Set<String> QUEUED_KEYS = new HashSet<>();

	private static int usedThisTick = 0;
	private static boolean replaying = false;

	private AnchorThrottle() {
	}

	/** Called at the start of every server tick. */
	public static void onTickStart() {
		usedThisTick = 0;
	}

	/**
	 * Called by the mixin when an anchor is about to explode.
	 *
	 * @return true if the explosion must be postponed (the mixin then cancels it and
	 * calls {@link #enqueue}); false if it may run right now.
	 */
	public static boolean shouldDefer(ServerWorld world, BlockPos pos) {
		AnchorConfig config = AnchorConfig.get();
		if (!config.enabled || replaying) {
			return false;
		}
		// Keep ordering fair: if anything is already waiting, new explosions wait too.
		if (!QUEUE.isEmpty() || usedThisTick >= config.explosionsPerTick()) {
			return true;
		}
		usedThisTick++;
		return false;
	}

	public static void enqueue(ServerWorld world, BlockPos pos, Runnable task) {
		BlockPos immutable = pos.toImmutable();
		String key = world.getRegistryKey().getValue() + "@" + immutable.asLong();
		// Players can poke a pending anchor again; only queue it once.
		if (QUEUED_KEYS.add(key)) {
			QUEUE.add(new Pending(world, immutable, key, task));
		}
	}

	/** Called at the end of every server tick: run queued explosions that fit in the budget. */
	public static void onTickEnd() {
		int limit = AnchorConfig.get().explosionsPerTick();
		while (!QUEUE.isEmpty() && usedThisTick < limit) {
			Pending next = QUEUE.poll();
			QUEUED_KEYS.remove(next.key());

			// The anchor may have been broken, or its chunk unloaded, while it waited.
			if (!next.world().getChunkManager().isChunkLoaded(next.pos().getX() >> 4, next.pos().getZ() >> 4)) {
				continue;
			}
			if (!next.world().getBlockState(next.pos()).isOf(Blocks.RESPAWN_ANCHOR)) {
				continue;
			}

			replaying = true;
			try {
				next.task().run();
			} catch (Exception e) {
				AnchorOptimizer.LOGGER.warn("Deferred anchor explosion failed at {}", next.pos(), e);
			} finally {
				replaying = false;
			}
			usedThisTick++;
		}
	}

	public static void clear() {
		QUEUE.clear();
		QUEUED_KEYS.clear();
		usedThisTick = 0;
		replaying = false;
	}

	/** Number of explosions currently waiting. Handy for debugging. */
	public static int pending() {
		return QUEUE.size();
	}
}
