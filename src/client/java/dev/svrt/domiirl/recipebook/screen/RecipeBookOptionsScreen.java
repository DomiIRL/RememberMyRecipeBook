package dev.svrt.domiirl.recipebook.screen;

import dev.svrt.domiirl.recipebook.RecipeCacheConfig;
import dev.svrt.domiirl.recipebook.config.RecipeBookOptions;
import dev.svrt.domiirl.recipebook.config.options.BooleanOption;
import dev.svrt.domiirl.recipebook.config.options.EnumOption;
import dev.svrt.domiirl.recipebook.config.options.IOption;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
//? if >=1.19 {
import com.mojang.serialization.Codec;
import net.minecraft.client.OptionInstance;
import java.util.Arrays;
import java.util.List;
//?} else {
/*import net.minecraft.client.CycleOption;
import net.minecraft.client.Option;
*///?}
//? if >=1.19.3 {
import net.minecraft.client.gui.components.Tooltip;
//?}
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21 {
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
//?} else {
/*import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.SimpleOptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
*///?}
import net.minecraft.network.chat.Component;

// Before 1.21 SimpleOptionsSubScreen takes the options up front instead of asking addOptions
//? if >=1.21 {
public class RecipeBookOptionsScreen extends OptionsSubScreen {
//?} else {
/*public class RecipeBookOptionsScreen extends SimpleOptionsSubScreen {
*///?}

	private Button clearHistoryButton;

	@SuppressWarnings("resource")
	public RecipeBookOptionsScreen(Screen previous) {
		//? if >=1.21 {
		super(previous, Minecraft.getInstance().options, Component.translatable("remember_recipe_book.options"));
		//?} else {
		/*super(previous, Minecraft.getInstance().options, Component.translatable("remember_recipe_book.options"), getAllToDisplay());
		*///?}
	}

	//? if >=1.21 {
	@Override
	protected void addOptions() {
		this.list.addSmall(getAllToDisplay());
		this.list.addSmall(List.of(createClearHistoryButton()));
	}
	//?} else {
	/*// The history button takes the left half of the footer, the Done button the right half
	@Override
	protected void init() {
		super.init();
		for (GuiEventListener child : children()) {
			if (child instanceof Button button && button.getMessage().equals(CommonComponents.GUI_DONE)) {
				place(button, this.width / 2 + 5, this.height - 27);
				button.setWidth(150);
			}
		}
		Button clear = createClearHistoryButton();
		place(clear, this.width / 2 - 155, this.height - 27);
		addRenderableWidget(clear);
	}

	private static void place(Button button, int x, int y) {
		//? if >=1.19.3 {
		button.setPosition(x, y);
		//?} else {
		/^button.x = x;
		button.y = y;
		^///?}
	}
	*///?}

	private Button createClearHistoryButton() {
		Component message = Component.translatable("remember_recipe_book.options.clear_history");
		//? if >=1.19.3 {
		clearHistoryButton = Button.builder(message, button -> clearHistory())
				.width(150)
				.tooltip(Tooltip.create(Component.translatable("remember_recipe_book.tooltip.clear_history")))
				.build();
		//?} else {
		/*clearHistoryButton = new Button(0, 0, 150, 20, message, button -> clearHistory());
		*///?}
		clearHistoryButton.active = RecipeCacheConfig.canClearHistory();
		return clearHistoryButton;
	}

	private static void applyScopeChange(BooleanOption option) {
		if (option == RecipeBookOptions.PER_SERVER) {
			RecipeCacheConfig.switchScope();
		}
	}

	private void clearHistory() {
		RecipeCacheConfig.clearHistory();
		clearHistoryButton.active = false;
	}

	@Override
	public void removed() {
		super.removed();
		RecipeCacheConfig.saveCache();
	}

	//? if >=1.19 {
	public static OptionInstance<?>[] getAllToDisplay() {
		RecipeCacheConfig.root();
		return RecipeBookOptions.ALL.stream().filter(IOption::shouldDisplay).map(RecipeBookOptionsScreen::toOption).toArray(OptionInstance[]::new);
	}

	public static OptionInstance<?> toOption(IOption option) {
		if (option instanceof BooleanOption bOption) {
			//? if >=1.19.3 {
			return OptionInstance.createBoolean("remember_recipe_book.options." + bOption.key, (value) -> Tooltip.create(bOption.tooltip), bOption.value, newValue -> {
			//?} else {
			/*return OptionInstance.createBoolean("remember_recipe_book.options." + bOption.key, OptionInstance.cachedConstantTooltip(bOption.tooltip), bOption.value, newValue -> {
			*///?}
				bOption.value = newValue;
				applyScopeChange(bOption);
			});
		}
		if (option instanceof EnumOption<?> eOption) {
			return toOption(eOption);
		}
		return null;
	}

	private static <E extends Enum<E>> OptionInstance<E> toOption(EnumOption<E> option) {
		List<E> values = Arrays.asList(option.type.getEnumConstants());
		//? if >=1.19.3 {
		return new OptionInstance<>("remember_recipe_book.options." + option.key, (value) -> Tooltip.create(option.tooltip),
		//?} else {
		/*return new OptionInstance<>("remember_recipe_book.options." + option.key, OptionInstance.cachedConstantTooltip(option.tooltip),
		*///?}
				(caption, value) -> option.valueName(value),
				new OptionInstance.Enum<>(values, Codec.STRING.xmap(name -> Enum.valueOf(option.type, name), Enum::name)),
				option.value, newValue -> {
			option.value = newValue;
		});
	}
	//?} else {
	/*// Before 1.19 options were CycleOptions bound to the vanilla Options object, so ours ignore it
	public static Option[] getAllToDisplay() {
		RecipeCacheConfig.root();
		return RecipeBookOptions.ALL.stream().filter(IOption::shouldDisplay).map(RecipeBookOptionsScreen::toOption).toArray(Option[]::new);
	}

	public static Option toOption(IOption option) {
		if (option instanceof BooleanOption bOption) {
			return CycleOption.createOnOff("remember_recipe_book.options." + bOption.key, bOption.tooltip, options -> bOption.value, (options, opt, newValue) -> {
				bOption.value = newValue;
				applyScopeChange(bOption);
			});
		}
		if (option instanceof EnumOption<?> eOption) {
			return toOption(eOption);
		}
		return null;
	}

	private static <E extends Enum<E>> Option toOption(EnumOption<E> option) {
		return CycleOption.create("remember_recipe_book.options." + option.key, option.type.getEnumConstants(), option::valueName, options -> option.value, (options, opt, newValue) -> {
			option.value = newValue;
		}).setTooltip(minecraft -> value -> minecraft.font.split(option.tooltip, 200));
	}
	*///?}

}
