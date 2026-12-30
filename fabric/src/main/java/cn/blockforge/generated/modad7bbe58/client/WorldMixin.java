package cn.blockforge.generated.modad7bbe58.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class WorldMixin {
    @Inject(method = "renderWorld(IFJ)V", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/render/GameRenderer;renderHand:Z"))
    private void drawPreview(int pass, float delta, long time, CallbackInfo callback) {
        MinecraftClient client = MinecraftClient.getInstance();
        Entity e = client.getCameraEntity();
        if (e == null || client.options.hudHidden) return;
        LegacyPreview.draw(e.prevTickX + (e.x - e.prevTickX) * delta,
                e.prevTickY + (e.y - e.prevTickY) * delta, e.prevTickZ + (e.z - e.prevTickZ) * delta);
    }
}
