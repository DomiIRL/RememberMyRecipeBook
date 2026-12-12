package dev.svrt.domiirl.recipebook;

import com.google.common.collect.Maps;
import com.google.gson.*;
import dev.svrt.domiirl.recipebook.config.RecipeBookOptions;
import dev.svrt.domiirl.recipebook.config.options.IOption;
import dev.svrt.domiirl.recipebook.sync.ClientStateSync;
import dev.svrt.domiirl.recipebook.sync.JsonGuard;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
//? if >=1.19.3 {
import net.minecraft.core.registries.BuiltInRegistries;
//?} else {
/*import net.minecraft.core.Registry;
*///?}
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.LevelResource;
//? if >=1.21.2 {
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
//?} else if >=1.20.2 {
/*import net.minecraft.world.item.crafting.RecipeHolder;
*///?} else {
/*import net.minecraft.world.item.crafting.Recipe;
*///?}

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;

public class RecipeCacheConfig {

	public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Gson GSON_COMPACT = new Gson();
	public static final int HISTORY_SIZE = 4 * 5;
	public static final int SEARCH_HISTORY_SIZE = 20;

	public static final List<String> SEARCH_HISTORY = new LinkedList<>();
	// Input item id to the result item id last picked for it
	public static final Map<String, String> STONECUTTER = Maps.newHashMap();
	public static String loomPattern;

	private static JsonObject root;
	private static String loadedScope;
	// State the server sent before the recipe book switched to its scope
	private static JsonObject pendingServerState;
	// Epoch millis of the last local change to the loaded scope, and its content at that moment
	private static long savedAt;
	private static String savedContent;
	private static String pendingServerScope;

	public static File getConfigFile() {
		return new File(new File(Minecraft.getInstance().gameDirectory, "config"), RememberRecipeBookMod.MOD_ID + ".json");
	}

