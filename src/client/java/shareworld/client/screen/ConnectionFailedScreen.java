package shareworld.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

final class ConnectionFailedScreen extends BaseScreen {
	ConnectionFailedScreen(Screen joinScreen) {
		super(Text.literal("Connection failed"), joinScreen);
	}

	@Override
	protected void init() {
		int x = width / 2 - 100;
		button("Try Again", x, height / 2 + 30, 200, () -> client.setScreen(new ConnectingScreen(parent)));
		button("Back", x, height / 2 + 54, 200, this::close);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		wrapped(context, "Connection failed. Your internet connection is currently unstable or unavailable. "
				+ "Please try again later.", height / 2 - 40, RED);
		wrapped(context, "(Simulated result: your network was not tested.)", height / 2 + 4, GRAY);
	}
}
