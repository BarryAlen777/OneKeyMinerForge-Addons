package cn.blockforge.generated.modad7bbe58.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public final class FabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client ->
                LegacyPreview.update(client.player == null || client.world == null ? null : ""));
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> {
            if (MinecraftClient.getInstance().options.hudHidden) return;
            Vec3d camera = context.camera().getPos();
            RenderSystem.pushMatrix();
            try {
                RenderSystem.multMatrix(context.matrixStack().peek().getModel());
                LegacyPreview.draw(camera.x, camera.y, camera.z);
            } finally {
                RenderSystem.popMatrix();
            }
        });
    }
}
