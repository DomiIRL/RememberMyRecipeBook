//? if fabric {
package dev.svrt.domiirl.recipebook.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.svrt.domiirl.recipebook.screen.RecipeBookOptionsScreen;

public class RememberRecipeBookModMenu implements ModMenuApi {

	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return RecipeBookOptionsScreen::new;
	}

}
//?}
