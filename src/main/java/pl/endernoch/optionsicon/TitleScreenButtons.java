package pl.endernoch.optionsicon;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.FriendsButton;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;

/** Swaps the title screen's Options button for Restart Game and adds Options as an icon to the icon row. */
final class TitleScreenButtons {
	private static final Identifier SPRITE = Identifier.fromNamespaceAndPath(OptionsIcon.MOD_ID, "icon/options");
	private static final int SIZE = 20;
	private static final int GAP = 4;

	private TitleScreenButtons() {
	}

	static void apply(Minecraft minecraft, Screen screen) {
		if (!Config.get().iconInRow) {
			return;
		}
		List<AbstractWidget> widgets = Screens.getWidgets(screen);

		int optionsIndex = -1;
		for (int i = 0; i < widgets.size(); i++) {
			if (hasKey(widgets.get(i), "menu.options")) {
				optionsIndex = i;
				break;
			}
		}
		if (optionsIndex < 0) {
			return;
		}

		AbstractWidget options = widgets.get(optionsIndex);
		AbstractWidget restart;
		if (Config.get().restartButton) {
			restart = Button.builder(Component.translatable("options-icon.restart"), button -> Restart.restart())
				.bounds(options.getX(), options.getY(), options.getWidth(), options.getHeight())
				.build();
			widgets.set(optionsIndex, restart);
		} else {
			// No Restart Game: Quit Game takes the whole width of the row it shared with Options.
			widgets.remove(optionsIndex);
			restart = options;
			for (AbstractWidget widget : widgets) {
				if (hasKey(widget, "menu.quit") && widget.getY() == options.getY()) {
					int left = Math.min(options.getX(), widget.getX());
					int right = Math.max(options.getRight(), widget.getRight());
					widget.setX(left);
					widget.setWidth(right - left);
					restart = widget;
					break;
				}
			}
		}

		List<AbstractWidget> row = findRow(widgets);

		Component name = Component.translatable("options.title");
		SpriteIconButton icon = SpriteIconButton.builder(
				name, button -> minecraft.gui.setScreen(new OptionsScreen(screen, minecraft.options)), true)
			.width(SIZE)
			.sprite(SPRITE, 15, 15)
			.build();
		icon.setTooltip(Tooltip.create(name));
		widgets.add(icon);

		if (row == null) {
			// No icon row (another mod removed it): put the icon left of Restart Game (or Quit Game).
			icon.setPosition(restart.getX() - SIZE - GAP, restart.getY());
			return;
		}

		int y = row.getFirst().getY();
		int center = (row.getFirst().getX() + row.getLast().getRight()) / 2;
		row.add(insertIndex(row, Config.get().position), icon);

		int total = row.size() * SIZE + (row.size() - 1) * GAP;
		int x = center - total / 2;
		for (AbstractWidget widget : row) {
			widget.setPosition(x, y);
			x += SIZE + GAP;
		}
	}

	/** The longest row of 20x20 buttons on one height (at least 3), sorted left to right. */
	private static List<AbstractWidget> findRow(List<AbstractWidget> widgets) {
		Map<Integer, List<AbstractWidget>> rowsByY = new HashMap<>();
		for (AbstractWidget widget : widgets) {
			if (widget.isVisible() && widget.getWidth() == SIZE && widget.getHeight() == SIZE) {
				rowsByY.computeIfAbsent(widget.getY(), y -> new ArrayList<>()).add(widget);
			}
		}
		List<AbstractWidget> row = rowsByY.values().stream()
			.filter(list -> list.size() >= 3)
			.max(Comparator.comparingInt(List::size))
			.orElse(null);
		if (row != null) {
			row.sort(Comparator.comparingInt(AbstractWidget::getX));
		}
		return row;
	}

	private static int insertIndex(List<AbstractWidget> row, Config.Position position) {
		return switch (position) {
			case FIRST -> 0;
			case LAST -> row.size();
			case AFTER_GAME -> {
				int index = 0;
				for (int i = 0; i < row.size(); i++) {
					if (isGameIcon(row.get(i))) {
						index = i + 1;
					}
				}
				yield index;
			}
		};
	}

	/** The game's own icons in the row: friends, language and accessibility. */
	private static boolean isGameIcon(AbstractWidget widget) {
		return widget instanceof FriendsButton
			|| hasKey(widget, "options.language")
			|| hasKey(widget, "options.accessibility");
	}

	private static boolean hasKey(AbstractWidget widget, String key) {
		return widget.getMessage().getContents() instanceof TranslatableContents contents && contents.getKey().equals(key);
	}
}
