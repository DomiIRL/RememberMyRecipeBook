package dev.svrt.domiirl.recipebook.mixin.accessor;

import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RecipeBookPage.class)
public interface RecipeBookPageAccessor {

	@Accessor("currentPage")
	int getCurrentPage();

	@Accessor("currentPage")
	void setCurrentPage(int page);

}
