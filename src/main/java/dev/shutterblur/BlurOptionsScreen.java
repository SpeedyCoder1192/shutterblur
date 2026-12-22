package dev.shutterblur;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
//? if >=1.21 {
import net.minecraft.client.gui.screens.options.OptionsSubScreen;

public class BlurOptionsScreen extends OptionsSubScreen {
	public BlurOptionsScreen(Screen lastScreen) {
		super(lastScreen, Minecraft.getInstance().options, Component.translatable("shutterblur.options.title"));
	}

	@Override
	protected void addOptions() {
		list.addBig(BlurOptions.ENABLED);
		list.addSmall(BlurOptions.STRENGTH, BlurOptions.RUSH);
	}

	@Override
	public void removed() {
		BlurOptions.save();
	}
}
//?} else {
/*import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.screens.SimpleOptionsSubScreen;

public class BlurOptionsScreen extends SimpleOptionsSubScreen {
	public BlurOptionsScreen(Screen lastScreen) {
		super(lastScreen, Minecraft.getInstance().options, Component.translatable("shutterblur.options.title"),
				new OptionInstance[]{BlurOptions.ENABLED, BlurOptions.STRENGTH, BlurOptions.RUSH});
	}

	@Override
	public void removed() {
		BlurOptions.save();
	}
}
*///?}
