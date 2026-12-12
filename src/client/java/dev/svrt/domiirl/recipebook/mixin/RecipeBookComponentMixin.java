package dev.svrt.domiirl.recipebook.mixin;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.InputConstants;
import dev.svrt.domiirl.recipebook.RecipeBookAccess;
import dev.svrt.domiirl.recipebook.RecipeBookCache;
import dev.svrt.domiirl.recipebook.RecipeCacheConfig;
import dev.svrt.domiirl.recipebook.RememberRecipeBookMod;
import dev.svrt.domiirl.recipebook.config.RecipeBookOptions;
import dev.svrt.domiirl.recipebook.gui.SearchClearButton;
import dev.svrt.domiirl.recipebook.mixin.accessor.RecipeBookPageAccessor;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.recipebook.*;
import net.minecraft.world.inventory.RecipeBookMenu;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
//? if >=26.4 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.spongepowered.asm.mixin.Mutable;
import java.util.Optional;
//?} else if >=1.21.2 {
/*import dev.svrt.domiirl.recipebook.gui.HistoryTabButton;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import java.util.Optional;
*///?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;
import dev.svrt.domiirl.recipebook.gui.HistoryTabButton;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import org.spongepowered.asm.mixin.injection.ModifyArg;
*///?}
//? if >=1.20 <1.21.2 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?}
//? if >=1.21.9 <26.4 {
/*import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
*///?}
//? if >=1.21.11 <26.4 {
/*import net.minecraft.client.gui.components.Button;
*///?}
//? if >=1.20.2 <1.21.2 {
/*import net.minecraft.world.item.crafting.RecipeHolder;
*///?} else if <1.20.2 {
/*import net.minecraft.world.item.crafting.Recipe;
*///?}

@Mixin(RecipeBookComponent.class)
public abstract class RecipeBookComponentMixin implements RecipeBookAccess {

	@Shadow private String lastSearch;
	@Shadow private @Nullable EditBox searchBox;
	@Shadow @Final private RecipeBookPage recipeBookPage;
	@Shadow private ClientRecipeBook book;
	@Shadow protected Minecraft minecraft;

	//? if >=1.21.2 {
	@Shadow @Final protected RecipeBookMenu menu;
	@Shadow protected abstract boolean isFiltering();
	@Shadow protected abstract void updateCollections(boolean resetPage, boolean isFiltering);
	//?} else {
	/*@Shadow protected RecipeBookMenu menu;
	@Shadow protected abstract void updateCollections(boolean bl);
	*///?}

	//? if >=26.4 {
	@Shadow @Final @Mutable private List<RecipeBookComponent.TabInfo> tabInfos;
	@Shadow @Final private TabManager tabManager;
	@Shadow private TabNavigationBar tabBar;
	@Shadow protected abstract void checkSearchStringUpdate(String string);

	@Unique private RecipeBookComponent.TabInfo historyTab;
	//?} else {
	/*@Shadow private @Nullable RecipeBookTabButton selectedTab;
	@Shadow @Final private List<RecipeBookTabButton> tabButtons;
	@Shadow private int width;
	@Shadow private int xOffset;
	@Shadow private int height;
	@Shadow protected abstract void checkSearchStringUpdate();
	*///?}
	//? if >=1.21.2 <26.4 {
	/*@Shadow @Final private List<RecipeBookComponent.TabInfo> tabInfos;
	*///?}
	//? if >=1.21.11 <26.4 {
	/*@Shadow protected abstract void onTabButtonPress(Button button);
	@Shadow protected abstract void replaceSelected(RecipeBookTabButton button);
	*///?}
	//? if <1.21.2 {
	/*@Shadow @Final protected GhostRecipe ghostRecipe;
	@Shadow protected abstract boolean isOffsetNextToMainGUI();
	@Shadow protected abstract void setVisible(boolean bl);
	*///?}

	@Unique private SearchClearButton clearButton;
	@Unique private boolean bookDataAtInit;
	@Unique private boolean initialized;
	@Unique private int searchHistoryIndex = -1;
	@Unique private String steppedSearch;
	// What the history tab shows; follows the history right away unless it should only change on the next open
	@Unique private List<String> shownHistory = new ArrayList<>();

