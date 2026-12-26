package shareworld.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

/** Shared title, parent navigation and small helpers. */
abstract class BaseScreen extends Screen {
	protected static final int WHITE = 0xFFFFFFFF;
	protected static final int GRAY = 0xFFAAAAAA;
	protected static final int RED = 0xFFFF5555;
	protected static final int GREEN = 0xFF55FF55;

	protected final Screen parent;

	protected BaseScreen(Text title, Screen parent) {
		super(title);
		this.parent = parent;
	}

	protected ButtonWidget button(String label, int x, int y, int width, Runnable action) {
		return addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
				.dimensions(x, y, width, 20)
				.build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, WHITE);
	}

	protected void centered(DrawContext context, String text, int y, int color) {
		context.drawCenteredTextWithShadow(textRenderer, Text.literal(text), width / 2, y, color);
	}

	protected void wrapped(DrawContext context, String text, int y, int color) {
		for (OrderedText line : textRenderer.wrapLines(Text.literal(text), Math.min(300, width - 20))) {
			context.drawCenteredTextWithShadow(textRenderer, line, width / 2, y, color);
			y += 11;
		}
	}

	@Override
	public void close() {
		client.setScreen(parent);
	}
}
