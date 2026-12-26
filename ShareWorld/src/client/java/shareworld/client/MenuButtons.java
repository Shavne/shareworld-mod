package shareworld.client;

import java.io.IOException;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Identifier;

import shareworld.client.screen.MainScreen;
import shareworld.client.screen.SessionScreen;

final class MenuButtons {
	private static final Identifier CUBE = Identifier.of("shareworld", "textures/cube.png");

	private MenuButtons() {
	}

	/** Splits the Multiplayer row: Multiplayer on the left, ShareWorld on the right. */
	static void addToTitleScreen(MinecraftClient client, Screen screen) {
		ClickableWidget multiplayer = null;
		for (ClickableWidget widget : Screens.getButtons(screen)) {
			if (widget.getMessage().getContent() instanceof TranslatableTextContent text
					&& text.getKey().equals("menu.multiplayer")) {
				multiplayer = widget;
				break;
			}
		}

		int x = screen.width / 2 + 104;
		int y = screen.height / 4 + 72;
		if (multiplayer != null) {
			int half = (multiplayer.getWidth() - 4) / 2;
			multiplayer.setWidth(half);
			x = multiplayer.getX() + half + 4;
			y = multiplayer.getY();
		}

		ButtonWidget button = ButtonWidget.builder(Text.literal("ShareWorld"),
						b -> client.setScreen(new MainScreen(screen)))
				.dimensions(x, y, 98, 20)
				.tooltip(Tooltip.of(Text.literal("Share a world with an invitation code")))
				.build();
		Screens.getButtons(screen).add(button);

		ScreenEvents.afterRender(screen).register((s, context, mouseX, mouseY, delta) ->
				context.drawTexture(RenderPipelines.GUI_TEXTURED, CUBE,
						button.getX() + 3, button.getY() + 2, 0, 0, 16, 16, 16, 16));
	}

	/** Lets the owner see the current code while playing. */
	static void addToPauseMenu(MinecraftClient client, Screen screen) {
		try {
			SessionController.REGISTRY.own().ifPresent(session -> Screens.getButtons(screen).add(
					ButtonWidget.builder(Text.literal("ShareWorld Code"),
									b -> client.setScreen(new SessionScreen(screen, session)))
							.dimensions(4, 4, 110, 20)
							.build()));
		} catch (IOException ignored) {
			// The registry is unreadable; leave the pause menu unchanged.
		}
	}
}
