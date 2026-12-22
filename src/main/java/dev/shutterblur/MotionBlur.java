package dev.shutterblur;

import net.fabricmc.loader.api.FabricLoader;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

public class MotionBlur {
	private static final boolean HAS_IRIS = FabricLoader.getInstance().isModLoaded("iris");

	// at 100% strength things smear over what they'd move in this long, whatever the frame rate
	private static final float EXPOSURE = 1 / 60f;
	// blocks per second, sprint jumping is around 7
	private static final float RUSH_START = 9;
	private static final float RUSH_FULL = 34;

	private static final Matrix4f viewProjection = new Matrix4f();
	private static final Matrix4f lastViewProjection = new Matrix4f();
	private static final Matrix4f toWorld = new Matrix4f();
	private static final Matrix4f toLastFrame = new Matrix4f();
	private static Vec3 lastPos = Vec3.ZERO;
	private static ClientLevel lastLevel;
	private static CameraType lastCameraType;
	private static long lastFrame;
	private static float speed;

	public static void render(Vec3 pos, Matrix4f view, Matrix4f projection, float partialTick) {
		if (!BlurOptions.ENABLED.get() || isShaderPackOn()) {
			return;
		}

		Minecraft client = Minecraft.getInstance();
		CameraType cameraType = client.options.getCameraType();
		Vec3 moved = pos.subtract(lastPos);
		long now = System.nanoTime();
		float seconds = Math.max((now - lastFrame) / 1e9f, 0.001f);
		viewProjection.set(projection).mul(view);

		// a teleport or a cut isn't movement
		boolean cut = seconds > 0.25f || moved.lengthSqr() > 64 || client.level != lastLevel || cameraType != lastCameraType;
		speed = cut ? 0 : Mth.lerp(Math.min(1, seconds * 8), speed, (float) moved.length() / seconds);

		if (!cut) {
			toWorld.set(viewProjection).invert();
			toLastFrame.set(lastViewProjection).translate((float) moved.x, (float) moved.y, (float) moved.z).mul(toWorld);
			float strength = BlurOptions.STRENGTH.get() / 100f * EXPOSURE / seconds;
			float rush = rush(view, moved);
			if (rush > 0 || isVisible(client, moved, strength)) {
				BlurPass.draw(toLastFrame, toWorld, bodyBox(client, cameraType, pos, partialTick), strength, rush);
			}
		}

		lastViewProjection.set(viewProjection);
		lastPos = pos;
		lastLevel = client.level;
		lastCameraType = cameraType;
		lastFrame = now;
	}

	// Turning shows the most in the corners. If not even those smear by a pixel the whole pass can be skipped.
	private static boolean isVisible(Minecraft client, Vec3 moved, float strength) {
		if (moved.lengthSqr() > 1e-8) {
			return strength > 0;
		}
		float halfWidth = client.getWindow().getWidth() / 2f;
		float halfHeight = client.getWindow().getHeight() / 2f;
		Vector4f corner = new Vector4f();
		for (int i = 0; i < 4; i++) {
			float x = (i & 1) * 2 - 1;
			float y = (i & 2) - 1;
			toLastFrame.transform(corner.set(x, y, 0.5f, 1));
			if (Math.abs(corner.x / corner.w - x) * halfWidth * strength > 0.7f || Math.abs(corner.y / corner.w - y) * halfHeight * strength > 0.7f) {
				return true;
			}
		}
		return false;
	}

	private static float rush(Matrix4f view, Vec3 moved) {
		if (speed <= RUSH_START || BlurOptions.RUSH.get() == 0) {
			return 0;
		}
		// squared, so going sideways gets close to nothing
		Vec3 direction = moved.normalize();
		Vector3f behind = view.positiveZ(new Vector3f());
		float straight = behind.dot((float) direction.x, (float) direction.y, (float) direction.z);
		return Math.min((speed - RUSH_START) / (RUSH_FULL - RUSH_START), 1) * straight * straight * BlurOptions.RUSH.get() / 100f * 0.3f;
	}

	// Your own body and mount, relative to the camera. Null when neither can be seen.
	@Nullable
	private static AABB bodyBox(Minecraft client, CameraType cameraType, Vec3 cameraPos, float partialTick) {
		Entity entity = client.getCameraEntity();
		if (entity == null || cameraType.isFirstPerson() && !entity.isPassenger()) {
			return null;
		}
		AABB box = cameraType.isFirstPerson() ? null : boxOf(entity, cameraPos, partialTick);
		for (Entity vehicle = entity.getVehicle(); vehicle != null; vehicle = vehicle.getVehicle()) {
			AABB vehicleBox = boxOf(vehicle, cameraPos, partialTick);
			box = box == null ? vehicleBox : box.minmax(vehicleBox);
		}
		// limbs and heads stick out of the hitbox, but the ground right below it does move
		return new AABB(box.minX - 0.5, box.minY + 0.05, box.minZ - 0.5, box.maxX + 0.5, box.maxY + 0.4, box.maxZ + 0.5);
	}

	private static AABB boxOf(Entity entity, Vec3 cameraPos, float partialTick) {
		return entity.getBoundingBox().move(entity.getPosition(partialTick).subtract(entity.position()).subtract(cameraPos));
	}

	// packs draw the world their own way and mostly bring their own motion blur
	private static boolean isShaderPackOn() {
		return HAS_IRIS && IrisApi.getInstance().isShaderPackInUse();
	}
}
