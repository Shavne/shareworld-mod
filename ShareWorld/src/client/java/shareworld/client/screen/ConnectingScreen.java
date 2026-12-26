package shareworld.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** A simulated connection attempt. No network traffic is involved. */
final class ConnectingScreen extends BaseScreen {
	private static final int DURATION_TICKS = 80;
	private int ticks;

	ConnectingScreen(Screen joinScreen) {
		super(Text.literal("ShareWorld"), joinScreen);
	}

	@Override
	protected void init() {
		button("Cancel", width / 2 - 100, height / 2 + 60, 200, this::close);
	}

	@Override
	public void tick() {
		if (++ticks >= DURATION_TICKS) {
			client.setScreen(new ConnectionFailedScreen(parent));
		}
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		centered(context, "Connecting to world...", height / 2 - 40, WHITE);
		centered(context, "ShareWorld is attempting to establish a connection.", height / 2 - 26, GRAY);

		int left = width / 2 - 100;
		int top = height / 2;
		context.fill(left, top, left + 200, top + 6, 0xFF333333);
		context.fill(left, top, left + 200 * ticks / DURATION_TICKS, top + 6, GREEN);
		centered(context, ".".repeat(1 + ticks / 6 % 3), top + 14, WHITE);
		centered(context, "Simulated attempt: this version has no real multiplayer.", height / 2 + 36, GRAY);
	}
}
