package cn.blockforge.generated.modad7bbe58.mixin;

import cn.blockforge.generated.modad7bbe58.client.ClientVisualEvents;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import org.joml.Vector4f;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
    @Inject(method = "renderBlockOutline", at = @At("HEAD"), cancellable = true)
    private void okma$replaceOutline(CallbackInfo callback) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit
                && ClientVisualEvents.replaceVanillaAimBox(mc.gameRenderer.getMainCamera(), hit.getBlockPos()))
            callback.cancel();
    }

    @Inject(method = "renderLevel", at = @At("RETURN"), require = 1)
    private void okma$renderPreview(GraphicsResourceAllocator resources, DeltaTracker delta,
                                    boolean outline, Camera camera,
                                    Matrix4f view, Matrix4f projection, Matrix4f culling, GpuBufferSlice fog,
                                    Vector4f color, boolean sky, CallbackInfo callback) {
        PoseStack pose = new PoseStack();
        pose.mulPose(view);
        ClientVisualEvents.renderLevel(pose, camera);
    }
}
