package shareworld.client;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.TitleScreen;

public final class ShareWorldClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof TitleScreen) {
				SessionController.cancelPending();
				MenuButtons.addToTitleScreen(client, screen);
			} else if (screen instanceof GameMenuScreen) {
				MenuButtons.addToPauseMenu(client, screen);
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(SessionController::tick);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> SessionController.close());
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> SessionController.close());

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
				dispatcher.register(literal("code").executes(context -> {
					SessionController.regenerate(context.getSource());
					return 1;
				})));
	}
}
