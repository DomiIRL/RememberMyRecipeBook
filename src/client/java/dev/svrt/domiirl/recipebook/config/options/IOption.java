package dev.svrt.domiirl.recipebook.config.options;

import com.google.gson.JsonObject;

public interface IOption {
	void write(JsonObject config);
	void read(JsonObject config);
	boolean shouldDisplay();
}
