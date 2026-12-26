package shareworld.client.screen;

import java.io.IOException;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

import shareworld.client.SessionController;
import shareworld.session.InviteCodes;

public final class JoinWorldScreen extends BaseScreen {
	private TextFieldWidget field;
	private String code = "";
	private String error = "";

	public JoinWorldScreen(Screen parent) {
		super(Text.literal("Join World"), parent);
	}

	@Override
	protected void init() {
		int x = width / 2 - 100;
		field = new TextFieldWidget(textRenderer, x, 70, 200, 20, Text.literal("Invitation Code"));
		field.setMaxLength(32);
		field.setText(code);
		field.setPlaceholder(Text.literal("SW-XXXX-XXXX"));
		field.setChangedListener(value -> {
			code = value;
			error = "";
		});
		addDrawableChild(field);
		setInitialFocus(field);

		button("Join", x, 130, 200, this::join);
		button("Back", x, 154, 200, this::close);
	}

	private void join() {
		if (!InviteCodes.isValidFormat(code)) {
			error = "Invalid code format. Use SW-XXXX-XXXX.";
			return;
		}
		try {
			if (SessionController.REGISTRY.find(code).isEmpty()) {
				error = "No active session with this code was found on this computer.";
				return;
			}
		} catch (IOException e) {
			error = "Could not read the local session list.";
			return;
		}
		client.setScreen(new ConnectingScreen(this));
	}

	@Override
	public boolean keyPressed(KeyInput input) {
		if (input.isEnter() && getFocused() == field) {
			join();
			return true;
		}
		return super.keyPressed(input);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		centered(context, "Invitation Code", 56, GRAY);
		wrapped(context, error, 100, RED);
	}
}
