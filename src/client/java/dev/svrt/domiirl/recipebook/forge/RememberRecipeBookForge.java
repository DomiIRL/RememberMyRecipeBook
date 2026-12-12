//? if forge {
/*package dev.svrt.domiirl.recipebook.forge;

import dev.svrt.domiirl.recipebook.RememberRecipeBookMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(RememberRecipeBookMod.MOD_ID)
public class RememberRecipeBookForge {

	//? if >=1.19 {
	public RememberRecipeBookForge(FMLJavaModLoadingContext context) {
	//?} else {
	/^// Forge 40 only calls a no-argument mod constructor
	public RememberRecipeBookForge() {
		FMLJavaModLoadingContext context = FMLJavaModLoadingContext.get();
	^///?}
		// Forge has no client-only mod entrypoint; the call is only linked on the client, so the server never loads the screen classes
		if (FMLEnvironment.dist == Dist.CLIENT) {
			RememberRecipeBookForgeClient.init(context);
		}
	}

}
*///?}