	//? if >=26.4 {
	@Inject(method = "<init>", at = @At("RETURN"))
	public void addHistoryTab(CallbackInfo ci) {
		List<RecipeBookComponent.TabInfo> tabs = new ArrayList<>(tabInfos);
		ExtendedRecipeBookCategory searchCategory = tabs.get(0).category();
		historyTab = new RecipeBookComponent.TabInfo(new ItemStack(Items.CLOCK), Optional.empty(), searchCategory, Component.translatable("remember_recipe_book.history"));
		tabs.add(1, historyTab);
		tabInfos = tabs;
	}
	//?}

	@Redirect(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookComponent;isVisibleAccordingToBookData()Z"))
	public boolean isVisibleOnInit(RecipeBookComponent instance) {
		bookDataAtInit = book.isOpen(menu.getRecipeBookType());
		boolean firstInit = !initialized;
		initialized = true;
		if (!firstInit) {
			return bookDataAtInit;
		}
		switch (RecipeBookOptions.autoOpen(menu)) {
			case OPEN:
				return true;
			case CLOSED:
				return false;
			default:
				return bookDataAtInit;
		}
	}

	// Keeps a forced state until the saved one changes, which it only does when the player or the server toggles the book
	@Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookComponent;isVisibleAccordingToBookData()Z"))
	public boolean isVisibleOnTick(RecipeBookComponent instance) {
		boolean bookData = book.isOpen(menu.getRecipeBookType());
		return bookData == bookDataAtInit ? instance.isVisible() : bookData;
	}

	//? if <1.21.2 {
	/*@ModifyArg(method = "initVisuals", index = 1, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/StateSwitchingButton;<init>(IIIIZ)V"))
	public int initVisuals(int y) {
		return y - 2;
	}

	@Inject(method = "initVisuals", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookComponent;updateCollections(Z)V", shift = At.Shift.BEFORE))
	public void initVisualsMixin(CallbackInfo ci) {
		int i = (this.width - 147) / 2 - this.xOffset;
		int j = (this.height - 166) / 2;
		clearButton = new SearchClearButton(i + 100, j + 15, button -> clearSearch());

		HistoryTabButton history = new HistoryTabButton(RecipeBookCategories.getCategories(menu.getRecipeBookType()).get(0));
		history.visible = true;
		tabButtons.add(1, history);
	}
	*///?} else if <26.4 {
	/*@Inject(method = "initVisuals", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookComponent;updateTabs(Z)V", shift = At.Shift.BEFORE))
	public void initVisualsMixin(CallbackInfo ci) {
		int i = (this.width - 147) / 2 - this.xOffset;
		int j = (this.height - 166) / 2;
		clearButton = new SearchClearButton(i + 100, j + 15, button -> clearSearch());

		RecipeBookComponent.TabInfo tabInfo = new RecipeBookComponent.TabInfo(new ItemStack(Items.CLOCK), Optional.empty(), tabInfos.get(0).category());
		//? if >=1.21.11 {
		HistoryTabButton history = new HistoryTabButton(tabInfo, this::onTabButtonPress);
		//?} else {
		/^HistoryTabButton history = new HistoryTabButton(tabInfo);
		^///?}
		history.visible = true;
		tabButtons.add(1, history);
	}
	*///?}

	@Inject(method = "initVisuals", at = @At("TAIL"))
	public void initVisualsMixinTails(CallbackInfo ci) {
		RecipeBookCache cache = getCache();
		//? if >=26.4 {
		AbstractWidget self = (AbstractWidget) (Object) this;
		clearButton = new SearchClearButton(self.getX() + 100, self.getY() + 15, button -> clearSearch());
		if (RecipeBookOptions.REMEMBER_TAB.value && cache.tab >= 0 && cache.tab < tabInfos.size()) {
			int index = tabBar.getTabs().indexOf(tabInfos.get(cache.tab));
			if (index >= 0) {
				tabBar.selectTab(index, false);
			}
		}
		//?} else {
		/*if (RecipeBookOptions.REMEMBER_TAB.value && cache.tab >= 0 && cache.tab < tabButtons.size()) {
			RecipeBookTabButton button = tabButtons.get(cache.tab);
			if (button.visible && button != selectedTab) {
				selectTab(button);
			}
		}
		*///?}
		if (RecipeBookOptions.REMEMBER_PAGE.value) {
			((RecipeBookPageAccessor) recipeBookPage).setCurrentPage(cache.page);
		}
		if (RecipeBookOptions.REMEMBER_SEARCH.value) {
			searchBox.setValue(cache.search);
			lastSearch = cache.search;
		}
		searchHistoryIndex = -1;
		shownHistory = new ArrayList<>(cache.history);
		updateCollections();
	}

	//? if >=1.21.11 <26.4 {
	/*@Unique
	private void selectTab(RecipeBookTabButton button) {
		replaceSelected(button);
	}
	*///?} else if <26.4 {
	/*@Unique
	private void selectTab(RecipeBookTabButton button) {
		if (selectedTab != null) {
			selectedTab.setStateTriggered(false);
		}
		selectedTab = button;
		selectedTab.setStateTriggered(true);
	}
	*///?}

	@Inject(method = "checkSearchStringUpdate", at = @At("TAIL"))
	public void checkSearchStringUpdateMixin(CallbackInfo ci) {
		if (searchBox != null) {
			getCache().search = searchBox.getValue();
			if (!searchBox.getValue().equals(steppedSearch)) {
				searchHistoryIndex = -1;
			}
		}
	}

	@Inject(method = "tick", at = @At("HEAD"))
	public void tickMixin(CallbackInfo ci) {
		//? if >=26.4 {
		Tab tab = tabManager.getCurrentTab();
		if (tab != null) {
			RecipeBookCache cache = getCache();
			cache.tab = tabInfos.indexOf(tab);
			cache.page = ((RecipeBookPageAccessor) recipeBookPage).getCurrentPage();
		}
		//?} else {
		/*if (selectedTab != null) {
			RecipeBookCache cache = getCache();
			cache.tab = tabButtons.indexOf(selectedTab);
			cache.page = ((RecipeBookPageAccessor) recipeBookPage).getCurrentPage();
		}
		*///?}
	}

	//? if >=1.21.9 {
	@Inject(method = "mouseClicked", cancellable = true, at = @At("HEAD"))
	public void mouseClickedMixinClearButton(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
		clickClearButton(event.x(), event.y(), cir);
	}
	//?} else {
	/*@Inject(method = "mouseClicked", cancellable = true, at = @At("HEAD"))
	public void mouseClickedMixinClearButton(double d, double e, int i, CallbackInfoReturnable<Boolean> cir) {
		clickClearButton(d, e, cir);
	}
	*///?}

	@Unique
	private void clickClearButton(double x, double y, CallbackInfoReturnable<Boolean> cir) {
		if (self().isVisible() && clearButton != null && searchBox != null && !searchBox.getValue().isEmpty() && clearButton.isMouseOver(x, y)) {
			clearButton.playDownSound(minecraft.getSoundManager());
			clearSearch();
			cir.setReturnValue(true);
		}
	}

	@Unique
	private void clearSearch() {
		RecipeCacheConfig.commitSearch(searchBox.getValue());
		searchBox.setValue("");
		lastSearch = "";
		getCache().search = "";
		searchHistoryIndex = -1;
		updateCollections();
	}

	//? if >=26.4 {
	@Inject(method = "tryPlaceRecipe", cancellable = true, at = @At("HEAD"))
	public void tryPlaceRecipeMixin(RecipeCollection collection, RecipeDisplayId recipe, boolean useMaxItems, CallbackInfo ci) {
		if (rememberClick(collection, useMaxItems) == null) {
			ci.cancel();
		}
	}
	//?} else {
	/*@Redirect(method = "mouseClicked", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookPage;getLastClickedRecipeCollection()Lnet/minecraft/client/gui/screens/recipebook/RecipeCollection;"))
	public RecipeCollection mouseClickedMixinRedirect(RecipeBookPage instance) {
		RecipeCollection collection = rememberClick(instance.getLastClickedRecipeCollection(), RememberRecipeBookMod.hasShiftDown());
		//? if <1.21.2 {
		/^if (collection != null) {
			getCache().lastRecipe = instance.getLastClickedRecipe();
		}
		^///?}
		return collection;
	}
	*///?}

	// Null when a shift click removed the collection from the history instead of placing it
	@Unique
	private RecipeCollection rememberClick(RecipeCollection collection, boolean shift) {
		boolean history = isHistoryTab();
		if (collection != null) {
			RecipeBookCache cache = getCache();
			if (history && shift) {
				String name = RecipeCacheConfig.getName(collection);
				cache.history.remove(name);
				shownHistory.remove(name);
				updateCollections();
				return null;
			}
			RecipeCacheConfig.commitSearch(searchBox == null ? null : searchBox.getValue());
			RecipeCacheConfig.addToHistory(cache, collection);
			if (!RecipeBookOptions.HISTORY_ON_REOPEN.value) {
				shownHistory = new ArrayList<>(cache.history);
			}
		}
		if (history) {
			updateCollections();
		}
		return collection;
	}

	//? if >=1.21.9 {
	@Inject(method = "keyPressed", cancellable = true, at = @At("HEAD"))
	public void keyPressedMixin(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		stepSearchHistory(event.key(), cir);
	}
	//?} else {
	/*@Inject(method = "keyPressed", cancellable = true, at = @At("HEAD"))
	public void keyPressedMixin(int i, int j, int k, CallbackInfoReturnable<Boolean> cir) {
		stepSearchHistory(i, cir);
	}
	*///?}

	@Unique
	private void stepSearchHistory(int key, CallbackInfoReturnable<Boolean> cir) {
		if (!self().isVisible() || searchBox == null || !searchBox.isFocused() || (key != InputConstants.KEY_UP && key != InputConstants.KEY_DOWN)) {
			return;
		}
		List<String> searches = RecipeCacheConfig.SEARCH_HISTORY;
		int index = Math.max(-1, Math.min(searches.size() - 1, searchHistoryIndex + (key == InputConstants.KEY_UP ? 1 : -1)));
		if (index != searchHistoryIndex) {
			searchHistoryIndex = index;
			steppedSearch = index < 0 ? "" : searches.get(index);
			searchBox.setValue(steppedSearch);
			//? if <26.4 {
			/*checkSearchStringUpdate();
			*///?}
		}
		cir.setReturnValue(true);
	}

	//? if >=26.4 {
	@Inject(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;nextStratum()V"))
	public void renderMixin(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (searchBox != null && !searchBox.getValue().isEmpty() && clearButton != null) {
			clearButton.extractRenderState(graphics);
		}
	}
	//?} else if >=26.1 {
	/*@Inject(method = "extractRenderState", at = @At("TAIL"))
	public void renderMixin(GuiGraphicsExtractor graphics, int i, int j, float f, CallbackInfo ci) {
		if (self().isVisible() && searchBox != null && !searchBox.getValue().isEmpty() && clearButton != null) {
			clearButton.extractRenderState(graphics, i, j, f);
		}
	}
	*///?} else if >=1.21.6 {
	/*@Inject(method = "render", at = @At("TAIL"))
	public void renderMixin(GuiGraphicsExtractor guiGraphics, int i, int j, float f, CallbackInfo ci) {
		if (self().isVisible() && searchBox != null && !searchBox.getValue().isEmpty() && clearButton != null) {
			clearButton.render(guiGraphics, i, j, f);
		}
	}
	*///?} else if >=1.20 {
	/*@Inject(method = "render", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V", shift = At.Shift.BEFORE))
	public void renderMixin(GuiGraphicsExtractor guiGraphics, int i, int j, float f, CallbackInfo ci) {
		if (searchBox != null && !searchBox.getValue().isEmpty() && clearButton != null) {
			clearButton.render(guiGraphics, i, j, f);
		}
	}
	*///?} else {
	/*@Inject(method = "render", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V", shift = At.Shift.BEFORE))
	public void renderMixin(PoseStack poseStack, int i, int j, float f, CallbackInfo ci) {
		if (searchBox != null && !searchBox.getValue().isEmpty() && clearButton != null) {
			clearButton.render(poseStack, i, j, f);
		}
	}
	*///?}

	//? if >=1.21.2 {
	@Redirect(method = "updateCollections", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/ClientRecipeBook;getCollection(Lnet/minecraft/world/item/crafting/ExtendedRecipeBookCategory;)Ljava/util/List;"))
	public List<RecipeCollection> renderMixin(ClientRecipeBook instance, ExtendedRecipeBookCategory category) {
		RememberRecipeBookMod.historyTabShown = isHistoryTab();
		if (RememberRecipeBookMod.historyTabShown) {
			return Lists.newArrayList(RecipeCacheConfig.getHistory(shownHistory, instance.getCollection(category)));
		}
		return instance.getCollection(category);
	}
	//?} else {
	/*@Redirect(method = "updateCollections", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/ClientRecipeBook;getCollection(Lnet/minecraft/client/RecipeBookCategories;)Ljava/util/List;"))
	public List<RecipeCollection> renderMixin(ClientRecipeBook instance, RecipeBookCategories recipeBookCategories) {
		RememberRecipeBookMod.historyTabShown = isHistoryTab();
		if (RememberRecipeBookMod.historyTabShown) {
			List<RecipeCollection> history = RecipeCacheConfig.getHistory(shownHistory, instance.getCollection(recipeBookCategories));
			for (RecipeCollection recipeCollection : history) {
				recipeCollection.updateKnownRecipes(book);
			}
			return Lists.newArrayList(history);
		}
		return instance.getCollection(recipeBookCategories);
	}
	*///?}

	//? if <1.21.2 {
	/*@Override
	public boolean rememberRecipeBook$repeatLastRecipe(boolean placeAll) {
		RecipeBookCache cache = getCache();
		if (cache.history.isEmpty() || cache.lastRecipe == null) {
			return false;
		}
		List<RecipeCollection> found = RecipeCacheConfig.getHistory(cache.history.subList(0, 1),
				book.getCollection(RecipeBookCategories.getCategories(menu.getRecipeBookType()).get(0)));
		//? if >=1.20.2 {
		RecipeHolder<?> recipe = cache.lastRecipe;
		//?} else {
		/^Recipe<?> recipe = cache.lastRecipe;
		^///?}
		if (found.isEmpty() || !found.get(0).getRecipes().contains(recipe)) {
			cache.lastRecipe = null;
			return false;
		}
		RecipeCollection recipeCollection = found.get(0);
		minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
		if (!recipeCollection.isCraftable(recipe) && this.ghostRecipe.getRecipe() == recipe) {
			return true;
		}
		this.ghostRecipe.clear();
		minecraft.gameMode.handlePlaceRecipe(minecraft.player.containerMenu.containerId, recipe, placeAll);
		if (!isOffsetNextToMainGUI()) {
			setVisible(false);
		}
		return true;
	}
	*///?}

	@Override
	public boolean rememberRecipeBook$isSearchFocused() {
		return searchBox != null && searchBox.isFocused();
	}

	@Override
	public void rememberRecipeBook$commitSearch() {
		if (searchBox != null) {
			RecipeCacheConfig.commitSearch(searchBox.getValue());
		}
	}

	@Unique
	private boolean isHistoryTab() {
		//? if >=26.4 {
		return historyTab != null && tabManager.getCurrentTab() == historyTab;
		//?} else {
		/*return selectedTab instanceof HistoryTabButton;
		*///?}
	}

	@Unique
	private void updateCollections() {
		//? if >=1.21.2 {
		updateCollections(false, isFiltering());
		//?} else {
		/*updateCollections(false);
		*///?}
	}

	@Unique
	private RecipeBookComponent self() {
		return (RecipeBookComponent) (Object) this;
	}

	@Unique
	private RecipeBookCache getCache() {
		return RecipeCacheConfig.getCache(menu.getRecipeBookType());
	}

}
