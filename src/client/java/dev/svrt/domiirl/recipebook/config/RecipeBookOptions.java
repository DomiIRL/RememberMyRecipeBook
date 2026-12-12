package dev.svrt.domiirl.recipebook.config;

import dev.svrt.domiirl.recipebook.config.options.BooleanOption;
import dev.svrt.domiirl.recipebook.config.options.EnumOption;
import dev.svrt.domiirl.recipebook.config.options.IOption;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BlastFurnaceMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.SmokerMenu;

import java.util.List;

public class RecipeBookOptions {

	public enum AutoOpen {
		REMEMBER, OPEN, CLOSED
	}

	private static final String AUTO_OPEN_VALUES = "remember_recipe_book.auto_open.";

	public static final BooleanOption PER_SERVER = new BooleanOption("per_server", true);
	public static final BooleanOption LOCAL_ONLY = new BooleanOption("local_only", false);
	public static final BooleanOption REMEMBER_TAB = new BooleanOption("remember_tab", true);
	public static final BooleanOption REMEMBER_PAGE = new BooleanOption("remember_page", true);
	public static final BooleanOption REMEMBER_SEARCH = new BooleanOption("remember_search", true);
	public static final BooleanOption SAVE_ON_CLOSE = new BooleanOption("save_on_close", true);
	public static final BooleanOption HISTORY_ON_REOPEN = new BooleanOption("history_on_reopen", false);
	public static final BooleanOption STONECUTTER_MEMORY = new BooleanOption("stonecutter_memory", true);
	//? if >=1.19 {
	public static final BooleanOption LOOM_MEMORY = new BooleanOption("loom_memory", true);
	//?} else {
	/*// The 1.18 loom has no list of selectable patterns to pick from
	public static final BooleanOption LOOM_MEMORY = new BooleanOption("loom_memory", true).display(false);
	*///?}
	public static final EnumOption<AutoOpen> AUTO_OPEN_INVENTORY = new EnumOption<>("auto_open_inventory", AUTO_OPEN_VALUES, AutoOpen.REMEMBER);
	public static final EnumOption<AutoOpen> AUTO_OPEN_CRAFTING = new EnumOption<>("auto_open_crafting", AUTO_OPEN_VALUES, AutoOpen.REMEMBER);
	public static final EnumOption<AutoOpen> AUTO_OPEN_FURNACE = new EnumOption<>("auto_open_furnace", AUTO_OPEN_VALUES, AutoOpen.REMEMBER);
	public static final EnumOption<AutoOpen> AUTO_OPEN_BLAST_FURNACE = new EnumOption<>("auto_open_blast_furnace", AUTO_OPEN_VALUES, AutoOpen.REMEMBER);
	public static final EnumOption<AutoOpen> AUTO_OPEN_SMOKER = new EnumOption<>("auto_open_smoker", AUTO_OPEN_VALUES, AutoOpen.REMEMBER);

	public static final List<IOption> ALL = List.of(
			PER_SERVER, LOCAL_ONLY, REMEMBER_TAB, REMEMBER_PAGE, REMEMBER_SEARCH, SAVE_ON_CLOSE, HISTORY_ON_REOPEN, STONECUTTER_MEMORY, LOOM_MEMORY,
			AUTO_OPEN_INVENTORY, AUTO_OPEN_CRAFTING, AUTO_OPEN_FURNACE, AUTO_OPEN_BLAST_FURNACE, AUTO_OPEN_SMOKER
	);

	// Inventory and crafting table share RecipeBookType.CRAFTING, so the menu decides
	public static AutoOpen autoOpen(AbstractContainerMenu menu) {
		if (menu instanceof InventoryMenu) return AUTO_OPEN_INVENTORY.value;
		if (menu instanceof CraftingMenu) return AUTO_OPEN_CRAFTING.value;
		if (menu instanceof BlastFurnaceMenu) return AUTO_OPEN_BLAST_FURNACE.value;
		if (menu instanceof SmokerMenu) return AUTO_OPEN_SMOKER.value;
		if (menu instanceof FurnaceMenu) return AUTO_OPEN_FURNACE.value;
		return AutoOpen.REMEMBER;
	}

}
