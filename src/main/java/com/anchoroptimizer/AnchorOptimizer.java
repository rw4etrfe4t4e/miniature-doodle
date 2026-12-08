package com.anchoroptimizer;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AnchorOptimizer implements ModInitializer {
	public static final String MOD_ID = "anchor_optimizer";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		AnchorConfig.load();

		ServerTickEvents.START_SERVER_TICK.register(server -> AnchorThrottle.onTickStart());
		ServerTickEvents.END_SERVER_TICK.register(server -> AnchorThrottle.onTickEnd());
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> AnchorThrottle.clear());

		LOGGER.info("Anchor Optimizer loaded ({}x speed, {} anchor explosions per tick)",
				AnchorConfig.get().speed, AnchorConfig.get().explosionsPerTick());
	}
}
