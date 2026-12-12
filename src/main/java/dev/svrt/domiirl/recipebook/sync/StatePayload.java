package dev.svrt.domiirl.recipebook.sync;

import net.minecraft.resources.Identifier;
//? if >=1.20.5 {
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?} else if neoforge {
/*import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
*///?}

// One JSON string each way: the client uploads its saved state, the server sends back what it stored for the player
//? if >=1.20.5 || neoforge {
public record StatePayload(String json) implements CustomPacketPayload {
//?} else {
/*public record StatePayload(String json) {
*///?}

	//? if >=1.21 {
	public static final Identifier ID = Identifier.fromNamespaceAndPath("remember_recipe_book", "state");
	//?} else {
	/*public static final Identifier ID = new Identifier("remember_recipe_book", "state");
	*///?}

	//? if >=1.20.5 {
	public static final Type<StatePayload> TYPE = new Type<>(ID);
	public static final StreamCodec<ByteBuf, StatePayload> CODEC = ByteBufCodecs.STRING_UTF8.map(StatePayload::new, StatePayload::json);

	@Override
	public Type<StatePayload> type() {
		return TYPE;
	}
	//?} else if neoforge {
	/*public StatePayload(FriendlyByteBuf buf) {
		this(buf.readUtf());
	}

	@Override
	public void write(FriendlyByteBuf buf) {
		buf.writeUtf(json);
	}

	@Override
	public Identifier id() {
		return ID;
	}
	*///?}

}
