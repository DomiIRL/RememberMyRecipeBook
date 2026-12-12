package dev.svrt.domiirl.recipebook.gui;

import dev.svrt.domiirl.recipebook.RememberRecipeBookMod;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
//? if >=1.20.2 {
import net.minecraft.client.gui.components.WidgetSprites;
//?}
import net.minecraft.resources.Identifier;

public class SearchClearButton extends ImageButton {

	//? if >=1.20.2 {
	private static final WidgetSprites xIcon = new WidgetSprites(id("clear_search"), id("clear_search_highlighted"));

	public SearchClearButton(int i, int j, Button.OnPress onPress) {
		super(i, j, 7, 7, xIcon, onPress);
	}
	//?} else {
	/*private static final Identifier xIcon = id("textures/x.png");

	public SearchClearButton(int i, int j, Button.OnPress onPress) {
		super(i, j, 7, 7, 0, 0, 7, xIcon, 7, 14, onPress);
	}
	*///?}

	private static Identifier id(String path) {
		//? if >=1.21 {
		return Identifier.fromNamespaceAndPath(RememberRecipeBookMod.MOD_ID, path);
		//?} else {
		/*return new Identifier(RememberRecipeBookMod.MOD_ID, path);
		*///?}
	}

}
