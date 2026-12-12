package dev.svrt.domiirl.recipebook.mixin;

import dev.svrt.domiirl.recipebook.WorkstationMemory;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {

	@Inject(method = "handleInventoryButtonClick", at = @At("HEAD"))
	public void rememberWorkstationPick(int containerId, int buttonId, CallbackInfo ci) {
		WorkstationMemory.recordClick(containerId, buttonId);
	}

}
