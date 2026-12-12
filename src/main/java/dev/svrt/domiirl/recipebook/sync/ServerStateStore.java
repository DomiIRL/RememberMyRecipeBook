package dev.svrt.domiirl.recipebook.sync;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class ServerStateStore {

	// Vanilla caps a serverbound custom payload at 32767 bytes
	public static final int MAX_BYTES = 32000;

	private ServerStateStore() {
	}

	private static Path file(ServerPlayer player) {
		//? if >=1.20 {
		Path world = player.level().getServer().getWorldPath(LevelResource.ROOT);
		//?} else {
		/*Path world = player.getLevel().getServer().getWorldPath(LevelResource.ROOT);
		*///?}
		return world.resolve("remember_recipe_book").resolve(player.getUUID() + ".json");
	}

	public static String load(ServerPlayer player) {
		Path path = file(player);
		if (!Files.isRegularFile(path)) {
			return null;
		}
		try {
			return Files.readString(path, StandardCharsets.UTF_8);
		} catch (IOException exception) {
			System.err.println("Couldn't read " + path);
			exception.printStackTrace();
			return null;
		}
	}

	// ponytail: one write per upload; clients only upload on save when the state changed, add a per-player rate limit if a client spams
	public static void save(ServerPlayer player, String json) {
		if (json.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES || !isJsonObject(json)) {
			return;
		}
		Path path = file(player);
		Path temporary = path.resolveSibling(path.getFileName() + ".tmp");
		try {
			Files.createDirectories(path.getParent());
			Files.writeString(temporary, json, StandardCharsets.UTF_8);
			try {
				Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
			} catch (AtomicMoveNotSupportedException exception) {
				Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException exception) {
			System.err.println("Couldn't save " + path);
			exception.printStackTrace();
		}
	}

	private static boolean isJsonObject(String json) {
		try {
			JsonElement element = JsonParser.parseString(json);
			return element.isJsonObject();
		} catch (Exception exception) {
			return false;
		}
	}

}
