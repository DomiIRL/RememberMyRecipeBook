//? if neoforge {
/*package dev.svrt.domiirl.recipebook.neoforge;

import dev.svrt.domiirl.recipebook.screen.RecipeBookOptionsScreen;
//? if >=1.20.5 {
import dev.svrt.domiirl.recipebook.RememberRecipeBookMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
//?} else {
/^import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.client.ConfigScreenHandler;
^///?}

//? if >=1.20.5 {
@Mod(value = RememberRecipeBookMod.MOD_ID, dist = Dist.CLIENT)
public class RememberRecipeBookNeoForgeClient {

	public RememberRecipeBookNeoForgeClient(ModContainer container) {
		container.registerExtensionPoint(IConfigScreenFactory.class, (modContainer, parent) -> new RecipeBookOptionsScreen(parent));
	}

}
//?} else {
/^final class RememberRecipeBookNeoForgeClient {

	private RememberRecipeBookNeoForgeClient() {
	}

	static void init() {
		ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
			() -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new RecipeBookOptionsScreen(parent)));
	}

}
^///?}
*///?}
