package dev.svrt.domiirl.recipebook.config.options;

import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public class EnumOption<E extends Enum<E>> implements IOption {

	public final String key;
	public final Class<E> type;

	public E value;
	private final E defaultValue;
	public Component tooltip;
	private final String valueKeyPrefix;

	public EnumOption(String key, String valueKeyPrefix, E defaultValue) {
		this.key = key;
		this.valueKeyPrefix = valueKeyPrefix;
		this.type = defaultValue.getDeclaringClass();
		this.value = defaultValue;
		this.defaultValue = defaultValue;
		this.tooltip = Component.translatable("remember_recipe_book.tooltip." + key);
	}

	@Override
	public void write(JsonObject config) {
		config.addProperty(key, value.name().toLowerCase(Locale.ROOT));
	}

	@Override
	public void read(JsonObject config) {
		JsonElement member = config.get(key);
		value = defaultValue;
		if (member != null && member.isJsonPrimitive()) {
			for (E constant : type.getEnumConstants()) {
				if (constant.name().equalsIgnoreCase(member.getAsString())) {
					value = constant;
				}
			}
		}
	}

	@Override
	public boolean shouldDisplay() {
		return true;
	}

	public Component valueName(E value) {
		return Component.translatable(valueKeyPrefix + value.name().toLowerCase(Locale.ROOT));
	}

}
