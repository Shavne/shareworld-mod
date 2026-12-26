package shareworld.client;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.WorldSavePath;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import shareworld.client.screen.SessionScreen;
import shareworld.session.Session;
import shareworld.session.SessionRegistry;

/** Ties the local session registry to the running game. */
public final class SessionController {
	public static final SessionRegistry REGISTRY = SessionRegistry.createDefault();
	private static final Logger LOGGER = LoggerFactory.getLogger("ShareWorld");

	private record Pending(String folder, String name, int maxPlayers) {
	}

	private static Pending pending;

	private SessionController() {
	}

	/** Loads the chosen world. The session is opened once the player is actually in it. */
	public static void start(MinecraftClient client, String folder, String name, int maxPlayers, Runnable onCancel) {
		pending = new Pending(folder, name, maxPlayers);
		client.createIntegratedServerLoader().start(folder, () -> {
			cancelPending();
			onCancel.run();
		});
	}

	public static void cancelPending() {
		pending = null;
	}

	static void tick(MinecraftClient client) {
		if (pending == null || client.player == null || client.getServer() == null || client.currentScreen != null) {
			return;
		}
		Pending request = pending;
		pending = null;

		Path root = client.getServer().getSavePath(WorldSavePath.ROOT).toAbsolutePath().normalize();
		if (!root.getFileName().toString().equals(request.folder())) return;

		try {
			Session session = REGISTRY.open(request.folder(), request.name(), request.maxPlayers());
			chat(client, "Your world has been successfully created! Code: ", session.code());
			client.setScreen(new SessionScreen(null, session));
		} catch (IOException e) {
			LOGGER.error("Could not create session", e);
			client.inGameHud.getChatHud().addMessage(
					Text.literal("ShareWorld could not save the session.").formatted(Formatting.RED));
		}
	}

	static void regenerate(FabricClientCommandSource source) {
		try {
			Optional<Session> session = REGISTRY.regenerate();
			if (session.isPresent()) {
				source.sendFeedback(message("Your new world invitation code is: ", session.get().code()));
			} else {
				source.sendError(Text.literal("You do not have an active ShareWorld session."));
			}
		} catch (IOException e) {
			LOGGER.error("Could not regenerate code", e);
			source.sendError(Text.literal("ShareWorld could not save the new code."));
		}
	}

	public static void close() {
		try {
			REGISTRY.close();
		} catch (IOException e) {
			LOGGER.error("Could not close session", e);
		}
	}

	private static void chat(MinecraftClient client, String prefix, String code) {
		client.inGameHud.getChatHud().addMessage(message(prefix, code));
	}

	/** A chat line whose code can be clicked to copy it. */
	private static Text message(String prefix, String code) {
		MutableText link = Text.literal(code).styled(style -> style
				.withUnderline(true)
				.withClickEvent(new ClickEvent.CopyToClipboard(code))
				.withHoverEvent(new HoverEvent.ShowText(Text.literal("Click to copy"))));
		return Text.literal(prefix).append(link.formatted(Formatting.GREEN));
	}
}
