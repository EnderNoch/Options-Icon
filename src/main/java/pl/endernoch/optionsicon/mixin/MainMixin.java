package pl.endernoch.optionsicon.mixin;

import net.minecraft.client.main.Main;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.endernoch.optionsicon.Restart;

/**
 * After the game has closed (window closed, everything saved) and before the shutdown watchdog starts,
 * which would end the process 15 seconds later with a crash report.
 */
@Mixin(Main.class)
public abstract class MainMixin {
	@Inject(method = "main", at = @At(value = "INVOKE",
		target = "Lcom/mojang/blaze3d/platform/ClientShutdownWatchdog;startShutdownWatchdog(Ljava/lang/String;ZLnet/minecraft/client/Minecraft;Lnet/minecraft/client/main/GameConfig;J)V"))
	private static void optionsIcon$keepIfRestarting(CallbackInfo ci) {
		Restart.keepIfRestarting();
	}
}
