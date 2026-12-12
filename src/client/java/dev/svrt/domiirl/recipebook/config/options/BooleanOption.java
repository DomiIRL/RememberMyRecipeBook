package dev.svrt.domiirl.recipebook.config.options;

import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import net.minecraft.network.chat.Component;

public class BooleanOption implements IOption {

	public final String key;

	public boolean value;
	private boolean defaultValue;
	public Component tooltip;
	private boolean display = true;

	public BooleanOption(String key, boolean defaultValue) {
		this.key = key;
		this.value = defaultValue;
		this.defaultValue = defaultValue;
		this.tooltip = Component.translatable("remember_recipe_book.tooltip." + key);
	}

	@Override
	public void write(JsonObject config) {
		config.addProperty(key, value);
	}

	@Override
	public void read(JsonObject config) {
		JsonElement member = config.get(key);
		value = member != null && member.isJsonPrimitive() && member.getAsJsonPrimitive().isBoolean() ? member.getAsBoolean() : defaultValue;
	}

	@Override
	public boolean shouldDisplay() {
		return display;
	}

	public BooleanOption display(boolean display) {
		this.display = display;
		return this;
	}

}
