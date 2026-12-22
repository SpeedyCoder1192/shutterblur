package dev.shutterblur;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.OptionInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class BlurOptions {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("shutterblur.json");

	public static final OptionInstance<Boolean> ENABLED = OptionInstance.createBoolean("shutterblur.options.enabled", true);
	public static final OptionInstance<Integer> STRENGTH = percent("shutterblur.options.strength", 200);
	public static final OptionInstance<Integer> RUSH = percent("shutterblur.options.rush", 100);

	private static OptionInstance<Integer> percent(String key, int max) {
		return new OptionInstance<>(key, OptionInstance.cachedConstantTooltip(Component.translatable(key + ".tooltip")),
				(caption, value) -> CommonComponents.optionNameValue(caption, value == 0 ? CommonComponents.OPTION_OFF : Component.literal(value + "%")),
				new OptionInstance.IntRange(0, max), Codec.intRange(0, max), 100, value -> {});
	}

	public static void load() {
		if (!Files.exists(FILE)) {
			return;
		}
		try {
			Saved saved = GSON.fromJson(Files.readString(FILE), Saved.class);
			if (saved != null) {
				ENABLED.set(saved.enabled);
				STRENGTH.set(Math.max(0, Math.min(saved.strength, 200)));
				RUSH.set(Math.max(0, Math.min(saved.speedBlur, 100)));
			}
		} catch (IOException | JsonParseException e) {
			LogUtils.getLogger().warn("Couldn't read {}, using the defaults", FILE, e);
		}
	}

	public static void save() {
		Saved saved = new Saved();
		saved.enabled = ENABLED.get();
		saved.strength = STRENGTH.get();
		saved.speedBlur = RUSH.get();
		try {
			Files.writeString(FILE, GSON.toJson(saved));
		} catch (IOException e) {
			LogUtils.getLogger().warn("Couldn't save {}", FILE, e);
		}
	}

	private static class Saved {
		boolean enabled = true;
		int strength = 100;
		int speedBlur = 100;
	}
}
