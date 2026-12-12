//? if neoforge {
/*package dev.svrt.domiirl.recipebook.neoforge;

import dev.svrt.domiirl.recipebook.RememberRecipeBookMod;
import dev.svrt.domiirl.recipebook.screen.RecipeBookOptionsScreen;
import net.neoforged.fml.common.Mod;
//? if >=1.20.5 {
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
//?} else {
/^import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.ConfigScreenHandler;
^///?}

//? if >=1.20.5 {
@Mod(value = RememberRecipeBookMod.MOD_ID, dist = Dist.CLIENT)
public class RememberRecipeBookNeoForge {

	public RememberRecipeBookNeoForge(ModContainer container) {
		container.registerExtensionPoint(IConfigScreenFactory.class, (modContainer, parent) -> new RecipeBookOptionsScreen(parent));
	}

}
//?} else {
/^// Before 20.5 there are no client-only mod entrypoints; the screen is only linked on the client
@Mod(RememberRecipeBookMod.MOD_ID)
public class RememberRecipeBookNeoForge {

	public RememberRecipeBookNeoForge() {
		if (FMLEnvironment.dist == Dist.CLIENT) {
			ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
				() -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new RecipeBookOptionsScreen(parent)));
		}
	}

}
^///?}
*///?}
