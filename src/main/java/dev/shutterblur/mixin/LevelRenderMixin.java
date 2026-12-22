package dev.shutterblur.mixin;

import dev.shutterblur.MotionBlur;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.1 {
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import dev.shutterblur.BlurPass;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.OptionsRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(GameRenderer.class)
public class LevelRenderMixin {
	@Shadow @Final private RenderTarget mainRenderTarget;
	@Shadow @Final private CrossFrameResourcePool resourcePool;

	@Unique
	private final Matrix4f shutterblur$projection = new Matrix4f();

	// the projection with view bobbing in it only exists as a local
	@ModifyArg(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ProjectionMatrixBuffer;getBuffer(Lorg/joml/Matrix4f;)Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;"))
	private Matrix4f shutterblur$keepProjection(Matrix4f projection) {
		shutterblur$projection.set(projection);
		return projection;
	}

	// the world is done, the hand comes next and clears the depth
	@Inject(method = "render3dHud", at = @At("HEAD"))
	private void shutterblur$blurWorld(CameraRenderState camera, PlayerRenderState player, OptionsRenderState options, boolean consistentDepthRequired, CallbackInfo ci) {
		if (!camera.isPanoramicMode) {
			BlurPass.target = mainRenderTarget;
			BlurPass.allocator = resourcePool;
			MotionBlur.render(camera.pos, camera.viewRotationMatrix, shutterblur$projection, camera.cameraEntityPartialTicks);
		}
	}
}
//?} else {
/*import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
//? if >=1.21 {
import net.minecraft.client.DeltaTracker;
//?} else {
/^import com.mojang.blaze3d.vertex.PoseStack;
^///?}

@Mixin(LevelRenderer.class)
public class LevelRenderMixin {
	// the hand comes after this and clears the depth
	@Inject(method = "renderLevel", at = @At("TAIL"))
	//? if >=1.21 {
	private void shutterblur$blurWorld(DeltaTracker deltaTracker, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f view, Matrix4f projection, CallbackInfo ci) {
		MotionBlur.render(camera.getPosition(), view, projection, deltaTracker.getGameTimeDeltaPartialTick(true));
	}
	//?} else {
	/^private void shutterblur$blurWorld(PoseStack poseStack, float partialTick, long finishNanoTime, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f projection, CallbackInfo ci) {
		MotionBlur.render(camera.getPosition(), poseStack.last().pose(), projection, partialTick);
	}
	^///?}
}
*///?}
