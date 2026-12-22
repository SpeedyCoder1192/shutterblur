pluginManagement {
	repositories {
		mavenCentral()
		gradlePluginPortal()
		maven("https://maven.fabricmc.net/") { name = "Fabric" }
		maven("https://maven.kikugie.dev/releases") { name = "KikuGie" }
	}
	plugins {
		id("me.modmuss50.mod-publish-plugin") version "2.2.1"
	}
}

plugins {
	id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
	id("dev.kikugie.stonecutter") version "0.9.8"
	id("dev.kikugie.loom-back-compat") version "0.4.2"
}

stonecutter {
	create(rootProject) {
		versions("26.4", "26.3", "1.21.1", "1.20.1")
		vcsVersion = "26.3"
	}
}

rootProject.name = "shutterblur"
