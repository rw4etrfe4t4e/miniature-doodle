package com.anchoroptimizer.client;

import com.anchoroptimizer.AnchorConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * The anchor speed menu: an on/off toggle and a 1x / 2x / 4x / 8x speed cycle button.
 * Changes are written to config/anchor_optimizer.json when you press Done.
 *
 * In singleplayer the integrated server reads the same settings, so changes apply immediately.
 * On a dedicated server, edit that server's config file instead.
 */
public class AnchorSpeedScreen extends Screen {
	private final Screen parent;
	private ButtonWidget toggleButton;
	private ButtonWidget speedButton;

	public AnchorSpeedScreen(Screen parent) {
		super(Text.literal("Anchor Optimizer"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		AnchorConfig config = AnchorConfig.get();
		int w = 200;
		int h = 20;
		int x = this.width / 2 - w / 2;
		int y = this.height / 2 - 40;

		toggleButton = ButtonWidget.builder(toggleLabel(config), button -> {
			config.enabled = !config.enabled;
			button.setMessage(toggleLabel(config));
		}).dimensions(x, y, w, h).build();

		speedButton = ButtonWidget.builder(speedLabel(config), button -> {
			config.speed = AnchorConfig.nextSpeed(config.speed);
			button.setMessage(speedLabel(config));
		}).dimensions(x, y + 28, w, h).build();

		ButtonWidget done = ButtonWidget.builder(Text.literal("Done"), button -> close())
				.dimensions(x, y + 70, w, h).build();

		this.addDrawableChild(toggleButton);
		this.addDrawableChild(speedButton);
		this.addDrawableChild(done);
	}

	private static Text toggleLabel(AnchorConfig config) {
		return Text.literal("Optimization: " + (config.enabled ? "ON" : "OFF"));
	}

	private static Text speedLabel(AnchorConfig config) {
		return Text.literal("Anchor speed: " + config.speed + "x");
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		AnchorConfig config = AnchorConfig.get();
		context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 70, 0xFFFFFFFF);
		context.drawCenteredTextWithShadow(this.textRenderer,
				Text.literal("Up to " + config.explosionsPerTick() + " anchor explosions per tick"),
				this.width / 2, this.height / 2 + 100, 0xFFAAAAAA);
	}

	@Override
	public void close() {
		AnchorConfig.save();
		if (this.client != null) {
			this.client.setScreen(parent);
		}
	}
}
