package pl.endernoch.optionsicon;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * On the title screen only: moves Options into the row of small icon buttons and puts
 * Restart Game where the Options button was. The pause menu is left alone.
 */
public class OptionsIcon implements ClientModInitializer {
	public static final String MOD_ID = "options-icon";
	public static final Logger LOGGER = LoggerFactory.getLogger("Options Icon");

	/** Runs after the other mods' title screen changes (Mod Menu's icon among them). */
	private static final Identifier LATE_PHASE = Identifier.fromNamespaceAndPath(MOD_ID, "after_other_mods");

	@Override
	public void onInitializeClient() {
		Restart.watchKeeper();
		ScreenEvents.AFTER_INIT.addPhaseOrdering(Event.DEFAULT_PHASE, LATE_PHASE);
		ScreenEvents.AFTER_INIT.register(LATE_PHASE, (client, screen, width, height) -> {
			if (screen instanceof TitleScreen) {
				TitleScreenButtons.apply(client, screen);
			}
		});
	}
}
