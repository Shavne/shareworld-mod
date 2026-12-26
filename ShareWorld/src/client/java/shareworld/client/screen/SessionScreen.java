package shareworld.client.screen;

import java.io.IOException;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import shareworld.client.SessionController;
import shareworld.session.Session;

/** Shows the owner's current invitation code. */
public final class SessionScreen extends BaseScreen {
	private Session session;

	public SessionScreen(Screen parent, Session session) {
		super(Text.literal("ShareWorld Session"), parent);
		this.session = session;
	}

	@Override
	protected void init() {
		try {
			session = SessionController.REGISTRY.own().orElse(session);
		} catch (IOException ignored) {
			// Keep showing the code we already have.
		}
		int x = width / 2 - 100;
		ButtonWidget[] copy = new ButtonWidget[1];
		copy[0] = button("Copy Code", x, height / 2 + 20, 200, () -> {
			client.keyboard.setClipboard(session.code());
			copy[0].setMessage(Text.literal("Copied!"));
		});
		button("Done", x, height / 2 + 44, 200, this::close);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		centered(context, "World: " + session.worldName(), height / 2 - 40, GRAY);
		centered(context, "Maximum Players: " + session.maxPlayers(), height / 2 - 27, GRAY);
		centered(context, session.code(), height / 2 - 6, GREEN);
	}
}
