//? if <26.4 {
/*package dev.svrt.domiirl.recipebook.gui;

import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.screens.recipebook.RecipeBookTabButton;
//? if >=1.21.2 {
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
//?} else {
/^import net.minecraft.client.RecipeBookCategories;
^///?}
//? if >=1.21.11 {
import net.minecraft.client.gui.components.Button;
//?}

public class HistoryTabButton extends RecipeBookTabButton {

	//? if >=1.21.11 {
	public HistoryTabButton(RecipeBookComponent.TabInfo tabInfo, Button.OnPress onPress) {
		super(0, 0, tabInfo, onPress);
	}
	//?} else if >=1.21.2 {
	/^public HistoryTabButton(RecipeBookComponent.TabInfo tabInfo) {
		super(tabInfo);
	}
	^///?} else {
	/^public HistoryTabButton(RecipeBookCategories recipeBookCategories) {
		super(recipeBookCategories);
	}
	^///?}

	@Override
	public boolean updateVisibility(ClientRecipeBook clientRecipeBook) {
		return visible = true;
	}

}
*///?}
