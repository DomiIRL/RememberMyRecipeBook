package dev.svrt.domiirl.recipebook;

public interface RecipeBookAccess {

	boolean rememberRecipeBook$isSearchFocused();

	void rememberRecipeBook$commitSearch();

	//? if <1.21.2 {
	/*boolean rememberRecipeBook$repeatLastRecipe(boolean placeAll);
	*///?}

}
