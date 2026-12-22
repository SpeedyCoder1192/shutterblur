# Shutterblur

Motion blur for Minecraft. Turn the camera and the world smears, go fast and the edges of the screen streak. Your hand, the HUD and your own character stay sharp.

It doesn't mix old frames together, so the game doesn't look choppier with it on.

![Turning with the blur on](docs/turn.jpg)

Press **B** to turn it on or off. Strength and speed blur have sliders in the settings, which you can open from Mod Menu or with a key (unbound by default).

Client-side only. Needs [Fabric API](https://modrinth.com/mod/fabric-api), [Mod Menu](https://modrinth.com/mod/modmenu) is optional.

With an Iris shader pack on, the blur turns itself off. Most packs have their own.

## Versions

26.4.x, 26.3, 1.21 - 1.21.1 and 1.20.1, all on Fabric.

## Building

`./gradlew buildAll` puts a jar for every version in `build/libs`. Needs Java 25.
