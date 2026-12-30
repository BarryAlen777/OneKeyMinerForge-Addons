package cn.blockforge.generated.modad7bbe58.mixin;

import cn.blockforge.generated.modad7bbe58.client.HudOverlay;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
abstract class GuiMixin {
    @Inject(method = "extractRenderState", at = @At("RETURN"), remap = false, require = 1)
    private void okma$renderPreview(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker delta, CallbackInfo callback) {
        HudOverlay.render(graphics);
    }
}
