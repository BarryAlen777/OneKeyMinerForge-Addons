package cn.blockforge.generated.modad7bbe58.mixin;

import cn.blockforge.generated.modad7bbe58.client.ClientVisualEvents;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
    @Inject(method = "submitEntities", at = @At("RETURN"), require = 1)
    private void okma$preview(PoseStack poses, LevelRenderState state, SubmitNodeCollector nodes, CallbackInfo ci) {
        ClientVisualEvents.renderLevel(state.cameraRenderState.pos, nodes);
    }

    @Inject(method = "submitBlockOutline", at = @At("HEAD"), cancellable = true, require = 1)
    private void okma$outline(CallbackInfo ci) {
        if (ClientVisualEvents.replaceVanillaAimBox()) ci.cancel();
    }
}
