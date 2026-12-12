//? if neoforge {
/*package dev.svrt.domiirl.recipebook.neoforge;

import dev.svrt.domiirl.recipebook.RememberRecipeBookMod;
import dev.svrt.domiirl.recipebook.sync.ClientStateSync;
import dev.svrt.domiirl.recipebook.sync.ServerStateStore;
import dev.svrt.domiirl.recipebook.sync.StatePayload;
//? if <1.21.6 {
/^import net.minecraft.network.protocol.PacketFlow;
^///?}
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
//? if >=1.20.5 {
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
//?} else {
/^import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlerEvent;
^///?}

@Mod(RememberRecipeBookMod.MOD_ID)
public class RememberRecipeBookNeoForge {

	public RememberRecipeBookNeoForge(IEventBus modBus) {
		modBus.addListener(RememberRecipeBookNeoForge::registerPayloads);
		NeoForge.EVENT_BUS.addListener(RememberRecipeBookNeoForge::sendState);
		//? if <1.20.5 {
		/^// Before 20.5 there are no client-only mod entrypoints; the screen is only linked on the client
		if (FMLEnvironment.dist == Dist.CLIENT) {
			RememberRecipeBookNeoForgeClient.init();
		}
		^///?}
	}

	// Optional, so vanilla clients and servers still connect
	// The "1" must never change: a version mismatch disconnects players when both sides have the mod; put a version in the JSON instead
	//? if >=1.21.6 {
	private static void registerPayloads(RegisterPayloadHandlersEvent event) {
		event.registrar("1").optional().playBidirectional(StatePayload.TYPE, StatePayload.CODEC,
				(payload, context) -> ServerStateStore.save((ServerPlayer) context.player(), payload.json()),
				(payload, context) -> ClientStateSync.receive(payload.json()));
	}
	//?} else if >=1.20.5 {
	/^private static void registerPayloads(RegisterPayloadHandlersEvent event) {
		event.registrar("1").optional().playBidirectional(StatePayload.TYPE, StatePayload.CODEC, (payload, context) -> {
			if (context.flow() == PacketFlow.SERVERBOUND) {
				ServerStateStore.save((ServerPlayer) context.player(), payload.json());
			} else {
				ClientStateSync.receive(payload.json());
			}
		});
	}
	^///?} else {
	/^private static void registerPayloads(RegisterPayloadHandlerEvent event) {
		event.registrar(RememberRecipeBookMod.MOD_ID).optional().versioned("1").play(StatePayload.ID, StatePayload::new, (payload, context) ->
				context.workHandler().execute(() -> {
					if (context.flow() == PacketFlow.SERVERBOUND) {
						context.player().ifPresent(player -> ServerStateStore.save((ServerPlayer) player, payload.json()));
					} else {
						ClientStateSync.receive(payload.json());
					}
				}));
	}
	^///?}

	private static void sendState(PlayerEvent.PlayerLoggedInEvent event) {
		ServerPlayer player = (ServerPlayer) event.getEntity();
		//? if >=1.20.5 {
		boolean hasChannel = player.connection.hasChannel(StatePayload.TYPE);
		//?} else {
		/^boolean hasChannel = player.connection.isConnected(StatePayload.ID);
		^///?}
		String json = hasChannel ? ServerStateStore.load(player) : null;
		if (json != null) {
			player.connection.send(new StatePayload(json));
		}
	}

}
*///?}