	public static JsonObject root() {
		if (root == null) {
			File file = getConfigFile();
			JsonObject options = new JsonObject();
			try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
				root = JsonParser.parseReader(reader).getAsJsonObject();
				if (root.has("options") && root.get("options").isJsonObject()) {
					options = root.getAsJsonObject("options");
				}
			} catch (FileNotFoundException exception) {
				root = new JsonObject();
			} catch (Exception exception) {
				System.err.println("Couldn't read " + file + ", moved to " + file.getName() + ".bak and starting over");
				exception.printStackTrace();
				root = new JsonObject();
				moveToBackup(file);
			}
			for (IOption option : RecipeBookOptions.ALL) {
				option.read(options);
			}
		}
		return root;
	}

	private static void moveToBackup(File file) {
		try {
			Files.move(file.toPath(), file.toPath().resolveSibling(file.getName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException exception) {
			System.err.println("Couldn't back up " + file);
			exception.printStackTrace();
		}
	}

	private static JsonObject scopes() {
		JsonObject root = root();
		if (!root.has("scopes") || !root.get("scopes").isJsonObject()) {
			root.add("scopes", new JsonObject());
		}
		return root.getAsJsonObject("scopes");
	}

	private static JsonObject scopeObject(String scope) {
		JsonElement element = scopes().get(scope);
		return element != null && element.isJsonObject() ? element.getAsJsonObject() : null;
	}

	public static String currentScope() {
		if (!RecipeBookOptions.PER_SERVER.value) {
			return "global";
		}
		Minecraft minecraft = Minecraft.getInstance();
		MinecraftServer server = minecraft.getSingleplayerServer();
		if (server != null) {
			return "world:" + server.getWorldPath(LevelResource.ROOT).normalize().getFileName();
		}
		ServerData serverData = minecraft.getCurrentServer();
		if (serverData == null) {
			return null;
		}
		ServerAddress address = ServerAddress.parseString(serverData.ip);
		return "server:" + address.getHost().toLowerCase(Locale.ROOT) + ":" + address.getPort();
	}

	public static void switchScope() {
		String scope = currentScope();
		if (scope == null || scope.equals(loadedScope)) {
			return;
		}
		if (loadedScope != null) {
			saveCache();
		}
		JsonObject received = scope.equals(pendingServerScope) ? pendingServerState : null;
		readScope(received != null ? received : scopeObject(scope));
		pendingServerState = null;
		pendingServerScope = null;
		loadedScope = scope;
		ClientStateSync.forgetSent();
		if (received != null) {
			ClientStateSync.markSent(GSON_COMPACT.toJson(received));
		}
	}

	public static void receiveServerState(String json) {
		String scope = currentScope();
		if (scope == null) {
			return;
		}
		JsonObject state = JsonGuard.parseObject(json);
		if (state == null) {
			return;
		}
		boolean loaded = scope.equals(loadedScope);
		JsonObject local = loaded ? null : scopeObject(scope);
		if (timestamp(state) <= (loaded ? savedAt : timestamp(local))) {
			ClientStateSync.upload(GSON_COMPACT.toJson(loaded ? scopeWithTimestamp() : local));
			return;
		}
		if (loaded) {
			readScope(state);
			ClientStateSync.markSent(GSON_COMPACT.toJson(state));
		} else {
			pendingServerState = state;
			pendingServerScope = scope;
		}
	}

	private static long timestamp(JsonObject scope) {
		JsonElement element = scope == null ? null : scope.get("savedAt");
		try {
			return element == null ? 0 : element.getAsLong();
		} catch (Exception exception) {
			return 0;
		}
	}

	private static void readScope(JsonObject json) {
		RememberRecipeBookMod.BOOK_CACHE.clear();
		SEARCH_HISTORY.clear();
		STONECUTTER.clear();
		loomPattern = null;
		savedAt = timestamp(json);
		if (json == null) {
			savedContent = GSON_COMPACT.toJson(writeScope());
			return;
		}

		try {
			if (json.has("books") && json.get("books").isJsonObject()) {
				for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("books").entrySet()) {
					try {
						RecipeBookType type = RecipeBookType.valueOf(entry.getKey());
						JsonObject value = entry.getValue().getAsJsonObject();

						RecipeBookCache cache = new RecipeBookCache();
						cache.search = value.getAsJsonPrimitive("search").getAsString();
						cache.page = value.getAsJsonPrimitive("page").getAsInt();
						cache.tab = value.getAsJsonPrimitive("tab").getAsInt();
						for (JsonElement element : value.getAsJsonArray("history")) {
							cache.history.add(element.getAsString());
						}
						RememberRecipeBookMod.BOOK_CACHE.put(type, cache);
					} catch (Exception exception) {
						exception.printStackTrace();
					}
				}
			}
			if (json.has("search_history") && json.get("search_history").isJsonArray()) {
				for (JsonElement element : json.getAsJsonArray("search_history")) {
					SEARCH_HISTORY.add(element.getAsString());
				}
			}
			if (json.has("stonecutter") && json.get("stonecutter").isJsonObject()) {
				for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("stonecutter").entrySet()) {
					STONECUTTER.put(entry.getKey(), entry.getValue().getAsString());
				}
			}
			if (json.has("loom") && json.get("loom").isJsonPrimitive()) {
				loomPattern = json.getAsJsonPrimitive("loom").getAsString();
			}
		} catch (Exception exception) {
			exception.printStackTrace();
		}
		savedContent = GSON_COMPACT.toJson(writeScope());
	}

	private static JsonObject scopeWithTimestamp() {
		JsonObject scope = writeScope();
		String content = GSON_COMPACT.toJson(scope);
		if (!content.equals(savedContent)) {
			savedContent = content;
			savedAt = System.currentTimeMillis();
		}
		scope.addProperty("savedAt", savedAt);
		return scope;
	}

	private static JsonObject writeScope() {
		JsonObject json = new JsonObject();
		JsonObject books = new JsonObject();
		for (Map.Entry<RecipeBookType, RecipeBookCache> entry : RememberRecipeBookMod.BOOK_CACHE.entrySet()) {
			JsonObject typeObject = new JsonObject();
			RecipeBookCache cache = entry.getValue();

			typeObject.addProperty("search", cache.search);
			typeObject.addProperty("page", cache.page);
			typeObject.addProperty("tab", cache.tab);
			typeObject.add("history", toArray(cache.history));

			books.add(entry.getKey().name(), typeObject);
		}
		json.add("books", books);
		json.add("search_history", toArray(SEARCH_HISTORY));
		JsonObject stonecutter = new JsonObject();
		STONECUTTER.forEach(stonecutter::addProperty);
		json.add("stonecutter", stonecutter);
		if (loomPattern != null) {
			json.addProperty("loom", loomPattern);
		}
		return json;
	}

	private static JsonArray toArray(List<String> list) {
		JsonArray array = new JsonArray();
		list.forEach(array::add);
		return array;
	}

	public static void saveCache() {
		JsonObject root = root();
		JsonObject options = new JsonObject();
		for (IOption option : RecipeBookOptions.ALL) {
			option.write(options);
		}
		root.add("options", options);
		if (loadedScope != null) {
			JsonObject scope = scopeWithTimestamp();
			scopes().add(loadedScope, scope);
			// switchScope saves the previous scope while the next connection is already up
			if (loadedScope.equals(currentScope())) {
				ClientStateSync.upload(GSON_COMPACT.toJson(scope));
			}
		}

		File file = getConfigFile();
		file.getParentFile().mkdirs();
		Path path = file.toPath();
		Path temporary = path.resolveSibling(file.getName() + ".tmp");
		try {
			Files.writeString(temporary, GSON.toJson(root), StandardCharsets.UTF_8);
			try {
				Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException e) {
			System.err.println("Couldn't save configuration file");
			e.printStackTrace();
		}
	}

	public static boolean canClearHistory() {
		return currentScope() != null;
	}

	public static void clearHistory() {
		String scope = currentScope();
		if (scope == null) {
			return;
		}
		if (scope.equals(loadedScope)) {
			RememberRecipeBookMod.BOOK_CACHE.values().forEach(RecipeBookCache::clearHistory);
			SEARCH_HISTORY.clear();
		} else if (scopeObject(scope) != null) {
			JsonObject json = scopeObject(scope);
			json.add("search_history", new JsonArray());
			if (json.has("books") && json.get("books").isJsonObject()) {
				for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("books").entrySet()) {
					if (entry.getValue().isJsonObject()) {
						entry.getValue().getAsJsonObject().add("history", new JsonArray());
					}
				}
			}
		}
		saveCache();
	}

	public static RecipeBookCache getCache(RecipeBookType type) {
		return RememberRecipeBookMod.BOOK_CACHE.computeIfAbsent(type, recipeBookType -> new RecipeBookCache());
	}

	public static List<RecipeCollection> getHistory(List<String> names, List<RecipeCollection> collections) {
		Map<String, RecipeCollection> byName = new HashMap<>();
		for (RecipeCollection collection : collections) {
			byName.putIfAbsent(getName(collection), collection);
		}
		List<RecipeCollection> history = new ArrayList<>();
		for (String name : names) {
			RecipeCollection collection = byName.get(name);
			if (collection != null) {
				history.add(collection);
			}
		}
		return history;
	}

	public static void addToHistory(RecipeBookCache cache, RecipeCollection collection) {
		String name = getName(collection);
		if (name.isEmpty()) {
			return;
		}
		cache.history.remove(name);
		cache.history.add(0, name);
		while (cache.history.size() > HISTORY_SIZE) {
			cache.history.remove(cache.history.size() - 1);
		}
	}

	public static void commitSearch(String search) {
		if (search == null || search.isBlank()) {
			return;
		}
		SEARCH_HISTORY.remove(search);
		SEARCH_HISTORY.add(0, search);
		while (SEARCH_HISTORY.size() > SEARCH_HISTORY_SIZE) {
			SEARCH_HISTORY.remove(SEARCH_HISTORY.size() - 1);
		}
	}

	public static String itemId(Item item) {
		//? if >=1.19.3 {
		return BuiltInRegistries.ITEM.getKey(item).toString();
		//?} else {
		/*return Registry.ITEM.getKey(item).toString();
		*///?}
	}

	// A name that survives restarts. From 1.21.2 the client only gets session ids for recipes, so the name is the
	// result item: two collections with the same first result share one history entry.
	public static String getName(RecipeCollection collection) {
		//? if >=1.21.2 {
		List<RecipeDisplayEntry> recipes = collection.getRecipes();
		Minecraft minecraft = Minecraft.getInstance();
		if (!recipes.isEmpty() && minecraft.level != null) {
			List<ItemStack> results = recipes.get(0).resultItems(SlotDisplayContext.fromLevel(minecraft.level));
			if (!results.isEmpty() && !results.get(0).isEmpty()) {
				return itemId(results.get(0).getItem());
			}
		}
		//?} else if >=1.20.2 {
		/*List<RecipeHolder<?>> recipes = collection.getRecipes();

		if (!recipes.isEmpty()) {
			RecipeHolder<?> recipe = recipes.get(0);
			String name = recipe.value().getGroup();
			if (name.isEmpty()) {
				name = recipe.id().toString();
			}
			return name;
		}
		*///?} else {
		/*List<Recipe<?>> recipes = collection.getRecipes();

		if (!recipes.isEmpty()) {
			Recipe<?> recipe = recipes.get(0);
			String name = recipe.getGroup();
			if (name.isEmpty()) {
				name = recipe.getId().toString();
			}
			return name;
		}
		*///?}

		return "";
	}

}
