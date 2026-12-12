package dev.svrt.domiirl.recipebook.mixin.cache;

import dev.svrt.domiirl.recipebook.RecipeCacheConfig;
import net.minecraft.client.ClientRecipeBook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientRecipeBook.class)
public class RecipeManagerMixin {

	//? if >=1.21.2 {
	@Inject(method = "rebuildCollections", at = @At("TAIL"))
	//?} else {
	/*@Inject(method = "setupCollections", at = @At("TAIL"))
	*///?}
	public void applyMixin(CallbackInfo ci) {
		RecipeCacheConfig.switchScope();
	}

}
