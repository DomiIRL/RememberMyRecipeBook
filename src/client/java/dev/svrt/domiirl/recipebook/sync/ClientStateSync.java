package dev.svrt.domiirl.recipebook.sync;

import dev.svrt.domiirl.recipebook.RecipeCacheConfig;
import dev.svrt.domiirl.recipebook.config.RecipeBookOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
//? if fabric {
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//? if <1.20.5 {
/*import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
*///?}
//?} else if forge {
/*import dev.svrt.domiirl.recipebook.forge.RememberRecipeBookForge;
//? if >=1.20.6 {
import net.minecraftforge.network.PacketDistributor;
//?}
*///?}

import java.nio.charset.StandardCharsets;

public final class ClientStateSync {

	private static String lastSent;

	private ClientStateSync() {
	}

	public static boolean enabled() {
		// The server can answer before anything else read the options from disk
		RecipeCacheConfig.root();
		return !RecipeBookOptions.LOCAL_ONLY.value && RecipeBookOptions.PER_SERVER.value;
	}

	public static void receive(String json) {
		if (enabled()) {
			RecipeCacheConfig.receiveServerState(json);
		}
	}

	public static void forgetSent() {
		lastSent = null;
	}

	public static void markSent(String json) {
		lastSent = json;
	}

	public static void upload(String json) {
		if (!enabled() || json.equals(lastSent) || json.getBytes(StandardCharsets.UTF_8).length > ServerStateStore.MAX_BYTES) {
			return;
		}
		ClientPacketListener connection = Minecraft.getInstance().getConnection();
		if (connection == null || !serverHasChannel(connection)) {
			return;
		}
		//? if fabric && >=1.20.5 {
		ClientPlayNetworking.send(new StatePayload(json));
		//?} else if fabric {
		/*FriendlyByteBuf buf = PacketByteBufs.create();
		buf.writeUtf(json);
		ClientPlayNetworking.send(StatePayload.ID, buf);
		*///?} else if neoforge {
		/*connection.send(new StatePayload(json));
		*///?} else if forge && >=1.20.6 {
		/*RememberRecipeBookForge.CHANNEL.send(new StatePayload(json), PacketDistributor.SERVER.noArg());
		*///?} else {
		/*RememberRecipeBookForge.CHANNEL.sendToServer(new StatePayload(json));
		*///?}
		lastSent = json;
	}

	private static boolean serverHasChannel(ClientPacketListener connection) {
		//? if fabric {
		return ClientPlayNetworking.canSend(StatePayload.ID);
		//?} else if neoforge && >=1.20.5 {
		/*return connection.hasChannel(StatePayload.TYPE);
		*///?} else if neoforge {
		/*return connection.isConnected(StatePayload.ID);
		*///?} else {
		/*return RememberRecipeBookForge.CHANNEL.isRemotePresent(connection.getConnection());
		*///?}
	}

}
