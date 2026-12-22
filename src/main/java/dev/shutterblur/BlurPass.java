package dev.shutterblur;

import dev.shutterblur.mixin.PostChainAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;
//? if >=26.1 {
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import dev.shutterblur.mixin.PostPassAccessor;
import net.minecraft.client.renderer.LevelTargetBundle;
import org.lwjgl.system.MemoryStack;

import java.util.Map;

public class BlurPass {
	private static final Identifier EFFECT = Shutterblur.id("motion_blur");
	private static final String UNIFORMS = "BlurConfig";
	private static final int UNIFORMS_SIZE = new Std140SizeCalculator().putMat4f().putMat4f().putVec4().putVec4().putVec4().get();

	public static RenderTarget target;
	public static GraphicsResourceAllocator allocator;
	private static GpuBuffer uniforms;

	static void draw(Matrix4f toLastFrame, Matrix4f toWorld, @Nullable AABB body, float strength, float rush) {
		PostChain chain = Minecraft.getInstance().getShaderManager().getPostChain(EFFECT, LevelTargetBundle.MAIN_TARGETS);
		if (chain == null) {
			return;
		}

		Map<String, GpuBuffer> blurPass = ((PostPassAccessor) ((PostChainAccessor) chain).shutterblur$getPasses().getFirst()).shutterblur$getCustomUniforms();
		// the buffer that comes with the pass can't be written to, and reloading resources makes a new pass
		if (blurPass.get(UNIFORMS) != uniforms) {
			uniforms = RenderSystem.getDevice().createBuffer(() -> "Shutterblur uniforms", GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, UNIFORMS_SIZE);
			blurPass.put(UNIFORMS, uniforms).close();
		}

		try (MemoryStack stack = MemoryStack.stackPush()) {
			Std140Builder builder = Std140Builder.onStack(stack, UNIFORMS_SIZE).putMat4f(toLastFrame).putMat4f(toWorld);
			if (body == null) {
				builder.putVec4(0, 0, 0, 0).putVec4(0, 0, 0, 0);
			} else {
				builder.putVec4((float) body.minX, (float) body.minY, (float) body.minZ, 1);
				builder.putVec4((float) body.maxX, (float) body.maxY, (float) body.maxZ, 0);
			}
			builder.putVec4(strength, rush, 0, 0);
			RenderSystem.getDevice().createCommandEncoder().writeToBuffer(uniforms.slice(), builder.get());
		}
		chain.process(target, allocator);
	}
}
//?} else {
/*import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import net.minecraft.client.renderer.EffectInstance;

import java.io.IOException;

public class BlurPass {
	private static final Identifier EFFECT = Shutterblur.vanillaId("shaders/post/shutterblur.json");

	private static PostChain chain;
	private static boolean broken;
	private static int width, height;

	static void draw(Matrix4f toLastFrame, Matrix4f toWorld, @Nullable AABB body, float strength, float rush) {
		Minecraft client = Minecraft.getInstance();
		RenderTarget target = client.getMainRenderTarget();
		if (chain == null) {
			if (broken) {
				return;
			}
			try {
				chain = new PostChain(client.getTextureManager(), client.getResourceManager(), target, EFFECT);
			} catch (IOException e) {
				LogUtils.getLogger().error("Couldn't load the motion blur shader", e);
				broken = true;
				return;
			}
		}
		if (width != target.width || height != target.height) {
			width = target.width;
			height = target.height;
			chain.resize(width, height);
		}

		EffectInstance effect = ((PostChainAccessor) chain).shutterblur$getPasses().get(0).getEffect();
		effect.safeGetUniform("ToLastFrame").set(toLastFrame);
		effect.safeGetUniform("ToWorld").set(toWorld);
		if (body == null) {
			effect.safeGetUniform("BodyMin").set(0f, 0f, 0f, 0f);
		} else {
			effect.safeGetUniform("BodyMin").set((float) body.minX, (float) body.minY, (float) body.minZ, 1f);
			effect.safeGetUniform("BodyMax").set((float) body.maxX, (float) body.maxY, (float) body.maxZ, 0f);
		}
		effect.safeGetUniform("Amount").set(strength, rush, 0f, 0f);

		RenderSystem.disableBlend();
		RenderSystem.disableDepthTest();
		RenderSystem.resetTextureMatrix();
		chain.process(0);
		target.bindWrite(true);
		RenderSystem.enableDepthTest();
	}
}
*///?}
