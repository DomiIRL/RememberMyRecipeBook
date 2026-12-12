//? if forge {
/*package dev.svrt.domiirl.recipebook.forge;

import dev.svrt.domiirl.recipebook.RememberRecipeBookMod;
import dev.svrt.domiirl.recipebook.sync.ClientStateSync;
import dev.svrt.domiirl.recipebook.sync.ServerStateStore;
import dev.svrt.domiirl.recipebook.sync.StatePayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.PacketDistributor;
//? if >=1.20.6 {
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.SimpleChannel;
//?} else {
/^import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
^///?}
//? if <1.21.6 {
/^import net.minecraftforge.common.MinecraftForge;
^///?}

@Mod(RememberRecipeBookMod.MOD_ID)
public class RememberRecipeBookForge {

	// Optional on both sides, so vanilla clients and servers still connect.
	// optional() snapshots the accepted version, so networkProtocolVersion has to come first
	//? if >=1.20.6 {
	public static final SimpleChannel CHANNEL = ChannelBuilder.named(StatePayload.ID).networkProtocolVersion(1).optional().simpleChannel()
			.messageBuilder(StatePayload.class)
			.encoder((payload, buf) -> buf.writeUtf(payload.json()))
			.decoder(buf -> new StatePayload(buf.readUtf()))
			.consumerMainThread((payload, context) -> {
				if (context.isServerSide()) {
					ServerStateStore.save(context.getSender(), payload.json());
				} else {
					ClientStateSync.receive(payload.json());
				}
			})
			.add();
	//?} else {
	/^public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(StatePayload.ID, () -> "1",
			NetworkRegistry.acceptMissingOr("1"), NetworkRegistry.acceptMissingOr("1"));

	static {
		CHANNEL.registerMessage(0, StatePayload.class, (payload, buf) -> buf.writeUtf(payload.json()), buf -> new StatePayload(buf.readUtf()),
				(payload, context) -> {
					ServerPlayer sender = context.get().getSender();
					context.get().enqueueWork(() -> {
						if (sender != null) {
							ServerStateStore.save(sender, payload.json());
						} else {
							ClientStateSync.receive(payload.json());
						}
					});
					context.get().setPacketHandled(true);
				});
	}
	^///?}

	//? if >=1.19 {
	public RememberRecipeBookForge(FMLJavaModLoadingContext context) {
	//?} else {
	/^// Forge 40 only calls a no-argument mod constructor
	public RememberRecipeBookForge() {
		FMLJavaModLoadingContext context = FMLJavaModLoadingContext.get();
	^///?}
		//? if >=1.21.6 {
		PlayerEvent.PlayerLoggedInEvent.BUS.addListener(RememberRecipeBookForge::sendState);
		//?} else {
		/^MinecraftForge.EVENT_BUS.addListener(RememberRecipeBookForge::sendState);
		^///?}
		// Forge has no client-only mod entrypoint; the call is only linked on the client, so the server never loads the screen classes
		if (FMLEnvironment.dist == Dist.CLIENT) {
			RememberRecipeBookForgeClient.init(context);
		}
	}

	private static void sendState(PlayerEvent.PlayerLoggedInEvent event) {
		//? if >=1.19 {
		ServerPlayer player = (ServerPlayer) event.getEntity();
		//?} else {
		/^ServerPlayer player = (ServerPlayer) event.getPlayer();
		^///?}
		//? if >=1.20.6 {
		if (!CHANNEL.isRemotePresent(player.connection.getConnection())) {
		//?} else {
		/^if (!CHANNEL.isRemotePresent(player.connection.connection)) {
		^///?}
			return;
		}
		String json = ServerStateStore.load(player);
		if (json == null) {
			return;
		}
		//? if >=1.20.6 {
		CHANNEL.send(new StatePayload(json), PacketDistributor.PLAYER.with(player));
		//?} else {
		/^CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new StatePayload(json));
		^///?}
	}

}
*///?}
