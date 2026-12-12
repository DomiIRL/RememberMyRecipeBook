//? if forge {
/*package dev.svrt.domiirl.recipebook.forge;

import dev.svrt.domiirl.recipebook.screen.RecipeBookOptionsScreen;
//? if >=1.19 {
import net.minecraftforge.client.ConfigScreenHandler;
//?} else {
/^import net.minecraftforge.client.ConfigGuiHandler;
import net.minecraftforge.fml.ModLoadingContext;
^///?}
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

public final class RememberRecipeBookForgeClient {

	private RememberRecipeBookForgeClient() {
	}

	static void init(FMLJavaModLoadingContext context) {
		//? if >=1.19 {
		context.getContainer().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
			() -> new ConfigScreenHandler.ConfigScreenFactory(RecipeBookOptionsScreen::new));
		//?} else {
		/^ModLoadingContext.get().registerExtensionPoint(ConfigGuiHandler.ConfigGuiFactory.class,
			() -> new ConfigGuiHandler.ConfigGuiFactory((minecraft, parent) -> new RecipeBookOptionsScreen(parent)));
		^///?}
	}

}
*///?}
