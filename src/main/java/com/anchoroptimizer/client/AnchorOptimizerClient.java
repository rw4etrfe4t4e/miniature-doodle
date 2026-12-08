package com.anchoroptimizer.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;

public class AnchorOptimizerClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Type /anchoroptimizer in chat to open the anchor speed menu.
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
				dispatcher.register(ClientCommandManager.literal("anchoroptimizer").executes(context -> {
					MinecraftClient client = context.getSource().getClient();
					// Wait a tick so the chat screen closing doesn't immediately close our menu.
					client.send(() -> client.setScreen(new AnchorSpeedScreen(client.currentScreen)));
					return 1;
				})));
	}
}
