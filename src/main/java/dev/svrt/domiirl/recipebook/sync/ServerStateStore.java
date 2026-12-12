package dev.svrt.domiirl.recipebook.sync;

import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.stream.Stream;

public final class ServerStateStore {

	private static final Logger LOGGER = LogUtils.getLogger();

	// Vanilla caps a serverbound custom payload at 32767 bytes
	public static final int MAX_BYTES = 32000;

	private static final long MIN_SAVE_INTERVAL_MS = 5000;
	// Offline-mode servers mint a new UUID per name, so the folder would grow with every fake login
	private static final int MAX_FILES = 10000;
	// Weak keys: an entry is dropped together with the disconnected player's object
	private static final Map<ServerPlayer, Long> LAST_SAVE = new WeakHashMap<>();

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
			LOGGER.error("Couldn't read {}", path, exception);
			return null;
		}
	}

	public static void save(ServerPlayer player, String json) {
		if (json.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
			return;
		}
		long now = System.currentTimeMillis();
		synchronized (LAST_SAVE) {
			Long last = LAST_SAVE.get(player);
			if (last != null && now - last < MIN_SAVE_INTERVAL_MS) {
				return;
			}
			LAST_SAVE.put(player, now);
		}
		if (JsonGuard.parseObject(json) == null) {
			return;
		}
		Path path = file(player);
		Path temporary = path.resolveSibling(path.getFileName() + ".tmp");
		try {
			if (Files.isRegularFile(path)) {
				if (json.equals(Files.readString(path, StandardCharsets.UTF_8))) {
					return;
				}
			} else if (countFiles(path.getParent()) >= MAX_FILES) {
				return;
			}
			Files.createDirectories(path.getParent());
			Files.writeString(temporary, json, StandardCharsets.UTF_8);
			try {
				Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
			} catch (AtomicMoveNotSupportedException exception) {
				Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException exception) {
			LOGGER.error("Couldn't save {}", path, exception);
		}
	}

	private static long countFiles(Path folder) throws IOException {
		if (!Files.isDirectory(folder)) {
			return 0;
		}
		try (Stream<Path> files = Files.list(folder)) {
			return files.count();
		}
	}

}
