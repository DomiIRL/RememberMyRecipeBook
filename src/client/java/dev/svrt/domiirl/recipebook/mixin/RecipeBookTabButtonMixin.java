//? if <1.21.2 {
/*package dev.svrt.domiirl.recipebook.mixin;

import dev.svrt.domiirl.recipebook.gui.HistoryTabButton;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.client.gui.screens.recipebook.RecipeBookTabButton;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

// Before 1.21.2 a tab draws the icons of its category, which for the history tab is the search category
@Mixin(RecipeBookTabButton.class)
public class RecipeBookTabButtonMixin {

	@Redirect(method = "renderIcon", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/RecipeBookCategories;getIconItems()Ljava/util/List;"))
	public List<ItemStack> historyIcon(RecipeBookCategories category) {
		if ((Object) this instanceof HistoryTabButton) {
			return List.of(new ItemStack(Items.CLOCK));
		}
		return category.getIconItems();
	}

}
*///?}
