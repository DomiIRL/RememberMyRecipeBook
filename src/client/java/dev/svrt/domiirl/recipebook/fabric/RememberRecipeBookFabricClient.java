//? if fabric {
package dev.svrt.domiirl.recipebook.fabric;

import dev.svrt.domiirl.recipebook.sync.ClientStateSync;
import dev.svrt.domiirl.recipebook.sync.StatePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class RememberRecipeBookFabricClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		//? if >=1.20.5 {
		ClientPlayNetworking.registerGlobalReceiver(StatePayload.TYPE, (payload, context) -> ClientStateSync.receive(payload.json()));
		//?} else {
		/*ClientPlayNetworking.registerGlobalReceiver(StatePayload.ID, (client, handler, buf, sender) -> {
			String json = buf.readUtf();
			client.execute(() -> ClientStateSync.receive(json));
		});
		*///?}
	}

}
//?}
