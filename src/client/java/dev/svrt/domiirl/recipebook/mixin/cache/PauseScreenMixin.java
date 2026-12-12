package dev.svrt.domiirl.recipebook.mixin.cache;

import dev.svrt.domiirl.recipebook.RecipeCacheConfig;
import net.minecraft.client.gui.screens.PauseScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public class PauseScreenMixin {

	@Inject(method = "init", at = @At("HEAD"))
	public void initMixin(CallbackInfo ci) {
		RecipeCacheConfig.saveCache();
	}

}
