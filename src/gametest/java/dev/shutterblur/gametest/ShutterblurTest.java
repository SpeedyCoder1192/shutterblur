package dev.shutterblur.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import dev.shutterblur.BlurOptions;
import dev.shutterblur.BlurOptionsScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;

// Screenshots to look at: the world should smear, the hand, hud and your own body shouldn't.
public class ShutterblurTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getServer().runCommand("time set noon");
			world.getServer().runCommand("gamemode creative @a");
			world.getServer().runCommand("item replace entity @a weapon.mainhand with diamond_sword");
			for (int i = 0; i < 12; i++) {
				world.getServer().runCommand("fill %d -60 %d %d -%d %d %s".formatted(i * 3 - 18, 5 + i % 4 * 4, i * 3 - 17, 58 - i % 3, 6 + i % 4 * 4, i % 2 == 0 ? "bookshelf" : "chiseled_stone_bricks"));
			}
			world.getServer().runCommand("tp @a 0 -60 0 0 5");
			world.getConnection().waitForChunksRender();
			context.waitTicks(20);

			context.takeScreenshot("still");
			turn(context, "turn");
			context.runOnClient(client -> client.options.improvedTransparency().set(true));
			context.waitTicks(3);
			turn(context, "turn-improved-transparency");
			context.runOnClient(client -> client.options.improvedTransparency().set(false));

			context.getInput().pressKey(InputConstants.KEY_B);
			context.waitTicks(2);
			assertTrue(!context.computeOnClient(client -> BlurOptions.ENABLED.get()), "the key should switch the blur off");
			turn(context, "turn-off");
			context.getInput().pressKey(InputConstants.KEY_B);
			context.waitTicks(2);

			context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
			context.waitTicks(5);
			turn(context, "turn-third-person");
			context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
			context.waitTicks(5);

			world.getServer().runCommand("tp @a 2.5 -59 -24 0 0");
			context.waitTicks(5);
			for (int i = 0; i < 12; i++) {
				context.runOnClient(client -> client.player.setDeltaMovement(0, 0.05, 1.6));
				context.waitTick();
			}
			context.runOnClient(client -> client.player.setPos(client.player.position().add(0, 0, 0.8)));
			context.takeScreenshot("fast");
			context.waitTicks(20);
			context.takeScreenshot("stopped");

			context.runOnClient(client -> client.gui.setScreen(new BlurOptionsScreen(null)));
			context.waitTicks(3);
			context.takeScreenshot("settings");
			context.runOnClient(client -> client.gui.setScreen(null));

			world.getServer().runCommand("tp @a 0 -60 0 0 5");
			context.waitTicks(5);
			// a resource reload throws the effect away and builds a new one
			context.runOnClient(client -> client.reloadResourcePacks());
			context.waitTicks(60);
			turn(context, "turn-after-reload");
		}
	}

	private static void turn(ClientGameTestContext context, String name) {
		for (int i = 0; i < 6; i++) {
			context.runOnClient(client -> client.player.setYRot(client.player.getYRot() + 6));
			context.waitTick();
		}
		// the screenshot draws one more frame, turn again so that one is mid-turn
		context.runOnClient(client -> client.player.setYRot(client.player.getYRot() + 6));
		context.takeScreenshot(name);
		context.runOnClient(client -> client.player.setYRot(0));
		context.waitTicks(3);
	}

	private static void assertTrue(boolean ok, String message) {
		if (!ok) {
			throw new AssertionError(message);
		}
	}
}
