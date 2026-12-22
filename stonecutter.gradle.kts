plugins {
	id("dev.kikugie.stonecutter")
}

stonecutter active "26.3"

stonecutter parameters {
	replacements {
		string(current.parsed >= "26.1") {
			replace("ResourceLocation", "Identifier")
			replace("import org.jetbrains.annotations.Nullable;", "import org.jspecify.annotations.Nullable;")
			replace("keybinding.v1.KeyBindingHelper", "keymapping.v1.KeyMappingHelper")
			replace("KeyBindingHelper.registerKeyBinding(", "KeyMappingHelper.registerKeyMapping(")
			replace("client.setScreen(", "client.gui.setScreen(")
			replace("client.gui.setOverlayMessage(", "client.gui.hud.setOverlayMessage(")
		}
	}
}

tasks.register("buildAll") {
	group = "build"
	description = "Builds every version and copies the jars to build/libs/"
	stonecutter.versions.forEach { dependsOn(":${it.project}:collectJar") }
}
