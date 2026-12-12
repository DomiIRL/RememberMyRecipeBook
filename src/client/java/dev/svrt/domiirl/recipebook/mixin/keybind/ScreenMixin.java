package dev.svrt.domiirl.recipebook.mixin.keybind;

import dev.svrt.domiirl.recipebook.RecipeBookAccess;
import dev.svrt.domiirl.recipebook.RememberRecipeBookMod;
import dev.svrt.domiirl.recipebook.mixin.accessor.ImageButtonAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.20.2 {
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
//?}
//? if >=1.20 {
import net.minecraft.client.gui.components.Renderable;
//?} else {
/*import net.minecraft.client.gui.components.Widget;
*///?}
//? if >=1.21.9 {
import net.minecraft.client.input.KeyEvent;
//?}
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(Screen.class)
public class ScreenMixin {

	//? if >=1.20 {
	@Shadow @Final private List<Renderable> renderables;
	//?} else {
	/*@Shadow @Final private List<Widget> renderables;
	*///?}

	@Shadow @Final private List<GuiEventListener> children;

	//? if >=1.21.9 {
	@Inject(method = "keyPressed", at = @At("TAIL"), cancellable = true)
	public void keyPressedMixin(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		if (RememberRecipeBookMod.matches(RememberRecipeBookMod.recipeBookKeyBind, event) && !isTyping()) {
			ImageButton button = findRecipeButton();
			if (button != null) {
				button.onPress(event);
				cir.setReturnValue(true);
			}
		}
	}
	//?} else {
	/*@Inject(method = "keyPressed", at = @At("TAIL"), cancellable = true)
	public void keyPressedMixin(int i, int j, int k, CallbackInfoReturnable<Boolean> cir) {
		if (RememberRecipeBookMod.matches(RememberRecipeBookMod.recipeBookKeyBind, i, j) && !isTyping()) {
			ImageButton button = findRecipeButton();
			if (button != null) {
				button.playDownSound(Minecraft.getInstance().getSoundManager());
				button.onPress();
				cir.setReturnValue(true);
			}
		}
	}
	*///?}

	@Unique
	private boolean isTyping() {
		if (((Screen) (Object) this).getFocused() instanceof EditBox) {
			return true;
		}
		for (GuiEventListener child : children) {
			if (child instanceof RecipeBookAccess recipeBook && recipeBook.rememberRecipeBook$isSearchFocused()) {
				return true;
			}
		}
		return false;
	}

	@Unique
	private ImageButton findRecipeButton() {
		//? if >=1.20 {
		for (Renderable renderable : renderables) {
		//?} else {
		/*for (Widget renderable : renderables) {
		*///?}
			if (renderable instanceof ImageButton imageButton) {
				//? if >=1.20.2 {
				if (((ImageButtonAccessor) imageButton).getSprites() == RecipeBookComponent.RECIPE_BUTTON_SPRITES) {
				//?} else {
				/*if (((ImageButtonAccessor) imageButton).getResourceLocation().toString().equals("minecraft:textures/gui/recipe_button.png")) {
				*///?}
					return imageButton;
				}
			}
		}
		return null;
	}

}
