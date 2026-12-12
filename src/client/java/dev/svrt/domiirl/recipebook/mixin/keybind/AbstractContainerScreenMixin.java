package dev.svrt.domiirl.recipebook.mixin.keybind;

import dev.svrt.domiirl.recipebook.RecipeBookAccess;
import dev.svrt.domiirl.recipebook.RecipeCacheConfig;
import dev.svrt.domiirl.recipebook.WorkstationMemory;
import dev.svrt.domiirl.recipebook.config.RecipeBookOptions;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if <1.21.2 {
/*import dev.svrt.domiirl.recipebook.RememberRecipeBookMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

	@Shadow @Final protected AbstractContainerMenu menu;

	@Unique private String handledInputs = "";

	//? if <1.21.2 {
	/*// Vanilla's own from 26.4: the key repeats the last recipe while the book is open and the search does not take the key
	@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
	public void repeatLastRecipe(int i, int j, int k, CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this instanceof RecipeUpdateListener listener && RememberRecipeBookMod.matches(RememberRecipeBookMod.repeatRecipeKeyBind, i, j)) {
			RecipeBookComponent component = listener.getRecipeBookComponent();
			RecipeBookAccess access = (RecipeBookAccess) component;
			Minecraft minecraft = Minecraft.getInstance();
			if (component.isVisible() && !minecraft.player.isSpectator() && !access.rememberRecipeBook$isSearchFocused()
					&& access.rememberRecipeBook$repeatLastRecipe(RememberRecipeBookMod.hasShiftDown())) {
				cir.setReturnValue(true);
			}
		}
	}
	*///?}

	@Inject(method = "removed", at = @At("HEAD"))
	public void saveOnClose(CallbackInfo ci) {
		boolean recipeBook = false;
		for (GuiEventListener child : ((AbstractContainerScreen<?>) (Object) this).children()) {
			if (child instanceof RecipeBookAccess access) {
				access.rememberRecipeBook$commitSearch();
				recipeBook = true;
			}
		}
		if (recipeBook && RecipeBookOptions.SAVE_ON_CLOSE.value) {
			RecipeCacheConfig.saveCache();
		}
	}

	@Inject(method = "containerTick", at = @At("HEAD"))
	public void rememberWorkstation(CallbackInfo ci) {
		handledInputs = WorkstationMemory.tick(menu, handledInputs);
	}

}
