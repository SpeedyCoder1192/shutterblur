package dev.shutterblur;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class Shutterblur implements ClientModInitializer {
	public static final String MOD_ID = "shutterblur";

	//? if >=26.1 {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(id("main"));
	//?} else
	//private static final String CATEGORY = "key.category.shutterblur.main";
	private static final KeyMapping TOGGLE_KEY = new KeyMapping("key.shutterblur.toggle", InputConstants.KEY_B, CATEGORY);
	private static final KeyMapping SETTINGS_KEY = new KeyMapping("key.shutterblur.settings", InputConstants.UNKNOWN.getValue(), CATEGORY);

	@Override
	public void onInitializeClient() {
		BlurOptions.load();
		KeyMappingHelper.registerKeyMapping(TOGGLE_KEY);
		KeyMappingHelper.registerKeyMapping(SETTINGS_KEY);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (TOGGLE_KEY.consumeClick()) {
				BlurOptions.ENABLED.set(!BlurOptions.ENABLED.get());
				BlurOptions.save();
				client.gui.hud.setOverlayMessage(Component.translatable(BlurOptions.ENABLED.get() ? "shutterblur.on" : "shutterblur.off"), false);
			}
			while (SETTINGS_KEY.consumeClick()) {
				client.gui.setScreen(new BlurOptionsScreen(null));
			}
		});
	}

	public static Identifier id(String path) {
		//? if >=1.21 {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
		//?} else
		//return new Identifier(MOD_ID, path);
	}

	//? if <26.1 {
	/*public static Identifier vanillaId(String path) {
		//? if >=1.21 {
		return Identifier.withDefaultNamespace(path);
		//?} else
		//return new Identifier(path);
	}
	*///?}
}
