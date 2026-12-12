package dev.svrt.domiirl.recipebook.mixin;

import dev.svrt.domiirl.recipebook.RememberRecipeBookMod;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >=26.4 {
import org.spongepowered.asm.mixin.injection.ModifyArg;
//?} else {
/*import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

import java.util.List;

@Mixin(RecipeButton.class)
public class RecipeButtonMixin {

	//? if >=26.4 {
	@ModifyArg(method = "createTooltip", index = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/Tooltip;createForItem(Ljava/util/List;Lnet/minecraft/network/chat/Component;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/client/gui/components/Tooltip;"))
	public List<Component> removeHint(List<Component> lines) {
		if (RememberRecipeBookMod.historyTabShown) {
			lines.add(Component.translatable("remember_recipe_book.history.remove_hint").withStyle(ChatFormatting.GRAY));
		}
		return lines;
	}
	//?} else {
	/*@Inject(method = "getTooltipText", at = @At("RETURN"))
	public void removeHint(CallbackInfoReturnable<List<Component>> cir) {
		if (RememberRecipeBookMod.historyTabShown) {
			cir.getReturnValue().add(Component.translatable("remember_recipe_book.history.remove_hint").withStyle(ChatFormatting.GRAY));
		}
	}
	*///?}

}
