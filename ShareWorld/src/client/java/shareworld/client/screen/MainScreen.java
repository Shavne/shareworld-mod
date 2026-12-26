package shareworld.client.screen;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class MainScreen extends BaseScreen {
	public MainScreen(Screen parent) {
		super(Text.literal("ShareWorld"), parent);
	}

	@Override
	protected void init() {
		int x = width / 2 - 100;
		int y = height / 4 + 24;
		button("Create World", x, y, 200, () -> client.setScreen(new CreateWorldScreen(this)));
		button("Join World", x, y + 24, 200, () -> client.setScreen(new JoinWorldScreen(this)));
		button("Back", x, y + 60, 200, this::close);
	}
}
