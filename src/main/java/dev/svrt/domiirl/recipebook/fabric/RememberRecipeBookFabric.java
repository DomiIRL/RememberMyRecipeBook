//? if fabric {
package dev.svrt.domiirl.recipebook.fabric;

import dev.svrt.domiirl.recipebook.sync.ServerStateStore;
import dev.svrt.domiirl.recipebook.sync.StatePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
//? if >=1.20.5 {
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
//?} else {
/*import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
*///?}
//? if >=1.20.2 {
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
//?} else {
/*import net.fabricmc.fabric.api.networking.v1.S2CPlayChannelEvents;
*///?}

public class RememberRecipeBookFabric implements ModInitializer {

	@Override
	public void onInitialize() {
		//? if >=26.1 {
		PayloadTypeRegistry.serverboundPlay().register(StatePayload.TYPE, StatePayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(StatePayload.TYPE, StatePayload.CODEC);
		//?} else if >=1.20.5 {
		/*PayloadTypeRegistry.playC2S().register(StatePayload.TYPE, StatePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(StatePayload.TYPE, StatePayload.CODEC);
		*///?}

		//? if >=1.20.5 {
		ServerPlayNetworking.registerGlobalReceiver(StatePayload.TYPE, (payload, context) -> ServerStateStore.save(context.player(), payload.json()));
		//?} else {
		/*ServerPlayNetworking.registerGlobalReceiver(StatePayload.ID, (server, player, handler, buf, sender) -> {
			String json = buf.readUtf();
			server.execute(() -> ServerStateStore.save(player, json));
		});
		*///?}

		// Before 1.20.2 the client registers its channels after joining, so the server waits for that
		//? if >=1.20.2 {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			if (ServerPlayNetworking.canSend(handler, StatePayload.ID)) {
				sendState(handler.getPlayer());
			}
		});
		//?} else {
		/*S2CPlayChannelEvents.REGISTER.register((handler, sender, server, channels) -> {
			if (channels.contains(StatePayload.ID)) {
				server.execute(() -> sendState(handler.getPlayer()));
			}
		});
		*///?}
	}

	private static void sendState(ServerPlayer player) {
		String json = ServerStateStore.load(player);
		if (json == null) {
			return;
		}
		//? if >=1.20.5 {
		ServerPlayNetworking.send(player, new StatePayload(json));
		//?} else {
		/*FriendlyByteBuf buf = PacketByteBufs.create();
		buf.writeUtf(json);
		ServerPlayNetworking.send(player, StatePayload.ID, buf);
		*///?}
	}

}
//?}
