package cn.blockforge.generated.modad7bbe58.mixin;

import cn.blockforge.generated.modad7bbe58.client.ClientVisualEvents;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
    @Inject(method = "renderLevel", at = @At("RETURN"), require = 1)
    private void okma$preview(GraphicsResourceAllocator resources, DeltaTracker delta, boolean outline,
                              CameraRenderState camera, Matrix4fc view, GpuBufferSlice fog,
                              Vector4f color, boolean sky, ChunkSectionsToRender sections, CallbackInfo ci) {
        ClientVisualEvents.renderLevel(camera.pos);
    }

    @Inject(method = "renderBlockOutline", at = @At("HEAD"), cancellable = true, require = 1)
    private void okma$outline(CallbackInfo ci) {
        if (ClientVisualEvents.replaceVanillaAimBox()) ci.cancel();
    }
}
