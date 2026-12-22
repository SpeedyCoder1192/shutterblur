plugins {
	id("dev.kikugie.loom-back-compat")
	id("me.modmuss50.mod-publish-plugin")
}

val mc = stonecutter.current.version
val modId = property("mod.id") as String
val newRenderer = stonecutter.current.parsed >= "26.1"
val javaVersion = when {
	stonecutter.current.parsed >= "26.1" -> 25
	stonecutter.current.parsed >= "1.20.5" -> 21
	else -> 17
}

version = "${property("mod.version")}+$mc"
group = property("mod.group") as String
base.archivesName = modId

repositories {
	maven("https://maven.terraformersmc.com/releases/") { name = "Terraformers" }
	exclusiveContent {
		forRepository { maven("https://api.modrinth.com/maven") { name = "Modrinth" } }
		filter { includeGroup("maven.modrinth") }
	}
}

dependencies {
	minecraft("com.mojang:minecraft:$mc")
	loomx.applyMojangMappings()
	modImplementation("net.fabricmc:fabric-loader:${property("deps.fabric_loader")}")
	modImplementation("net.fabricmc.fabric-api:fabric-api:${property("deps.fabric_api")}")
	// both optional: the config button in the mods list, and checking if a shader pack is on
	modCompileOnly("com.terraformersmc:modmenu:${property("deps.modmenu")}") { isTransitive = false }
	modCompileOnly("maven.modrinth:iris:${property("deps.iris")}") { isTransitive = false }
}

java {
	withSourcesJar()
	toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
}

tasks.processResources {
	// 1.21.1 and older load post effects from other folders, and only out of the minecraft namespace
	exclude(if (newRenderer) "assets/minecraft/**" else "assets/shutterblur/post_effect/**")
	if (!newRenderer) {
		exclude("assets/shutterblur/shaders/**")
	}
	val props = mapOf(
		"version" to project.version,
		"minecraft" to project.property("mod.mc"),
		"java" to javaVersion
	)
	inputs.properties(props)
	filesMatching(listOf("fabric.mod.json", "$modId.mixins.json")) { expand(props) }
}

tasks.jar {
	from(rootProject.file("LICENSE")) {
		rename { "${it}_$modId" }
	}
}

tasks.register<Copy>("collectJar") {
	group = "build"
	from(loomx.modJar.map { it.archiveFile })
	into(rootProject.layout.buildDirectory.dir("libs"))
}

if (newRenderer) {
	fabricApi {
		configureTests {
			createSourceSet = true
			modId = "shutterblur-test"
			enableGameTests = false
			enableClientGameTests = true
			eula = true
		}
	}
}

publishMods {
	file = loomx.modJar.flatMap { it.archiveFile }
	displayName = "${property("mod.name")} ${property("mod.version")} ($mc)"
	version = project.version.toString()
	changelog = rootProject.file("CHANGELOG.md").readText()
	type = STABLE
	modLoaders.add("fabric")
	// missing a token -> only prints what it would upload
	dryRun = !hasProperty("modrinth.token") || System.getenv("GITHUB_TOKEN") == null

	modrinth {
		accessToken = providers.gradleProperty("modrinth.token")
		projectId = findProperty("publish.modrinth_id") as String? ?: "unset"
		environment = CLIENT_ONLY
		minecraftVersions.addAll((property("publish.mc_targets") as String).split(" "))
		requires("fabric-api")
		optional("modmenu")
	}

	github {
		accessToken = providers.environmentVariable("GITHUB_TOKEN")
		repository = "SpeedyCoder1192/shutterblur"
		commitish = "main"
		tagName = project.version.toString()
	}
}
