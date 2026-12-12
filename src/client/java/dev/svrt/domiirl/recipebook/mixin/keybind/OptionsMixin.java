package dev.svrt.domiirl.recipebook.mixin.keybind;

import dev.svrt.domiirl.recipebook.RememberRecipeBookMod;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Registers the keys the way Fabric API does, so no loader API is needed: load() reads their bindings right after
@Mixin(Options.class)
public class OptionsMixin {

	@Mutable @Shadow @Final public KeyMapping[] keyMappings;

	@Inject(method = "load", at = @At("HEAD"))
	public void addKeyMappings(CallbackInfo ci) {
		List<KeyMapping> all = new ArrayList<>(Arrays.asList(keyMappings));
		for (KeyMapping keyMapping : RememberRecipeBookMod.keyMappings()) {
			if (!all.contains(keyMapping)) {
				all.add(keyMapping);
			}
		}
		keyMappings = all.toArray(new KeyMapping[0]);
	}

}
