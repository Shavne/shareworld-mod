package shareworld.client.screen;

import java.util.List;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.world.level.storage.LevelSummary;

import shareworld.client.SessionController;

public final class CreateWorldScreen extends BaseScreen {
	private static final int PER_PAGE = 4;
	private static final int MIN_PLAYERS = 2;
	private static final int MAX_PLAYERS = 16;

	private List<LevelSummary> worlds;
	private String error;
	private String selected;
	private String selectedName;
	private boolean loading;
	private int page;
	private int maxPlayers = 8;

	public CreateWorldScreen(Screen parent) {
		super(Text.literal("Create World"), parent);
	}

	@Override
	protected void init() {
		if (worlds == null && !loading) loadWorlds();
		int x = width / 2 - 100;

		if (worlds != null) {
			int first = page * PER_PAGE;
			for (int i = first; i < Math.min(first + PER_PAGE, worlds.size()); i++) {
				LevelSummary world = worlds.get(i);
				String name = world.getDisplayName();
				boolean chosen = world.getName().equals(selected);
				String label = textRenderer.trimToWidth(name, 170);
				button(chosen ? "> " + label + " <" : label, x, 46 + (i - first) * 22, 200, () -> {
					selected = world.getName();
					selectedName = name;
					clearAndInit();
				});
			}
			if (worlds.size() > PER_PAGE) {
				ButtonWidget previous = button("<", x - 24, 46, 20, () -> {
					page--;
					clearAndInit();
				});
				previous.active = page > 0;
				ButtonWidget next = button(">", x + 204, 46, 20, () -> {
					page++;
					clearAndInit();
				});
				next.active = (page + 1) * PER_PAGE < worlds.size();
			}
		}

		button("-", x, 150, 20, () -> {
			maxPlayers = Math.max(MIN_PLAYERS, maxPlayers - 1);
		});
		button("+", x + 180, 150, 20, () -> {
			maxPlayers = Math.min(MAX_PLAYERS, maxPlayers + 1);
		});

		ButtonWidget start = button("Start Session", x, 182, 98,
				() -> SessionController.start(client, selected, selectedName, maxPlayers,
						() -> client.setScreen(this)));
		start.active = selected != null;
		button("Cancel", x + 102, 182, 98, this::close);
	}

	private void loadWorlds() {
		loading = true;
		try {
			client.getLevelStorage().loadSummaries(client.getLevelStorage().getLevelList())
					.whenCompleteAsync((result, failure) -> {
						loading = false;
						if (failure != null) {
							worlds = List.of();
							error = "Could not load your worlds.";
						} else {
							worlds = result.stream().filter(LevelSummary::isSelectable).toList();
						}
						if (client.currentScreen == this) clearAndInit();
					}, client);
		} catch (Exception e) {
			loading = false;
			worlds = List.of();
			error = "Could not load your worlds.";
		}
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		centered(context, "Select World", 34, GRAY);
		if (error != null) {
			centered(context, error, 80, RED);
		} else if (worlds == null) {
			centered(context, "Loading worlds...", 80, GRAY);
		} else if (worlds.isEmpty()) {
			centered(context, "No worlds found. Create a single-player world first.", 80, GRAY);
		}
		centered(context, "Maximum Players: " + maxPlayers, 156, WHITE);
	}
}
