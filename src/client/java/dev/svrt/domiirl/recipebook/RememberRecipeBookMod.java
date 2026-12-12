package dev.svrt.domiirl.recipebook;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
//? if >=1.21.9 {
import net.minecraft.client.input.KeyEvent;
//?} else {
/*import net.minecraft.client.gui.screens.Screen;
*///?}
import net.minecraft.world.inventory.RecipeBookType;

import java.util.HashMap;
import java.util.Map;

public class RememberRecipeBookMod {

	public static final String MOD_ID = "remember_recipe_book";
	public static final Map<RecipeBookType, RecipeBookCache> BOOK_CACHE = new HashMap<>();
	// Set by the open recipe book, read by the recipe buttons' tooltips, which cannot reach their book
	public static boolean historyTabShown;

	//? if >=1.21.9 {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.INVENTORY;
	//?} else {
	/*private static final String CATEGORY = "key.categories.inventory";
	*///?}

	public static final KeyMapping recipeBookKeyBind = new KeyMapping(
			String.format("key.%s.recipebook", MOD_ID),
			InputConstants.KEY_R,
			CATEGORY
	);

	//? if <1.21.2 {
	/*// From 1.21.2 vanilla repeats the last recipe itself: Enter or Space, and from 26.4 its own key
	public static final KeyMapping repeatRecipeKeyBind = new KeyMapping(
			String.format("key.%s.repeat_recipe", MOD_ID),
			InputConstants.KEY_SPACE,
			CATEGORY
	);
	*///?}

	public static KeyMapping[] keyMappings() {
		//? if <1.21.2 {
		/*return new KeyMapping[] {recipeBookKeyBind, repeatRecipeKeyBind};
		*///?} else {
		return new KeyMapping[] {recipeBookKeyBind};
		//?}
	}

	public static boolean hasShiftDown() {
		//? if >=1.21.9 {
		return Minecraft.getInstance().hasShiftDown();
		//?} else {
		/*return Screen.hasShiftDown();
		*///?}
	}

	//? if >=1.21.9 {
	public static boolean matches(KeyMapping keyMapping, KeyEvent event) {
		return keyMapping.matches(event);
	}
	//?} else {
	/*public static boolean matches(KeyMapping keyMapping, int keyCode, int scanCode) {
		return keyMapping.matches(keyCode, scanCode);
	}
	*///?}

}
