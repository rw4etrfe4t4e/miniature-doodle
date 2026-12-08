package com.anchoroptimizer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Settings stored in config/anchor_optimizer.json.
 *
 * "speed" is a multiplier on how many anchor explosions the server is allowed to
 * process per tick. 1x is the most conservative (smoothest, slowest), 8x is the least.
 */
public final class AnchorConfig {
	public static final int[] SPEEDS = {1, 2, 4, 8};

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("anchor_optimizer.json");

	/** Master switch. When false the mod does nothing and vanilla behaviour applies. */
	public boolean enabled = true;
	/** Anchor explosions processed per tick at 1x speed. */
	public int baseExplosionsPerTick = 4;
	/** Speed multiplier, one of SPEEDS. Defaults to 2x. */
	public int speed = 2;

	private static AnchorConfig instance = new AnchorConfig();

	public static AnchorConfig get() {
		return instance;
	}

	/** Explosions allowed per tick with the current settings. Never less than 1. */
	public int explosionsPerTick() {
		return Math.max(1, baseExplosionsPerTick) * speed;
	}

	/** Returns the next speed in the 1x -> 2x -> 4x -> 8x -> 1x cycle. */
	public static int nextSpeed(int current) {
		for (int i = 0; i < SPEEDS.length; i++) {
			if (SPEEDS[i] == current) {
				return SPEEDS[(i + 1) % SPEEDS.length];
			}
		}
		return SPEEDS[0];
	}

	private void sanitize() {
		if (baseExplosionsPerTick < 1) {
			baseExplosionsPerTick = 1;
		}
		boolean valid = false;
		for (int s : SPEEDS) {
			if (s == speed) {
				valid = true;
				break;
			}
		}
		if (!valid) {
			speed = 2;
		}
	}

	public static void load() {
		if (Files.exists(PATH)) {
			try {
				AnchorConfig loaded = GSON.fromJson(Files.readString(PATH), AnchorConfig.class);
				if (loaded != null) {
					loaded.sanitize();
					instance = loaded;
					return;
				}
			} catch (Exception e) {
				AnchorOptimizer.LOGGER.warn("Could not read {}, using defaults", PATH, e);
			}
		}
		instance = new AnchorConfig();
		save();
	}

	public static void save() {
		try {
			Files.writeString(PATH, GSON.toJson(instance));
		} catch (IOException e) {
			AnchorOptimizer.LOGGER.warn("Could not write {}", PATH, e);
		}
	}
}
