package cn.blockforge.generated.modad7bbe58.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod("onekeyminer_addons")
@Mod.EventBusSubscriber(modid = "onekeyminer_addons", value = Dist.CLIENT)
public final class ForgeClient {
    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        LegacyPreview.update(mc.player == null || mc.level == null ? null : mc.player.getUUID().toString());
    }

    @SubscribeEvent
    public static void draw(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) return;
        Vector3d camera = mc.gameRenderer.getMainCamera().getPosition();
        RenderSystem.pushMatrix();
        try {
            RenderSystem.multMatrix(event.getMatrixStack().last().pose());
            LegacyPreview.draw(camera.x, camera.y, camera.z);
        } finally {
            RenderSystem.popMatrix();
        }
    }
}
