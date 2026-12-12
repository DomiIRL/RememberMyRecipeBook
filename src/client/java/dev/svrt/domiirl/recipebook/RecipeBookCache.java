package dev.svrt.domiirl.recipebook;

//? if >=1.20.2 <1.21.2 {
/*import net.minecraft.world.item.crafting.RecipeHolder;
*///?} else if <1.20.2 {
/*import net.minecraft.world.item.crafting.Recipe;
*///?}

import java.util.LinkedList;
import java.util.List;

public class RecipeBookCache {

	public String search = "";
	public int page = 0;
	public int tab = 0;
	// Collection names from RecipeCacheConfig.getName, newest first
	public List<String> history = new LinkedList<>();
	//? if >=1.20.2 <1.21.2 {
	/*public RecipeHolder<?> lastRecipe;
	*///?} else if <1.20.2 {
	/*public Recipe<?> lastRecipe;
	*///?}

	public void clearHistory() {
		history.clear();
		//? if <1.21.2 {
		/*lastRecipe = null;
		*///?}
	}

}
