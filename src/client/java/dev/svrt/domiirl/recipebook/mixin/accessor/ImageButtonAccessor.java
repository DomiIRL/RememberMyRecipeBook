package dev.svrt.domiirl.recipebook.mixin.accessor;

import net.minecraft.client.gui.components.ImageButton;
//? if >=1.20.2 {
import net.minecraft.client.gui.components.WidgetSprites;
//?} else {
/*import net.minecraft.resources.Identifier;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ImageButton.class)
public interface ImageButtonAccessor {

	//? if >=1.20.2 {
	@Accessor("sprites")
	WidgetSprites getSprites();
	//?} else {
	/*@Accessor("resourceLocation")
	Identifier getResourceLocation();
	*///?}

}
