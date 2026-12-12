package dev.svrt.domiirl.recipebook;

import dev.svrt.domiirl.recipebook.config.RecipeBookOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.ItemStack;
//? if >=1.19 {
import net.minecraft.core.Holder;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.level.block.entity.BannerPattern;
import java.util.List;
//?}
//? if >=1.21.2 {
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
//?}

public class WorkstationMemory {

	public static void recordClick(int containerId, int buttonId) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null) {
			return;
		}
		AbstractContainerMenu menu = minecraft.player.containerMenu;
		if (menu.containerId != containerId) {
			return;
		}
		if (menu instanceof StonecutterMenu stonecutter) {
			String input = inputKey(stonecutter);
			String result = stonecutterResult(stonecutter, buttonId);
			if (!input.isEmpty() && result != null) {
				RecipeCacheConfig.STONECUTTER.put(input, result);
			}
		}
		//? if >=1.19 {
		if (menu instanceof LoomMenu loom) {
			List<Holder<BannerPattern>> patterns = loom.getSelectablePatterns();
			if (buttonId >= 0 && buttonId < patterns.size()) {
				String pattern = patternId(patterns.get(buttonId));
				if (pattern != null) {
					RecipeCacheConfig.loomPattern = pattern;
				}
			}
		}
		//?}
	}

	// Called every tick of a workstation screen with the inputs it last handled; returns the inputs handled now
	public static String tick(AbstractContainerMenu menu, String handledInputs) {
		if (menu instanceof StonecutterMenu stonecutter) {
			String input = inputKey(stonecutter);
			if (input.equals(handledInputs) || !RecipeBookOptions.STONECUTTER_MEMORY.value) {
				return input;
			}
			String wanted = RecipeCacheConfig.STONECUTTER.get(input);
			if (wanted == null || stonecutter.getSelectedRecipeIndex() >= 0) {
				return input;
			}
			int count = stonecutterRecipeCount(stonecutter);
			if (count == 0) {
				// The recipe list follows the input a moment later
				return handledInputs;
			}
			for (int i = 0; i < count; i++) {
				if (wanted.equals(stonecutterResult(stonecutter, i))) {
					click(menu, i);
					break;
				}
			}
			return input;
		}
		//? if >=1.19 {
		if (menu instanceof LoomMenu loom) {
			String inputs = itemKey(loom.getBannerSlot().getItem()) + "|" + itemKey(loom.getDyeSlot().getItem()) + "|" + itemKey(loom.getPatternSlot().getItem());
			if (inputs.equals(handledInputs) || !RecipeBookOptions.LOOM_MEMORY.value || RecipeCacheConfig.loomPattern == null) {
				return inputs;
			}
			if (!loom.getBannerSlot().hasItem() || !loom.getDyeSlot().hasItem()) {
				return inputs;
			}
			List<Holder<BannerPattern>> patterns = loom.getSelectablePatterns();
			if (patterns.isEmpty()) {
				return handledInputs;
			}
			if (loom.getSelectedBannerPatternIndex() < 0) {
				for (int i = 0; i < patterns.size(); i++) {
					if (RecipeCacheConfig.loomPattern.equals(patternId(patterns.get(i)))) {
						click(menu, i);
						break;
					}
				}
			}
			return inputs;
		}
		//?}
		return handledInputs;
	}

	private static void click(AbstractContainerMenu menu, int buttonId) {
		Minecraft minecraft = Minecraft.getInstance();
		if (menu.clickMenuButton(minecraft.player, buttonId)) {
			minecraft.gameMode.handleInventoryButtonClick(menu.containerId, buttonId);
		}
	}

	private static String inputKey(StonecutterMenu menu) {
		return itemKey(menu.getSlot(StonecutterMenu.INPUT_SLOT).getItem());
	}

	private static String itemKey(ItemStack stack) {
		return stack.isEmpty() ? "" : RecipeCacheConfig.itemId(stack.getItem());
	}

	private static int stonecutterRecipeCount(StonecutterMenu menu) {
		//? if >=1.21.2 {
		return menu.getVisibleRecipes().entries().size();
		//?} else {
		/*return menu.getRecipes().size();
		*///?}
	}

	private static String stonecutterResult(StonecutterMenu menu, int index) {
		if (index < 0 || index >= stonecutterRecipeCount(menu)) {
			return null;
		}
		Minecraft minecraft = Minecraft.getInstance();
		//? if >=1.21.2 {
		ItemStack result = menu.getVisibleRecipes().entries().get(index).recipe().optionDisplay().resolveForFirstStack(SlotDisplayContext.fromLevel(minecraft.level));
		//?} else if >=1.20.2 {
		/*ItemStack result = menu.getRecipes().get(index).value().getResultItem(minecraft.level.registryAccess());
		*///?} else if >=1.19.4 {
		/*ItemStack result = menu.getRecipes().get(index).getResultItem(minecraft.level.registryAccess());
		*///?} else {
		/*ItemStack result = menu.getRecipes().get(index).getResultItem();
		*///?}
		return result.isEmpty() ? null : itemKey(result);
	}

	//? if >=1.19 {
	private static String patternId(Holder<BannerPattern> pattern) {
		//? if >=1.21.11 {
		return pattern.unwrapKey().map(key -> key.identifier().toString()).orElse(null);
		//?} else {
		/*return pattern.unwrapKey().map(key -> key.location().toString()).orElse(null);
		*///?}
	}
	//?}

}
