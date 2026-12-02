package pl.endernoch.optionsicon;

import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;

/** Settings in the look of the game's own options, like Mod Menu's button style settings. */
public class SettingsScreen extends OptionsSubScreen {
	public SettingsScreen(Screen parent) {
		super(parent, Minecraft.getInstance().options, Component.translatable("options-icon.options.title"));
	}

	@Override
	protected void addOptions() {
		Config config = Config.get();
		OptionInstance<Boolean> style = OptionInstance.createBoolean(
			"options-icon.options.style",
			OptionInstance.cachedConstantTooltip(Component.translatable("options-icon.options.style.tooltip")),
			// Cycle buttons put "Caption: " in front themselves, so only the value is returned here.
			(caption, icon) -> Component.translatable(icon ? "options-icon.options.style.icon" : "options-icon.options.style.classic"),
			config.iconInRow,
			value -> config.iconInRow = value
		);
		OptionInstance<Config.Position> position = new OptionInstance<>(
			"options-icon.options.position",
			OptionInstance.noTooltip(),
			(caption, value) -> Component.translatable("options-icon.options.position." + value.key),
			new OptionInstance.Enum<>(List.of(Config.Position.values()),
				Codec.INT.xmap(i -> Config.Position.values()[i], Config.Position::ordinal)),
			config.position,
			value -> config.position = value
		);
		OptionInstance<Boolean> restart = OptionInstance.createBoolean(
			"options-icon.options.restart",
			OptionInstance.cachedConstantTooltip(Component.translatable("options-icon.options.restart.tooltip")),
			config.restartButton,
			value -> config.restartButton = value
		);
		this.list.addBig(style);
		this.list.addBig(position);
		this.list.addBig(restart);
	}

	@Override
	public void removed() {
		Config.get().save();
	}
}
