package dev.shutterblur.mixin;

import net.minecraft.client.renderer.PostPass;
import org.spongepowered.asm.mixin.Mixin;
//? if >=26.1 {
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;
//?}

@Mixin(PostPass.class)
public interface PostPassAccessor {
	//? if >=26.1 {
	@Accessor("customUniforms")
	Map<String, GpuBuffer> shutterblur$getCustomUniforms();
	//?}
}
